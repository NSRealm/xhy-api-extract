# `POST /mms/cert/createMemberCert` — 添加会员证书

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ecb3b0d7f42ac34f` |
| 声明路径模板 | `/mms/cert/createMemberCert` |
| 解析后路径 | `/mms/cert/createMemberCert` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsCertController#createMemberCert(com.shy.db.dto.MemberCertDto,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L161-L197` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：300，⚠️ 已截断） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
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
| `body` | `certDto` | `com.shy.db.dto.MemberCertDto` | 是 | - |  |

#### 请求对象展开：`certDto` (`com.shy.db.dto.MemberCertDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `certId` | `java.lang.Integer` | 是 | NotNull |  |
| `companyId` | `java.lang.Long` | 否 | - |  |
| `memberCertId` | `java.lang.Long` | 是 | NotNull |  |
| `results` | `java.util.List<com.shy.db.bo.CertPermitBo>` | 否 | - |  |
| `results[].permitId` | `java.lang.Long` | 否 | - |  |
| `results[].levelId` | `java.lang.Long` | 否 | - |  |
| `results[].answer` | `java.lang.String` | 否 | - |  |
| `results[].memberCertId` | `java.lang.Long` | 否 | - |  |
| `results[].fieldName` | `java.lang.String` | 否 | - |  |
| `results[].permitName` | `java.lang.String` | 否 | - |  |
| `results[].permitLevel` | `java.lang.String` | 否 | - |  |
| `results[].defaultValue` | `java.lang.String` | 否 | - |  |
| `results[].type` | `java.lang.Integer` | 否 | - |  |
| `results[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `results[].levels` | `java.util.List<com.shy.common.vo.CertPermitLevel>` | 否 | - |  |
| `results[].levels[].id` | `java.lang.Long` | 否 | - |  |
| `results[].levels[].permitId` | `java.lang.Long` | 否 | - |  |
| `results[].levels[].level` | `java.lang.String` | 否 | - |  |
| `results[].levels[].fee` | `java.math.BigDecimal` | 否 | - |  |
| `results[].levels[].value` | `java.lang.Double` | 否 | - | 登记值 |
| `results[].levels[].pageId` | `java.lang.Integer` | 否 | - | 证书等级对应的底板，多个底板用“,”隔开 |
| `results[].levels[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `results[].levels[].createTime` | `java.util.Date` | 否 | - |  |
| `results[].levels[].updateTime` | `java.util.Date` | 否 | - |  |
| `results[].levels[].deleted` | `java.lang.Boolean` | 否 | - |  |
| `results[].levels[].pageName` | `java.lang.String` | 否 | - |  |
| `results[].hidden` | `java.lang.Boolean` | 否 | - |  |
| `results[].must` | `java.lang.Boolean` | 否 | - |  |
| `results[].publicShow` | `java.lang.Boolean` | 否 | - |  |
| `results[].certOwn` | `java.lang.String` | 否 | - |  |
| `answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
| `answers[].id` | `java.lang.Long` | 否 | - |  |
| `answers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `answers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `answers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `answers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `answers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `answers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `answers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `answers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `answers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `answers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `answers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `answers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `answers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `answers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `answers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `answers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `answers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `answers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `answers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `answers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `answers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `answers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `answers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（79 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端添加/重提会员证书接口（POST /mms/cert/createMemberCert）：在完成签名、Bearer 鉴权、@LoginInfo 注入与 @Idempotent 幂等锁定后，校验登录协会/用户、证书模板、单位管理权、已有证书及会员身份权限，强制绑定会话租户与操作人身份，并在事务内编排重提/新建会员证书、学时绑定释放、编号规则递增分配、表单答案保存、变更审批单及审批流程启动/推进，最后生成证书二维码并返回证书 ID。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入接口前置横切链执行） | 经过请求体缓存与 JSON 参数合并过滤器、请求签名防重放校验、Bearer 令牌（或开发环境内网免登）认证，并注入 @LoginInfo 登录主体 XhyPrincipal，再获取 @Idempotent 并发防重幂等锁 | POST /mms/cert/createMemberCert, XhyPrincipal | 通过后进入控制器方法 createMemberCert；若登录主体上下文缺失则触发 NoAuthorityException（HTTP 200 业务码 426） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L161-L165` |
| 2 | 无条件（进入控制器后首步执行） | 调用 requirePrincipalShId 与 requirePrincipalUserId 校验会话中的协会 ID 与用户 ID 有效性 | XhyPrincipal | 获取当前协会 shId 与用户 currentUserId；principal 或 shId 为空抛 ValidateException（业务码 447），userId 无效抛 NeedLoginException | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L166-L167`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L281-L291` |
| 3 | 无条件（身份校验通过后执行） | 调用 requireCertTemplate -> CertServiceImpl#getCertById -> CertTemplateServiceImpl#getCertById 查询证书模板并校验未删除 | zp_cert | 获得证书模板对象 ZpCert；若不存在或已删除则抛 ValidateException("未找到当前协会的证书模板！")（业务码 447） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L168`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L293-L298`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L473-L476`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L271-L278`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255` |
| 4 | 仅在 L169 if (Objects.equals(cert.getType(), 1)) 或 L173 else if (certDto.getCompanyId() != null && certDto.getCompanyId() > 0) 时触发 | 调用 isManagedCompany 校验当前用户是否具备目标单位的管理权限（查询单位信息、托管单位列表及单位管理员列表） | xhy_company, xhy_member, xhy_member_user | 单位证书须传有效 companyId 且为托管单位；校验不通过抛 ValidateException("无权为该单位添加证书！")（业务码 447） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L169-L175`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L327-L373`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L460`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L459` |
| 5 | 仅在 L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) 时校验证书记录，否则进入 else 分支清空 changeId | 当传入 memberCertId 时调用 requireAccessibleMemberCert 校验原证书归属与访问权限；否则清空 certDto.changeId 为 null | zp_member_cert, xhy_user | 防止未传 memberCertId 时携带伪造 changeId；若证书不存在、已删除、跨协会或无权访问则抛 ValidateException("未找到您的证书记录！")（业务码 447） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L176-L180`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L300-L325`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L151`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| 6 | 仅在 L181 if (certDto.getMemberId() != null && certDto.getMemberId() > 0) 时触发 | 调用 memberService.getMemberById 查询会员记录并校验会员状态、同协会及是否归属当前用户或其托管单位 | xhy_member | 校验不通过则抛 ValidateException("无权使用该会员身份添加证书！")（业务码 447） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L181-L189`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917` |
| 7 | 无条件（前置校验通过后执行） | 强制将 certDto 的 shId、userId、uploadUser 设为会话值，并开启事务调用 certService.createMemberCert(certDto, false) -> MemberCertLifecycleSupport#createMemberCert | MemberCertDto, MemberCertLifecycleSupport#createMemberCert | 进入 @Transactional(rollbackFor=Exception.class) 证书创建与审核编排事务 | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L191-L194`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L317-L321`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1467-L1471`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L127` |
| 8 | 模板与审核配置校验在事务入口执行；重提更新仅在 L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) 时触发；未走重提校验时在 L135 if (!operateByAdmin) 校验是否存在进行中申请 | 事务内读取证书模板 zp_cert、协会审核配置 xhy_cert_audit 与企业/协会/会员信息，校验允许会员上传（!operateByAdmin 且 certAudit == null 时拒绝）；并在重提分支中读取 xhy_member_cert_change 与 zp_member_cert 后按主键更新 zp_member_cert 及清理统计缓存 | zp_cert, xhy_cert_audit, xhy_member_cert_change, zp_member_cert | 完成准入校验；重提分支更新 zp_member_cert 纪录并校验失败时抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L131`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L137`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L224`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L229`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L258`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L736`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L800`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| 9 | 释放旧学时仅在 L251 if (isDefaultClassHourCert(certDto)) 时触发；绑定学时在 MemberClassHourServiceImpl#bindClassHoursForCert 中执行（staticFacts 标注 branch 为 null，下层 L176 if (!operateByAdmin) 校验学时非空） | 在学时证书处理逻辑中，释放原证书占用学时并校验、绑定当前所选继续教育学时到证书记录 xhy_member_class_hour | xhy_member_class_hour | 完成 xhy_member_class_hour 释放与绑定更新；学时不可用或跨年度等抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L526`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L534`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L551`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L632`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L576` |
| 10 | 仅在 L373 if (StringUtils.isBlank(memberCert.getCertNo())) 时触发编号分配；子分支分别为 L401 (INCREASE) 更新 xhy_no_rule，L408 (INCREASE_JOB_LEVEL) / L415 (INCREASE_TAG) / L422 (INCREASE_BRANCH，L84 if (config == null) 先插后增) 更新 xhy_no_job_level_config，以及 L446 if (!noBo.getAllFragments().isEmpty()) 批量更新 xhy_no_rule | 若证书编号为空，则读取编号规则配置并按规则类型开启 REQUIRES_NEW 独立事务递增流水号（xhy_no_rule 或 xhy_no_job_level_config），并批量回写编号片段 xhy_no_rule | xhy_no_rule, xhy_no_job_level_config | 生成并分配证书编号，更新 xhy_no_rule 与 xhy_no_job_level_config 计数值 | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135` |
| 11 | 新建主表插入在 MemberCertLifecycleSupport#L775（staticFacts 标注 branch 为 null）；附件写入按 L674 if (exist != null) 更新，否则 else !(exist != null) 插入；唯一性校验按 L699 if (cert.getType() == 1) / else 与 L768 if (CommonUtil.isNotBlank(certNo)) 分支触发 | 在新建路径插入会员证书主记录 zp_member_cert，并检查及保存证书附件 zp_member_cert_attach（同时校验单位名称/身份证唯一性及编号唯一性） | zp_member_cert, zp_member_cert_attach | 完成 zp_member_cert 与 zp_member_cert_attach 持久化，或因字段/编号重复抛出 ValidateException（业务码 447） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L750`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L761`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L787`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L672`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| 12 | 在提交表单答案路径下，按 L306 if (CollUtil.isNotEmpty(dto.getPageAnswers()))、L3254 if (exist.containsKey(entry.getKey())) 执行 xhy_form_answer 批量插入/更新；仅在 L1304 if (diff != 0) 时增减 Redis 计数；仅在 L3260 if (updateUserInfo) 时发布 UserPersonInfoSyncEvent | 保存表单答案记录 xhy_form_answer，按差值增减 Redis 选项计数缓存，并在需要时同步人员信息事件 | xhy_form_answer, Redis (FIELD_OPTION_COUNT), UserPersonInfoSyncEvent | 完成 xhy_form_answer 落库与选项名额维护；名额已满、重复提交或超限抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221` |
| 13 | 仅在 L463 if (changeId == null) 时插入 xhy_cert_change_result 与 xhy_member_cert_change（且在 L78 if (operateType == 2) 时额外插入变更结果并读取 zp_member_cert / zp_cert）；仅在 L463 else !(changeId == null) 时查询并更新 xhy_cert_change_result 与 xhy_member_cert_change | 保存或更新证书变更申请及待审核结果快照（xhy_cert_change_result 与 xhy_member_cert_change） | xhy_cert_change_result, xhy_member_cert_change | 形成或更新证书变更审核单与快照数据 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L96`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L121`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L136`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L138` |
| 14 | 仅在 L461 if (certAudit != null) 时进入流程处理：仅在 L477 if (change.getProcessId() == null) 时插入 xhy_process 与 xhy_process_log 并回写 xhy_member_cert_change；在 L477 else !(change.getProcessId() == null) 时按 L73 if (expectedNodeId == null) 或 L64 if (result.isWait()) 更新 xhy_process；仅在 L53 if (CollUtil.isNotEmpty(nodes)) 且流程回调命中 ProjectDeclareProcessCallback 时触发 Feign 客户端 com.shy.common.client.DeclareClient 调用 xhy-declare 的 GET /admin/declaration/server/getRecordById | 启动新审批流程或推进已有流程节点，读写 xhy_process 与 xhy_process_log，回写 xhy_member_cert_change 的 processId，发布流程节点/终结事件；在静态调用闭包下回调接口还包含通过 DeclareClient 调用 /admin/declaration/server/getRecordById | xhy_process, xhy_process_log, xhy_member_cert_change, com.shy.common.client.DeclareClient -> /admin/declaration/server/getRecordById | 完成审批流程实例创建/流转，或在节点/权限/并发冲突时抛 ValidateException（业务码 447）或 BizException | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L476`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |
| 15 | MemberCertOfferBindEvent 仅在 L511 if (certDto.getOfferId() != null && certDto.getOfferId() > 0) 时触发；MemberCertWxNotifyEvent 仅在 L192 if (memberCert.getUserId() != null && memberCert.getUserId() != 0 && certDto.isNoticeReceiver()) 时触发；MemberCertCreateEvent 与 redisUtil.batchDel 在创建收尾阶段执行（staticFacts 标注 branch 为 null） | 发布证书关联报价绑定事件、微信通知事件与证书创建事件，并调用 redisUtil.batchDel 清理协会证书统计缓存 | MemberCertOfferBindEvent, MemberCertWxNotifyEvent, MemberCertCreateEvent, Redis (MC_COUNT) | 触发异步/事件监听后续处理并使证书统计缓存失效 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112` |
| 16 | 无条件（createMemberCert 返回后执行） | 调用 certService.setQrCode(mc) -> MemberCertServiceImpl#setQrCode 读取协会信息 zp_chamber，读写 Redis MINA_TOKEN 生成小程序二维码，并按主键选择性更新 zp_member_cert 二维码 URL | zp_chamber, Redis (MINA_TOKEN), zp_member_cert | 为会员证书记录回写二维码地址 | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L195`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L505-L508`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L2030-L2034`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L941`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78` |
| 17 | 无条件（全部逻辑执行完成后） | 返回 ResponseUtil.ok(mc.getId()) | ResponseUtil | HTTP 200，业务码 0，响应体返回新创建或重提的会员证书 ID（mc.getId()） | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L196` |

### 5.2 副作用汇总

- **db_write** `zp_member_cert`：在新建证书、重提更新及设置二维码 URL 时插入或更新会员证书主表 zp_member_cert（insertSelective / updateByPrimaryKey / updateByPrimaryKeySelective）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L941`）
- **db_write** `zp_member_cert_attach`：在保存证书附件数据时，按 exist != null 分支更新或插入 zp_member_cert_attach（updateByPrimaryKeySelective / insertSelective）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690`）
- **db_write** `xhy_member_class_hour`：在 L251 if (isDefaultClassHourCert(certDto)) 分支释放原绑定学时，并在绑定学时流程中更新空闲学时记录 xhy_member_class_hour（releaseByMcIds / bindByIdsIfFree）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L576`）
- **db_write** `xhy_no_rule`：仅在 L373 if (StringUtils.isBlank(memberCert.getCertNo())) 自动生成证书编号场景下，按 L401 递增规则或 L446 片段更新条件更新 xhy_no_rule（incrCurrentValue / batchUpdateSelective，Allocator 使用 REQUIRES_NEW 独立事务）（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`）
- **db_write** `xhy_no_job_level_config`：仅在 L373 if (StringUtils.isBlank(memberCert.getCertNo())) 下命中职级/标签/分支编号规则（L408 / L415 / L422）时，插入或递增更新 xhy_no_job_level_config（REQUIRES_NEW 独立事务）（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135`）
- **db_write** `xhy_form_answer`：仅在保存表单答案且命中 L3254 if (exist.containsKey(entry.getKey())) 映射分支时，批量插入或更新 xhy_form_answer（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **db_write** `xhy_cert_change_result`：在证书变更记录写入/更新流程中，按 L463 if (changeId == null)、L78 if (operateType == 2) 或 L463 else !(changeId == null) 分支插入或更新 xhy_cert_change_result（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109`）
- **db_write** `xhy_member_cert_change`：按 L463 if (changeId == null) / else 分支插入或更新 xhy_member_cert_change，并在 L461 if (certAudit != null) 且 L477 if (change.getProcessId() == null) 启动流程后回写 processId 到 xhy_member_cert_change（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484`）
- **db_write** `xhy_process`：在 L477 if (change.getProcessId() == null) 启动审批流程时插入 xhy_process，并在节点流转 L73 if (expectedNodeId == null) 或等待挂起 L64 if (result.isWait()) 时更新 xhy_process（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_process_log`：仅在 L477 if (change.getProcessId() == null) 启动审批流程时插入流程日志 xhy_process_log（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **outbound_feign** `com.shy.common.client.DeclareClient -> GET /admin/declaration/server/getRecordById (xhy-declare)`：仅在 L53 if (CollUtil.isNotEmpty(nodes)) 且流程回调命中 ProjectDeclareProcessCallback 时，通过 Feign 客户端 com.shy.common.client.DeclareClient#getRecordById 调用 xhy-declare 服务的 GET /admin/declaration/server/getRecordById 接口查询申报记录（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **redis_cache** `Redis (MC_COUNT / FIELD_OPTION_COUNT / MINA_TOKEN)`：清理协会会员证书统计缓存（redisUtil.batchDel SCAN+DELETE），仅在 L1304 if (diff != 0) 时原子增减表单选项计数缓存，以及生成二维码时读写微信小程序 MINA_TOKEN 缓存（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L258`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L52`, `xhy-common/src/main/java/com/shy/common/util/WxQrCodeUtil.java#L78`）
- **spring_event** `ApplicationEventPublisher / SpringUtil`：发布 Spring 应用事件：MemberCertCreateEvent（证书创建）、MemberCertOfferBindEvent（仅 L511 offerId > 0）、MemberCertWxNotifyEvent（仅 L192 userId != 0 && noticeReceiver）、UserPersonInfoSyncEvent（仅 L3260 updateUserInfo）及流程节点进入/离开/审批完成或驳回事件（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`）

### 5.3 边界条件与异常分支

- 请求上下文缺少登录主体（@LoginInfo 注入失败）或 principal == null || principal.getShId() == null → 上下文注入缺失抛出 NoAuthorityException 返回 HTTP 200 业务码 426；若 principal 或 shId 为空则抛出 ValidateException("未找到当前登录协会！")，HTTP 200 业务码 447（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L281-L284`）
- principal == null || principal.getUserId() == null || principal.getUserId() <= 0 → 抛出 NeedLoginException（HTTP 200，businessCode 在静态事实中为 null）（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L286-L291`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L288`）
- cert == null || Boolean.TRUE.equals(cert.getDeleted())（未找到当前协会证书模板或已删除） → 抛出 ValidateException("未找到当前协会的证书模板！")，HTTP 200 业务码 447（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L293-L298`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L295`）
- Objects.equals(cert.getType(), 1) 且 companyId <= 0 或非托管单位；或非单位证书但传入 companyId > 0 且非托管单位 → 抛出 ValidateException("无权为该单位添加证书！")，HTTP 200 业务码 447（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L169-L175`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L171`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L174`）
- certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0 但记录不存在、已删除、非当前协会或无访问权限 → 抛出 ValidateException("未找到您的证书记录！")，HTTP 200 业务码 447（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L176-L177`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L300-L325`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L304`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L323`）
- certDto.getMemberId() != null && certDto.getMemberId() > 0 但会员不存在、已删除、非当前协会或不属于当前用户/托管单位 → 抛出 ValidateException("无权使用该会员身份添加证书！")，HTTP 200 业务码 447（`xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L181-L189`, `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L188`）
- 下层证书校验失败：证书不允许会员上传（certAudit == null）、已有进行中申请（exist != null）、重提记录/证书不匹配或无 processId → 抛出 ValidateException，HTTP 200 业务码 447（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L131`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L137`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L227`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L232`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L235`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L738`）
- 证书字段、唯一性或编号规则校验失败（字段为空、单位名称/身份证必填或重复、证书编号已存在、缺少可递增编号规则） → 抛出 ValidateException，HTTP 200 业务码 447（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L367`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L702`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L707`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L712`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L717`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L772`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L340`）
- 学时证书绑定校验失败（未选学时、非学时证书、含非继续教育学时、年度为空/跨年度、并发更新行数不匹配） → 抛出 ValidateException，HTTP 200 业务码 447（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L526`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L551`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L634`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L639`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L641`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L645`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L577`）
- 表单保存校验失败（必填参数缺失、重复提交、超过多份限制、选项计数已满）或变更快照缺失 → 抛出 ValidateException，HTTP 200 业务码 447（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3069`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L97`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L104`）
- 审批流程配置或流转异常（无开始节点、节点环形引用、流程/节点不存在、节点状态或表单配置变更、无操作权限、并发已被他人处理、无对应 NodeHandler） → 主要抛出 ValidateException（HTTP 200 业务码 447）；缺少 NodeHandler 时抛出 BizException（HTTP 200，businessCode 静态未标注）（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L491`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L72`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/node/NodeHandlerRegistry.java#L81`）
- ID 生成器检测到系统时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id")（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103`）

