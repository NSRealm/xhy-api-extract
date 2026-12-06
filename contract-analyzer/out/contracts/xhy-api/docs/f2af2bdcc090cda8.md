# `GET /admin/user/userAttendList` — 会员动态列表，按 memberId 查询；year 为空查全部，有值按自然年

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f2af2bdcc090cda8` |
| 声明路径模板 | `/admin/user/userAttendList` |
| 解析后路径 | `/admin/user/userAttendList` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#attends(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<com.shy.db.vo.PageRespVo<com.shy.db.vo.UserAttendListVo>>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L162-L175` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：39） |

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
| `query` | `memberId` | `java.lang.Long` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `subjectType` | `java.lang.Integer` | 否 | - |  |
| `query` | `year` | `java.lang.Integer` | 否 | - |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |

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
        "list": {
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
              "companyId": {
                "type": [
                  "string",
                  "null"
                ],
                "x-javaType": "java.lang.Long",
                "x-jacksonRule": "CustomLongSerializer"
              },
              "title": {
                "type": [
                  "string",
                  "null"
                ]
              },
              "participantNames": {
                "type": [
                  "string",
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
              "subjectTypeShow": {
                "type": [
                  "string",
                  "null"
                ]
              }
            },
            "x-javaType": "com.shy.db.vo.UserAttendListVo"
          }
        },
        "total": {
          "type": [
            "integer",
            "null"
          ],
          "x-javaType": "java.lang.Long"
        }
      },
      "x-javaType": "com.shy.db.vo.PageRespVo<com.shy.db.vo.UserAttendListVo>"
    }
  },
  "x-javaType": "com.shy.common.entity.ApiResult<com.shy.db.vo.PageRespVo<com.shy.db.vo.UserAttendListVo>>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端接口，按会员查询参与动态列表：@RequestShId 注入租户 shId，memberId 必填，page/size 默认 1/10，可按 subjectType、year（2000~2100）、keyword 过滤，需管理端 Bearer 令牌。服务层按会员类型分流：单位会员按 companyId 调 getCompanyAttendList，个人会员按 userId 调 getUserAttendList 查 xhy_user_attend，再回填事项标题与参与者姓名并分页返回，全程只读。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET /admin/user/userAttendList，注入 shId、绑定必填 memberId，page/size 默认 1/10，subjectType/year/keyword 可选，调用 getAttendListByYear | AdminMemberController#attends | 进入动态列表查询流程 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L167-L175`, `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L173` |
| 2 | 仅在 L317 if (year != null) 成立时触发 | buildYearRange(year)：AssertUtils.error 校验年份在 2000~2100，再算自然年起止时间；year 为空时 startTime/endTime 均为 null（查全部） | startTime/endTime | 得到当年 00:00:00~23:59:59 的时间范围 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L323`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402` |
| 3 | 无条件（前置校验通过后执行） | queryAttendList 入口执行 AssertUtils.error 校验 memberId/userId 至少一个非空，否则抛参数错误 | memberId/userId | 参数缺失时抛 ValidateException（业务码 447） | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L174-L176` |
| 4 | 仅在 L181 if (keywordSearch) 成立时触发 | toLikeKeyword 转义 %/_/\ 后经 memberUserSpi.getIdsByUsername 取姓名匹配 userIds；subjectType 非空再 listSubjectIdsByTitle 查事项 id，两者均空返回空分页 | nameUserIds, titleSubjectIds | 得到关键词过滤 id 集合或直接返回空 PageRespVo | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L178-L190`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L169-L176` |
| 5 | 仅在 L194 if (memberId != null && memberId > 0) 成立时触发 | getMemberById 经 memberReadSpi.getById 查 xhy_member；再 PageHelper.startPage 分页；会员不存在返回空分页 | xhy_member | 得到会员类型与 userId/companyId | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L194-L199`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58` |
| 6 | 仅在 L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) 成立时触发 | companyId>0 时 PageHelper.startPage 后执行 userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | xhy_user_attend | 单位会员同一参与主体只展示最新一条动态，分页返回 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L200-L208`, `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L89-103` |
| 7 | 仅在 L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) 成立时触发 | 个人会员 userId>0 时 PageHelper.startPage 后执行 userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds) | xhy_user_attend | 返回该会员个人动态分页列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L209-L216`, `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72` |
| 8 | 无条件（前置校验通过后执行） | 非空结果按 subjectTypeCode 分组 setTitle（TitleProvider 按 code 查培训/考试/继续教育/问卷标题），再 fillParticipantNames 回填参与者姓名 | 事项标题, 参与者姓名 | 补齐 title 与 participantNames 的 VO 列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L226-L229`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L404-L430` |
| 9 | 无条件（前置校验通过后执行） | toAttendListVos 转换并保留分页 total，控制器返回 ApiResult.ok(PageRespVo.page(attendList)) | HTTP 响应 | HTTP 200、业务码 0，返回分页动态列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L366-L382`, `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L174` |

