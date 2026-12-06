# `GET /mms/specialFile/read` — read

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `bbd9ab278bbcd4d4` |
| 声明路径模板 | `/mms/specialFile/read` |
| 解析后路径 | `/mms/specialFile/read` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSpecialFileController#read(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSpecialFileController.java#L40-L44` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：54） |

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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `id` | `java.lang.Integer` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `principal` | `auth.loginInfo` | 是 | `com.shy.common.auth.entity.XhyPrincipal` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `426` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（7 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 426
    },
    "errmsg": {
      "const": "无访问权限！"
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_special_file` | 无条件 | `specialFileMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L290` |
| `read` (SELECT) | `zp_online_classroom` | L90 else !(!isLessonInteractive(record.getType())) | `onlineClassroomMapper.selectByPrimaryKey(record.getArticleId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L96` |
| `write` (DML) | `zp_article_interactive` | L129 if (exist != null) | `articleInteractiveMapper.updateByPrimaryKeySelective(record)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L136` |
| `write` (DML) | `zp_article_interactive` | L129 else !(exist != null) | `articleInteractiveMapper.insertSelective(record)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L139` |
| `read` (SELECT) | `zp_article_interactive` | L311 if (userId != null && userId > 0 && file.getFileUrl() != null) | `articleInteractiveMapper.selectByPrimaryKey(record.getId())` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L142` |
| `read` (SELECT) | `xhy_tag_subject` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282` |
| `write` (DML) | `zp_role` | L36 if (roleList == null \|\| roleList.isEmpty()) | `roleMapper.batchInsertSelective(list)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43` |
| `read` (SELECT) | `zp_article_interactive` | L120 if (record.getUserId() != null && record.getUserId() > 0) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L168` |
| `read` (SELECT) | `zp_article_interactive` | L124 if (StrUtil.isNotBlank(record.getOpenId())) | `articleInteractiveMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_member` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| `read` (SELECT) | `xhy_tag` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L326` |
| `read` (SELECT) | `zp_role` | 无条件 | `roleMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213` |
| `read` (SELECT) | `zp_training_course` | L102 if (record.getCourseId() != null && record.getCourseId() > 0) | `courseMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L122` |
| `read` (SELECT) | `zp_training_course` | L111 if (record.getCourseId() == null) | `courseMapper.countByContentSourceId(shId,courseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L132` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpTrainingCourseMapper.xml#L77-83` |
| `read` (SELECT) | `xhy_user` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_company_employee_permission` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `companyEmployeePermissionMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L49` |
| `read` (SELECT) | `zp_job` | L49 if (CollUtil.isNotEmpty(user.getMemberInfos())) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `zp_expert_info` | L75 if (Objects.equals(roleCode,RoleLevelEnum.GUEST.getRoleCode()) && Objects.equals(resourceId,EmployeeReso...) | `expertInfoMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L76` |
| `read` (SELECT) | `xhy_member_user` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L154` |
| `read` (SELECT) | `xhy_member` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_job` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `zp_role` | L106 if (hasAuthority) | `memberMapper.getRoleByMemberId(shId,memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRoleServiceImpl.java#L35` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L768-778` |
| `read` (SELECT) | `xhy_member` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
| `read` (SELECT) | `zp_job` | L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG)) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L292 if (file == null \|\| !Objects.equals(shId,file.getShId()) \|\| !Boolean.FALSE.equals(file.getDeleted()) \|\| ...) | `new ValidateException("文件不存在或已失效！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L90 else !(!isLessonInteractive(record.getType())) | `AssertUtils.error(record.getArticleId() == null,"课时不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L95` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L90 else !(!isLessonInteractive(record.getType())) | `AssertUtils.error(lesson == null,"课时不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L102 if (record.getCourseId() != null && record.getCourseId() > 0) | `AssertUtils.error(!Objects.equals(contentCourseId,lesson.getCourseId()),"课程与课时不匹配")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L130 if (exist.getHoursAdd() && record.getHoursAdd() != null && record.getHoursAdd()) | `new ValidateException("请勿重复添加学时！")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L131` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L102 if (record.getCourseId() != null && record.getCourseId() > 0) | `AssertUtils.error(course == null,"未找到课程！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L102 if (record.getCourseId() != null && record.getCourseId() > 0) | `AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,"被引用的课程不能再引用其他课程")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/support/CourseContentResolver.java#L61` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L288`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L345`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/54 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSpecialFileController#read(java.lang.Integer,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSpecialFileController.java#L40-L44`
- `[L1 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#read(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L287-L321`
- `[L2 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#getReadableMemberTagIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L113-L134`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L2 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#getUserRoleCode(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L56-L59`（条件：`L300 if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE)`）
- `[L2 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#setFilePermission(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L93-L111`
- `[L2 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#addInteractive(com.shy.db.entity.ZpArticleInteractive)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L87-L143`（条件：`L311 if (userId != null && userId > 0 && file.getFileUrl() != null)`）
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L66-L84`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L3 service]` `com.shy.db.service.impl.SpecialFileServiceImpl#isMemberReader(com.shy.common.bo.MemberBo,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/SpecialFileServiceImpl.java#L136-L145`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L3 component]` `com.shy.db.member.spi.ResourcePermissionSpiImpl#getEmployeeTagMemberIds(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ResourcePermissionSpiImpl.java#L61-L75`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L3 service]` `com.shy.db.service.impl.TagServiceImpl#getTagIdsBySubjectIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-L284`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L3 service]` `com.shy.db.service.impl.TagServiceImpl#getTagByIds(java.util.List)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L311-L314`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L3 service]` `com.shy.db.service.impl.UserPermissionServiceImpl#getRoleCodeByResourceId(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserPermissionServiceImpl.java#L35-L82`（条件：`L300 if (file.getPermissionType() == null || file.getPermissionType() == ZpSpecialFile.PERMISSION_BY_ROLE)`）
- `[L3 service]` `com.shy.db.service.impl.RoleServiceImpl#getList(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47`
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#isLessonInteractive(java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L171-L176`（条件：`L311 if (userId != null && userId > 0 && file.getFileUrl() != null)`）
- `[L3 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#resolveContentCourseId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L19-L30`（条件：`L102 if (record.getCourseId() != null && record.getCourseId() > 0)`）
- `[L3 service]` `com.shy.db.training.spi.CourseContentSourceSpiImpl#countReferences(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/training/spi/CourseContentSourceSpiImpl.java#L32-L35`（条件：`L111 if (record.getCourseId() == null)`）
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByUserId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L153-L169`（条件：`L120 if (record.getUserId() != null && record.getUserId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#getInteractiveByOpenId(java.lang.Integer,java.lang.Long,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L80-L85`（条件：`L124 if (StrUtil.isNotBlank(record.getOpenId()))`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L129 else !(exist != null)`）
- `[L3 service]` `com.shy.db.service.impl.ArticleInteractiveServiceImpl#publishStudyTimeChanged(com.shy.db.entity.ZpArticleInteractive)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/ArticleInteractiveServiceImpl.java#L338-L347`（条件：`L311 if (userId != null && userId > 0 && file.getFileUrl() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L4 service]` `com.shy.db.service.impl.XhyCompanyEmployeePermissionServiceImpl#hasEmployeeResourceAuth(java.lang.Integer,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/XhyCompanyEmployeePermissionServiceImpl.java#L147-L151`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByCompanyId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L60-L65`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
- `[L4 service]` `com.shy.db.service.impl.TagServiceImpl#getTagByIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L316-L327`（条件：`L298 if (Objects.equals(file.getPermissionType(),ZpSpecialFile.PERMISSION_BY_MEMBER_TAG))`）