### 5.4 静态不可判定 / 待核实项

- 方法调用闭包达到上限 300（CLOSURE_TRUNCATED），仍有 10 个下游方法未展开（如 FormServiceImpl#resolveStatFormula、writeStatAnswer、getAnswerByFormIds、UserQueryServiceImpl#getByIds 等），且源码切片仅保留前 24/300 个核心方法（SLICE_TRUNCATED）；因此 MemberCertLifecycleSupport 等下层分支的完整执行顺序与未展开方法的 DB/Feign/异常无法从当前切片完全判定。
- staticFacts.outboundFeign 中的 com.shy.common.client.DeclareClient#getRecordById（GET /admin/declaration/server/getRecordById）系流程引擎回调接口静态全闭包解析得出；会员证书审批流程在运行时是否会路由命中 ProjectDeclareProcessCallback 取决于流程定义与业务类型配置，静态无法判定。
- 部分 Mapper 存在动态 SQL 标签（如 XhyMemberUserMapper.xml、XhyMemberClassHourMapper.xml 中的 foreach，XhyFormAnswerMapper.xml 中的 foreach/if/trim，XhyProcessLogMapper.xml 中的 if），实际执行的 SQL 条件取决于运行时入参。
- @Idempotent 幂等锁键值与锁时长配置、编号规则表（xhy_no_rule）及审批流程模板节点（xhy_process_node）配置依赖外部切面与运行时数据库状态，静态无法判定。
- NeedLoginException、BizException、RuntimeException（businessCode 标注为 null）经全局异常处理器转换后的具体响应业务码未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | L169 if (Objects.equals(cert.getType(),1)) | `memberUserMapper.getUsersByCompanyId(shId,companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L459` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L262-278` |
| `read` (SELECT) | `xhy_company` | L169 if (Objects.equals(cert.getType(),1)) | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L460` |
| `read` (SELECT) | `zp_member_cert` | L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) | `memberCertMapper.selectByPrimaryKey(mcId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L151` |
| `read` (SELECT) | `zp_chamber` | 无条件 | `tkChamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberReadSpiImpl.java#L28` |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.updateByPrimaryKeySelective(record)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L941` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L255` |
| `read` (SELECT) | `xhy_member` | L338 if (memberCompanies != null) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L64` |
| `read` (SELECT) | `xhy_user` | L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L800` |
| `read` (SELECT) | `xhy_cert_audit` | 无条件 | `certAuditMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_member_cert_change` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L224` |
| `read` (SELECT) | `zp_member_cert` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L229` |
| `write` (DML) | `zp_member_cert` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertMapper.updateByPrimaryKey(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250` |
| `read` (SELECT) | `zp_member_cert` | L135 if (!operateByAdmin) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L736` |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.insertSelective(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775` |
| `read` (SELECT) | `xhy_member_cert_change` | L461 if (certAudit != null) | `memberCertChangeMapper.selectByPrimaryKey(changeId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L476` |
| `write` (DML) | `xhy_member_cert_change` | L477 if (change.getProcessId() == null) | `memberCertChangeMapper.updateByPrimaryKeySelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484` |
| `read` (SELECT) | `xhy_member_user` | L169 if (Objects.equals(cert.getType(),1)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L169 if (Objects.equals(cert.getType(),1)) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `zp_member_cert` | L699 if (cert.getType() == 1) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L761` |
| `read` (SELECT) | `zp_member_cert` | L699 else !(cert.getType() == 1) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L750` |
| `read` (SELECT) | `zp_member_cert` | L768 if (CommonUtil.isNotBlank(certNo)) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L787` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `write` (DML) | `xhy_cert_change_result` | L463 if (changeId == null) | `certChangeResultMapper.insertSelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76` |
| `write` (DML) | `xhy_cert_change_result` | L78 if (operateType == 2) | `certChangeResultMapper.insertSelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87` |
| `write` (DML) | `xhy_member_cert_change` | L463 if (changeId == null) | `memberCertChangeMapper.insertSelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90` |
| `read` (SELECT) | `xhy_member_cert_change` | L463 else !(changeId == null) | `memberCertChangeMapper.selectByPrimaryKey(changeId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L96` |
| `write` (DML) | `xhy_cert_change_result` | L463 else !(changeId == null) | `certChangeResultMapper.updateByPrimaryKeySelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109` |
| `write` (DML) | `xhy_member_cert_change` | L463 else !(changeId == null) | `memberCertChangeMapper.updateByPrimaryKeySelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert` | L274 if (cert != null && Boolean.TRUE.equals(withMultPageIds) && Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831` |
| `read` (SELECT) | `zp_member_cert` | L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | `memberCertMapper.selectByPrimaryKey(memberCertId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833` |
| `read` (SELECT) | `xhy_company` | L296 if (companyIds.isEmpty()) | `companyMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L281` |
| `read` (SELECT) | `xhy_member` | L169 if (Objects.equals(cert.getType(),1)) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `write` (UPDATE) | `xhy_member_class_hour` | L251 if (isDefaultClassHourCert(certDto)) | `classHourMapper.releaseByMcIds(shId,batch)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L439-449` |
| `read` (SELECT) | `xhy_member_class_hour` | 无条件 | `classHourMapper.selectApplyClassHours(shId,userId,ids,allowOccupiedMcId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L632` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L467-483` |
| `read` (SELECT) | `zp_member_cert_attach` | 无条件 | `memberCertAttachMapper.selectByPrimaryKey(memberCert.getId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L672` |
| `write` (DML) | `zp_member_cert_attach` | L674 if (exist != null) | `memberCertAttachMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679` |
| `write` (DML) | `zp_member_cert_attach` | L674 else !(exist != null) | `memberCertAttachMapper.insertSelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| `read` (SELECT) | `zp_cert` | L642 if (memberCert.getExpireTime() == null) | `certMapper.selectByPrimaryKey(memberCert.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L651` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L169 if (Objects.equals(cert.getType(),1)) | `AssertUtils.error(certDto.getCompanyId() == null \|\| certDto.getCompanyId() <= 0 \|\| !isManagedCompany(shId,certDto.getCompanyId(),principal),"无权为该单位添加证书！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L171` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L173 if (certDto.getCompanyId() != null && certDto.getCompanyId() > 0) | `AssertUtils.error(!isManagedCompany(shId,certDto.getCompanyId(),principal),"无权为该单位添加证书！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L174` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L181 if (certDto.getMemberId() != null && certDto.getMemberId() > 0) | `AssertUtils.error(!ownMember,"无权使用该会员身份添加证书！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L188` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(principal == null \|\| principal.getShId() == null,"未找到当前登录协会！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L282` |
| `com.shy.common.exception.NeedLoginException` | `-` | L287 if (principal == null \|\| principal.getUserId() == null \|\| principal.getUserId() <= 0) | `new NeedLoginException()` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L288` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(cert == null \|\| Boolean.TRUE.equals(cert.getDeleted()),"未找到当前协会的证书模板！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L295` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) | `AssertUtils.error(memberCertId == null,"证书参数错误！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L302` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) | `AssertUtils.error(memberCert == null \|\| Boolean.TRUE.equals(memberCert.getDeleted()) \|\| !Objects.equals(memberCert.getShId(),shId),"未找到您的证书记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L304` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) | `AssertUtils.error(true,"未找到您的证书记录！")` | `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L323` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L130 if (cert == null) | `new ValidateException("未找到证书信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L131` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L136 if (certAudit == null) | `new ValidateException("该证书不允许会员上传！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L137` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L225 if (certChange == null \|\| certChange.getDeleted() \|\| !certDto.getMemberCertId().equals(certChange.getMcI...) | `new ValidateException("未找到可重提的申请记录！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L227` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L230 if (memberCert == null \|\| memberCert.getDeleted() \|\| !certDto.getCertId().equals(memberCert.getCertId())) | `new ValidateException("未找到可重提的证书记录！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L234 if (certChange.getProcessId() == null) | `new ValidateException("当前申请记录不支持重提，请重新发起申请！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L737 if (exist != null) | `new ValidateException("该证书已有进行中的申请，请勿重复申请！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L738` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L176 if (!operateByAdmin) | `AssertUtils.error(CollUtil.isEmpty(certDto.getClassHourIds()),"请选择学时记录")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L526` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isDefaultClassHourCert(certDto),"当前证书不支持绑定学时记录")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L551` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userId == null \|\| userId == 0L,"请选择证书所属用户")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L553` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L366 if (results.isEmpty()) | `new ValidateException("证书字段信息不能为空！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L367` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L701 if (StringUtils.isBlank(companyName)) | `new ValidateException("单位名称必填！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L702` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L705 if (exist != null) | `new ValidateException("证书单位名称已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L707` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L711 if (StringUtils.isBlank(idCard)) | `new ValidateException("身份证号码必填！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L712` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L715 if (exist != null) | `new ValidateException("证书身份证号码已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L771 if (!cert.getIsOnlyOne() && exist != null) | `new ValidateException("保存失败，证书编号已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L772` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isDefaultClassHourCert(certDto),"当前证书不支持绑定学时记录")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L534` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(classHourApply == null,"请选择学时记录")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L535` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(userId == null \|\| userId == 0L,"请选择证书所属用户")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L537` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L289 if (member == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L290` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L318`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1468`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L127`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L581`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L560`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`); `publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`); `batchDel` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`); `batchDel` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L258`); `publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**静态分析诊断与截断提示**：

- `[WARNING] CLOSURE_TRUNCATED`：方法调用闭包达到上限 300，仍有 12 个下游方法未展开，DB/Feign/异常可能不完整。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/300 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsCertController#createMemberCert(com.shy.db.dto.MemberCertDto,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L161-L197`
- `[L1 controller]` `com.shy.mms.controller.MmsCertController#requirePrincipalShId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L281-L284`
- `[L1 controller]` `com.shy.mms.controller.MmsCertController#requirePrincipalUserId(com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L286-L291`
- `[L1 controller]` `com.shy.mms.controller.MmsCertController#requireCertTemplate(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L293-L298`
- `[L1 controller]` `com.shy.mms.controller.MmsCertController#isManagedCompany(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L360-L373`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L1 controller]` `com.shy.mms.controller.MmsCertController#requireAccessibleMemberCert(java.lang.Long,java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal,boolean)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L300-L325`（条件：`L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0)`）
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#getMemberById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L914-L917`（条件：`L181 if (certDto.getMemberId() != null && certDto.getMemberId() > 0)`）
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#createMemberCert(com.shy.db.dto.MemberCertDto,boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L317-L321`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#setQrCode(com.shy.db.entity.ZpMemberCert)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L505-L508`
- `[L2 service]` `com.shy.db.service.impl.CertServiceImpl#getCertById(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L473-L476`
- `[L2 service]` `com.shy.db.service.impl.CompanyServiceImpl#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L28-L31`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L2 controller]` `com.shy.mms.controller.MmsCertController#getManagedCompanyIds(java.lang.Integer,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L327-L358`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L2 service]` `com.shy.db.service.impl.MemberCompanyServiceImpl#getAdminIds(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCompanyServiceImpl.java#L144-L147`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L2 service]` `com.shy.db.service.impl.CertServiceImpl#getMemberCertByMcId(java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L115-L118`（条件：`L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0)`）
- `[L2 controller]` `com.shy.mms.controller.MmsCertController#isCompanyMemberOrAdmin(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L375-L380`（条件：`L311 if (memberCert.getCompanyId() != null && memberCert.getCompanyId() > 0)`）
- `[L2 controller]` `com.shy.mms.controller.MmsCertController#canManageTargetUser(java.lang.Integer,java.lang.Long,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsCertController.java#L382-L403`（条件：`L176 if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0)`）
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#createMemberCert(com.shy.db.dto.MemberCertDto,boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1467-L1471`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#setQrCode(com.shy.db.entity.ZpMemberCert)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L2030-L2034`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L271-L278`
- `[L3 service]` `com.shy.db.service.CompanyQueryService#findById(java.lang.Long,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L24-L24`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#findCompanyIdByUser(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L130-L133`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L3 service]` `com.shy.db.member.spi.MemberUserSpiImpl#getCompanyIdsByUserMemberInfo(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberUserSpiImpl.java#L96-L109`（条件：`L169 if (Objects.equals(cert.getType(),1))`）
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#getByCompanyId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L182-L185`（条件：`L338 if (memberCompanies != null)`）
- `[L3 service]` `com.shy.db.service.impl.MemberServiceImpl#memberNotExpired(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L778-L781`（条件：`L338 if (memberCompanies != null)`）