### 5.3 边界条件与异常分支

- 缺少必填参数 memberId → 返回 HTTP 200、业务码 443（参数缺失，MissingServletRequestParameterException 全局映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- memberId/page/size/year 参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型错误）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 上下文注入失败（如 @RequestShId 解析异常） → 返回 HTTP 200、业务码 426（上下文/登录信息缺失）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- year 非空且小于 2000 或大于 2100（L399 校验成立） → 返回 HTTP 200、业务码 447，提示 年份不正确（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L399`）
- memberId 与 userId 同时为空或为 0（queryAttendList 兜底校验成立） → 返回 HTTP 200、业务码 447，提示 参数错误（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L174-L176`）
- keyword 非空但姓名与标题均无匹配 id（L187 判断成立） → 返回空分页（total=0），HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L187-L189`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L358-L364`）
- 会员不存在，或单位会员 companyId 无效、个人会员 userId 无效 → 返回空分页（total=0），HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L197-L212`）
- 查询结果集为空 → 直接转换空列表并保留分页信息，HTTP 200、业务码 0（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L222-L224`）

### 5.4 静态不可判定 / 待核实项

- AttendTitleProvider 的 switch(code) 具体分支与各 mapper 查询条件未展开（切片截断 24/39 个方法）。
- fillCompanyParticipantNames 内部实现被截断，单位会员参与者聚合口径未完全展开。
- PageHelper 分页的 count 语句与总数计算细节未在 digest 中给出。
- keyword 的 KEYWORD_ID_LIMIT 具体数值未在切片中给出。
- memberReadSpi.getById 不过滤 deleted 的语义仅来自注释，实现未完整展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_user_attend` | L200 if (Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | `userAttendMapper.getCompanyAttendList(shId,companyId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L207` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L89-103` |
| `read` (SELECT) | `xhy_user_attend` | L200 else !(Objects.equals(member.getMemberType(),MemberTypeEnum.COMPANY.getMemberType())) | `userAttendMapper.getUserAttendList(shId,member.getUserId(),subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L214` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72` |
| `read` (SELECT) | `xhy_user_attend` | L194 else !(memberId != null && memberId > 0) | `userAttendMapper.getUserAttendList(shId,userId,subjectType,startTime,endTime,nameUserIds,titleSubjectIds)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L219` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyUserAttendMapper.xml#L63-72` |
| `read` (SELECT) | `zp_training_course` | L71 switch (code) | `trainingCourseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L75` |
| `read` (SELECT) | `zp_examination` | L71 switch (code) | `examinationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L82` |
| `read` (SELECT) | `xhy_continue_education` | L71 switch (code) | `continueEducationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L89` |
| `read` (SELECT) | `zp_questionnaire` | L332 if (titleService.getSupportedCodes().contains(code)) | `questionnaireMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L46` |
| `read` (SELECT) | `xhy_member` | L194 if (memberId != null && memberId > 0) | `xhyMemberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L57` |
| `read` (SELECT) | `xhy_user_attend` | L411 if (companyId != null && companyId > 0) | `userAttendMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L452` |
| `read` (SELECT) | `xhy_user` | L181 if (keywordSearch) | `userMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L191` |
| `read` (SELECT) | `zp_training_course` | L39 switch (code) | `trainingCourseMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L45` |
| `read` (SELECT) | `zp_examination` | L39 switch (code) | `examinationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L51` |
| `read` (SELECT) | `xhy_continue_education` | L39 switch (code) | `continueEducationMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L57` |
| `read` (SELECT) | `zp_questionnaire` | L158 if (titleService.getSupportedCodes().contains(code)) | `questionnaireMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L33` |
| `read` (SELECT) | `xhy_member_user` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberUserMapper.getMemberInfoByUserIds(userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L136` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L224-239` |
| `read` (SELECT) | `xhy_member_offer` | L55 if (!users.isEmpty()) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L51` |
| `read` (SELECT) | `xhy_member` | L55 if (!users.isEmpty()) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L138` |
| `read` (SELECT) | `zp_chamber_branch` | L55 if (!users.isEmpty()) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L55 if (!users.isEmpty()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L317 if (year != null) | `AssertUtils.error(year == null \|\| year < 2000 \|\| year > 2100,"年份不正确")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L399` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error((memberId == null \|\| memberId == 0) && (userId == null \|\| userId == 0),"参数错误")` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L176` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/39 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#attends(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L162-L175`
- `[L1 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getAttendListByYear(java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L312-L323`
- `[L2 service]` `com.shy.db.service.impl.UserAttendServiceImpl#buildYearRange(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L398-L402`（条件：`L317 if (year != null)`）
- `[L2 service]` `com.shy.db.service.impl.UserAttendServiceImpl#queryAttendList(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.Date,java.util.Date,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L171-L230`
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#toLikeKeyword(java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L353-L356`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#limitKeywordIds(java.util.function.Supplier)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L344-L351`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getIdsByUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L169-L176`（条件：`L181 if (keywordSearch)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#listSubjectIdsByTitle(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L325-L338`（条件：`L184 if (subjectType != null)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#emptyAttendPage(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L358-L364`（条件：`L187 if (nameUserIds == null && titleSubjectIds == null)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L726-L731`（条件：`L194 if (memberId != null && memberId > 0)`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#toAttendListVos(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L366-L382`（条件：`L222 if (CollUtil.isEmpty(list))`）
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#setTitle(java.util.Map)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L139-L150`
- `[L3 service]` `com.shy.db.service.impl.UserAttendServiceImpl#fillParticipantNames(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L404-L430`
- `[L4 service]` `com.shy.db.service.impl.UserAttendServiceImpl#emptyToNull(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L340-L342`（条件：`L181 if (keywordSearch)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getIdsByUsername(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L177-L180`（条件：`L181 if (keywordSearch)`）
- `[L4 component]` `com.shy.db.service.impl.TrainingAttendTitleProvider#getSupportedCodes()` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L98-L101`（条件：`L184 if (subjectType != null)`）
- `[L4 component]` `com.shy.db.service.impl.QuestionnaireAttendTitleProvider#getSupportedCodes()` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L51-L54`（条件：`L184 if (subjectType != null)`）
- `[L4 component]` `com.shy.db.service.impl.TrainingAttendTitleProvider#getSubjectIdsByTitle(java.lang.String,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingAttendTitleProvider.java#L65-L96`（条件：`L332 if (titleService.getSupportedCodes().contains(code))`）
- `[L4 component]` `com.shy.db.service.impl.QuestionnaireAttendTitleProvider#getSubjectIdsByTitle(java.lang.String,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireAttendTitleProvider.java#L37-L49`（条件：`L332 if (titleService.getSupportedCodes().contains(code))`）
- `[L4 service]` `com.shy.db.member.spi.MemberReadSpiImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberReadSpiImpl.java#L51-L58`（条件：`L194 if (memberId != null && memberId > 0)`）
- `[L4 service]` `com.shy.db.service.impl.UserAttendServiceImpl#toAttendListVo(com.shy.db.entity.XhyUserAttend)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L384-L396`（条件：`L222 if (CollUtil.isEmpty(list))`）
- `[L4 service]` `com.shy.db.service.impl.UserAttendServiceImpl#getTitleByCodeAndSubjectId(java.lang.Integer,java.lang.String,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L152-L163`
- `[L4 service]` `com.shy.db.service.impl.UserAttendServiceImpl#fillCompanyParticipantNames(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/UserAttendServiceImpl.java#L432-L489`（条件：`L411 if (companyId != null && companyId > 0)`）
- `[L4 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L50-L64`
