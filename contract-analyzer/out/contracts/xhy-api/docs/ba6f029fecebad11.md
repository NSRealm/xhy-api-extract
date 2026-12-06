# `POST /admin/chamber_audit/addUser` — 添加入驻企业

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ba6f029fecebad11` |
| 声明路径模板 | `/admin/chamber_audit/addUser` |
| 解析后路径 | `/admin/chamber_audit/addUser` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberAuditController#add(com.shy.common.dto.MemberFullInfoDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L102-L110` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：119） |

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
| 112 | `audit` | `aop.admin-operate-log` | 在业务执行前提取操作摘要并在 finally 中异步记录管理员操作日志（操作人、内容、shId、类型、客户端 IP）；全程异常吞掉并记日志，不会阻断请求也不会修改返回值。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `memberDetail` | `com.shy.common.dto.MemberFullInfoDto` | 是 | - |  |

#### 请求对象展开：`memberDetail` (`com.shy.common.dto.MemberFullInfoDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `member` | `com.shy.common.dto.bizForm.MemberFormDto` | 是 | NotNull |  |
| `member.memberId` | `java.lang.Long` | 否 | - |  |
| `member.memberType` | `java.lang.Integer` | 否 | - |  |
| `member.mcId` | `java.lang.Long` | 否 | - |  |
| `member.showType` | `java.lang.Integer` | 否 | - |  |
| `member.branchId` | `java.lang.Integer` | 否 | - |  |
| `member.jobId` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `member.applyJob` | `java.lang.String` | 否 | - |  |
| `member.committees` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `member.memberRegionCode` | `java.lang.String` | 否 | - |  |
| `member.shId` | `java.lang.Integer` | 否 | - |  |
| `member.memberNo` | `java.lang.String` | 否 | - |  |
| `member.joinTime` | `java.util.Date` | 否 | - |  |
| `member.expireTime` | `java.util.Date` | 否 | - |  |
| `member.referenceName` | `java.lang.String` | 否 | - |  |
| `member.referenceMobile` | `java.lang.String` | 否 | - |  |
| `member.applyScanResource` | `java.lang.String` | 否 | - |  |
| `member.attachment` | `java.lang.String` | 否 | - |  |
| `member.note` | `java.lang.String` | 否 | - |  |
| `member.memberIntroduction` | `java.lang.String` | 否 | - |  |
| `member.payedTo` | `java.util.Date` | 否 | - |  |
| `member.userId` | `java.lang.Long` | 否 | - |  |
| `member.formAnswers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
| `member.formAnswers[].id` | `java.lang.Long` | 否 | - |  |
| `member.formAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `member.formAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `member.formAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `member.formAnswers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `member.formAnswers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `member.formAnswers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `member.formAnswers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `member.formAnswers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `member.formAnswers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `member.formAnswers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `member.formAnswers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `member.formAnswers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `member.formAnswers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `member.formAnswers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `member.formAnswers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `member.formAnswers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `member.formAnswers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `member.formAnswers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `member.formAnswers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `member.formAnswers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `member.formAnswers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `member.formAnswers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `member.formAnswers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `member.formAnswers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `member.formAnswers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `member.formAnswers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `member.formAnswers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `member.formAnswers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `member.formAnswers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `member.formAnswers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `member.formAnswers[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `member.formAnswers[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `member.formAnswers[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `member.formAnswers[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `member.formAnswers[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端添加入驻企业会员接口（POST /admin/chamber_audit/addUser），受管理端鉴权、签名校验、请求体租户覆盖、@Idempotent 幂等锁与 @AdminOperateLog(ADD_MEMBER) 审计日志切面保护。接口强制将 isSettle 设为 true 后在事务内校验会员等级/分支及手机号/企业名称唯一性，生成 memberId 并依次维护 xhy_user、zp_login，以及在企业会员模式下维护 xhy_company、zp_company_content、zp_member_industry，最后写入 xhy_member 与 xhy_form_answer，并发布 MemberEnrichAfterCreateEvent 事件由提交后异步监听器补齐富数据。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置认证、签名、租户 shId 请求体覆盖及 @Idempotent 幂等锁校验通过后执行） | 设置入参 memberDetail.setIsSettle(true) 标记为入驻企业，并调用 memberService.createMember -> memberWriteService.createMember 进入带 @Transactional(rollbackFor = Exception.class) 的 doCreateMember(memberFullInfoDto, memberFullInfoDto.getShId())。 | MemberWriteServiceImpl.createMember | 进入数据库事务执行会员创建逻辑。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L105-L108`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L605-L608`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L151-L159` |
| 2 | 无条件（进入事务后首先执行） | 查询协会全局配置表 xhy_global_config（selectByPrimaryKey），并校验会员等级 jobIds 与所属总会/分支机构 branchId 非空。 | xhy_global_config | jobIds 为空或 branchId 为空时分别抛出 BizException("请选择会员等级！") 或 BizException("请选择会员所属--总会/分支机构！")；通过则继续。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L168-L177`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59` |
| 3 | 个人会员校验仅在 MemberTypeEnum.isPersonal(memberFormDto.getMemberType()) 时触发；单位会员校验仅在 !(MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) 时触发 | 按会员类型校验手机号或单位名称唯一性：个人会员查询 xhy_member 与 xhy_user（getExistPersonalMember）；非个人会员查询 xhy_company 与 xhy_member（getExistCompanyByBranchId）。 | xhy_member, xhy_user, xhy_company | 手机号/单位名称为空或查得已存在会员时抛出 ValidateException（businessCode 447）并回滚；通过则继续。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L178-L196`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1198-L1209`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L176-L179`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L162-L169` |
| 4 | 无条件（前置校验通过后执行） | 调用 SequenceUtils.getLongSequence() 生成 memberId，并调用 checkContactMobile 检查联系人手机号是否重复。 | SequenceUtils.getLongSequence | 时钟回拨抛出 RuntimeException；联系人手机号重复抛出 ValidateException("联系人手机号重复！")（447）；通过则得到 memberId。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L197-L199`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L432-L441`, `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L100-L125` |
| 5 | 无条件（前置校验通过后执行）；其中 xhy_user 插入仅在 exist == null 时触发，更新在 !(exist == null) 及后续资料同步分支触发 | 调用 orchestrationHandler.updatePersonInfo 更新或新建个人用户信息：内部校验手机号/身份证/姓名一致性及所属单位，按 exist == null 与否向 xhy_user 执行 insertSelective 或 updateByPrimaryKeySelective，并按分支校验 xhy_form_field、增减 Redis 选项计数及读写 xhy_form_answer。 | xhy_user, xhy_form_answer, xhy_form_field, xhy_company | xhy_user 与对应个人表单答案 xhy_form_answer 被保存或更新，user.userId 回填；校验失败抛出 ValidateException（447）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L207`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71-L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283-L305`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L589-L682`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| 6 | 无条件（前置校验通过后执行） | 调用 orchestrationHandler.bindingMemberByUserId(user.getUserId(), memberId)，更新 zp_login 表绑定登录账号与会员 ID；随后移除 contactUserList 中与主账号手机号相同的联系人。 | zp_login | zp_login 表中对应账号的会员绑定关系被更新。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L208-L214`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L81-L84`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L63-L71` |
| 7 | 仅在 memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()) 时触发（内层按 companyFormDto.getCompanyId() != null、exist == null、content == null、company.getIndustryIds() != null 等分支执行） | 调用 orchestrationHandler.upsertCompanyInfo 校验单位名称唯一性并维护企业数据：新建时插入 xhy_company 与 zp_company_content，更新时更新 xhy_company、插入或更新 zp_company_content 并同步更新 xhy_user 与 xhy_form_answer 中的企业名称（关联读取 xhy_practitioner_registration、xhy_practitioner、xhy_actor_type_ref、xhy_practitioner_type_config），同时按分支维护 zp_member_industry 行业关联及保存企业表单答案到 xhy_form_answer。 | xhy_company, zp_company_content, zp_member_industry, xhy_user, xhy_form_answer | xhy_company、zp_company_content、zp_member_industry、xhy_user、xhy_form_answer 相关记录被写入或更新，并获取 companyId。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L218-L228`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L61-L64`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76-L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252-L276`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116-L183`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-L60`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L71-L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288-L294` |
| 8 | 组装、fillMemberJobFields 与编号校验无条件执行；查询管理员仅在 memberFullInfoDto.getAdminId() != null 时触发；读取 zp_chamber 仅在 needChamberName 时触发 | 组装 XhyMember 对象：若指定 adminId 则查询 xhy_user 校验同租户归属后设置；随后读取 zp_chamber_branch（及按需读取 zp_chamber）与 zp_job 填充职务字段，并查询 xhy_member 校验会员编号唯一性。 | xhy_user, zp_chamber_branch, zp_chamber, zp_job, xhy_member | 职务有误或编号已存在时抛出 ValidateException（447）；通过则完成 XhyMember 字段准备。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L230-L255`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L55-L63`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L169`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L357-L358`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L72-L73` |
| 9 | 无条件（前置校验通过后执行） | 调用 memberMapper.insertSelective(member) 向 xhy_member 表插入会员主记录。 | xhy_member | xhy_member 表新增一条会员记录。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L257` |
| 10 | 无条件调用；内部表单保存仅在 memberFormDto != null && memberFormDto.getFormAnswers() != null 时执行，同步事件仅在 updateUserInfo 时触发 | 调用 memberFormService.saveFromAnswer(shId, memberFormDto)：当表单答案非空时读取 xhy_global_form_config 与 xhy_form_field，校验必填与重复提交及 Redis 选项计数后，将表单答案写入或更新至 xhy_form_answer 表（若触发 updateUserInfo 分支还会发布 UserPersonInfoSyncEvent）。 | xhy_global_form_config, xhy_form_field, xhy_form_answer | xhy_form_answer 表记录被插入或更新。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L259`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1305`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230-L3749`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221` |
| 11 | 无条件（事务主写库完成后执行） | 获取当前操作人并发布 MemberEnrichAfterCreateEvent 事件（供异步提交后监听器补齐编号/发证/排序号等），随后返回 memberId，Controller 返回 ResponseUtil.ok(memberId)（HTTP 200，businessCode 0）。 | MemberEnrichAfterCreateEvent, AdminChamberAuditController.add | 发布事件并返回新建会员 ID（businessCode 0）。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L264-L267`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberOperationUserSupport.java#L44-L58`, `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L108-L109` |

### 5.2 副作用汇总

- **db_write** `xhy_user`：无条件（前置校验通过后执行）通过 UserWriteServiceImpl 新增或更新用户主表，并在单位信息变更时通过 CompanyPoolFormSupport 同步更新员工所属企业名称（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-L48`）
- **db_write** `zp_login`：无条件（前置校验通过后执行）绑定用户与新建会员关系（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70`）
- **db_write** `xhy_company`：仅在 memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()) 时触发，按 exist == null 或 companyFormDto.getCompanyId() != null 新增或更新单位记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L218-L227`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116`）
- **db_write** `zp_company_content`：仅在 memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()) 时触发，按新建或更新分支插入或更新企业富文本内容记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L110-L114`）
- **db_write** `zp_member_industry`：仅在 memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()) 且满足行业配置分支（company.getIndustryIds() != null / !adds.isEmpty()）时触发更新或批量插入会员行业关联（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L71-L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`）
- **db_write** `xhy_member`：无条件（前置校验通过后执行）插入新建会员主记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L257`）
- **db_write** `xhy_form_answer`：无条件（前置校验通过后执行）保存会员表单答案，并在个人/企业表单保存或公司改名分支触发写入或同步更新 xhy_form_answer（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564-L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3738-L3749`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181-L183`）
- **redis_write** `Redis 选项计数器 (Constants.FIELD_OPTION_COUNT)`：仅在表单字段启用计数且选中选项变化（diff != 0）时更新 Redis 选项计数（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1304-L1305`）
- **event_publish** `MemberEnrichAfterCreateEvent / UserPersonInfoSyncEvent`：无条件发布会员创建后富数据异步补齐事件 MemberEnrichAfterCreateEvent；并在满足 updateUserInfo 分支时发布 UserPersonInfoSyncEvent（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L264-L265`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- jobIds == null || jobIds.isEmpty() 或 branchId == null → 分别抛出 BizException("请选择会员等级！") 或 BizException("请选择会员所属--总会/分支机构！") 并回滚事务。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L171-L177`）
- 个人会员模式下 user.getMobile() 为空或同手机号已存在会员；单位会员模式下 company.getCompanyName() 为空或同单位名已是会员 → 分别抛出 ValidateException("请填写手机号！")、"该手机号{}已有会员等级！"、"请填写会员单位名称！" 或 "该单位{}已是会员！"（HTTP 200，businessCode 447）并回滚事务。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L178-L196`）
- contactUserList 中存在重复手机号 → 抛出 ValidateException("联系人手机号重复！")（HTTP 200，businessCode 447）并回滚事务。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L438-L439`）
- SequenceUtils.getLongSequence() 时检测到时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException("Clock moved backwards. Refusing to generate id") 并回滚事务。（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- fillMemberJobFields 中 jobIds.isEmpty()、branchIds.size() != 1 或会员等级与会员类型不匹配；或 judgeMemberNoWithMemberId 检测到会员编号已存在 → 抛出 ValidateException（HTTP 200，businessCode 447）并回滚事务。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L57-L58`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L96-L98`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L72-L73`）
- UserWriteServiceImpl / CompanyWriteServiceImpl / FormServiceImpl 内部业务校验失败（如手机号/身份证缺失或重复、姓名与已有用户不一致、单位名称为空或已存在/已删除、表单必填参数为空或重复提交、表单选项计数已满） → 抛出 ValidateException（HTTP 200，businessCode 447）并回滚事务。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L293-L305`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L589-L682`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L100-L101`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L254-L276`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3240`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`, `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20`）
- TokenUtils 获取请求或登录态失败（request == null、authentication == null 或 mustExist && StringUtils.isBlank(token)） → 抛出 BizException("系统异常，未获取到请求") 或 AuthorityExpiredException。（`xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L37-L45`, `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L134-L135`）

### 5.4 静态不可判定 / 待核实项

- diagnostics 显示源码切片被截断（仅保留前 24/118 个核心方法），UserServiceImpl.updatePersonInfo、UserWriteServiceImpl、CompanyWriteServiceImpl、FormServiceImpl.saveAnswers、UserIndustryServiceImpl、CompanyPoolFormSupport、UserPoolFormSupport、LoginWriteServiceImpl 等方法未在 sourceSlices 中展开源码正文，仅依据 staticFacts 还原其表读写与异常。
- MemberEnrichAfterCreateEvent（MemberEnrichAfterCreateListener）与 UserPersonInfoSyncEvent 的事件监听器内部逻辑未在源码切片中展开，事务提交后的异步写库或缓存清理行为无法静态确定。
- @Idempotent 并发幂等锁键规则、@AdminOperateLog 审计日志记录细节，以及 XhyMemberMapper.xml/XhyCompanyMapper.xml/XhyFormAnswerMapper.xml 中包含 <if>/<foreach>/<trim> 动态标签的 SQL 实际执行分支依赖运行时入参与外部配置，静态无法完全判定。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | L178 if (MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) | `memberMapper.getExistPersonalMember(shId,user.getMobile(),globalConfig.getIndependentBranch() ? branchId : null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L182` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1198-1209` |
| `read` (SELECT) | `xhy_user` | L178 if (MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) | `memberMapper.getExistPersonalMember(shId,user.getMobile(),globalConfig.getIndependentBranch() ? branchId : null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L182` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1198-1209` |
| `write` (DML) | `xhy_member` | 无条件 | `memberMapper.insertSelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L257` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_company` | L178 else !(MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) | `companyMapper.getExistCompanyByBranchId(shId,companyName,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L178` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L162-169` |
| `read` (SELECT) | `xhy_member` | L178 else !(MemberTypeEnum.isPersonal(memberFormDto.getMemberType())) | `companyMapper.getExistCompanyByBranchId(shId,companyName,branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L178` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L162-169` |
| `write` (DML) | `zp_login` | 无条件 | `loginMapper.updateByExampleSelective(login,example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_company` | L262 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L263` |
| `read` (SELECT) | `xhy_user` | L243 if (memberFullInfoDto.getAdminId() != null) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `xhy_member` | L120 if (member.getId() != null) | `memberMapper.selectByPrimaryKey(member.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(company.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| `read` (SELECT) | `zp_company_content` | L274 if (companyFormDto.getCompanyId() != null) | `companyContentMapper.selectByPrimaryKey(companyContent.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109` |
| `write` (DML) | `zp_company_content` | L110 if (content == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| `write` (DML) | `zp_company_content` | L110 else !(content == null) | `companyContentMapper.updateByPrimaryKeySelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| `write` (DML) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| `write` (DML) | `xhy_company` | L287 if (exist == null) | `companyMapper.insertSelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79` |
| `write` (DML) | `zp_company_content` | L287 if (exist == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_user` | L647 if (StringUtils.isNotBlank(user.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L81 if (StringUtils.isBlank(user.getPassword())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_company` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `write` (UPDATE) | `xhy_user` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L171 if (jobIds == null \|\| jobIds.isEmpty()) | `new BizException("请选择会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L172` |
| `com.shy.common.exception.BizException` | `-` | L175 if (branchId == null) | `new BizException("请选择会员所属--总会/分支机构！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L176` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L179 if (StringUtils.isBlank(user.getMobile())) | `new ValidateException("请填写手机号！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L180` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L184 if (existMemberId != null) | `new ValidateException("该手机号{}已有会员等级！",user.getMobile())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L185` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L188 if (StringUtils.isBlank(company.getCompanyName())) | `new ValidateException("请填写会员单位名称！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L189` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L193 if (exist != null) | `new ValidateException("该单位{}已是会员！",company.getCompanyName())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L194` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L438 if (mobiles.size() != contactUserList.size()) | `new ValidateException("联系人手机号重复！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L439` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L57 if (jobIds.isEmpty()) | `new ValidateException("未设置会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (!jobList.isEmpty()) | `AssertUtils.error(branchIds.size() != 1,"职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | `new ValidateException("会员编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L254 if (StringUtils.isBlank(companyFormDto.getCompanyName())) | `new ValidateException("单位名称不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L275 if (exist != null && !Objects.equals(exist.getId(),companyFormDto.getCompanyId())) | `new ValidateException("该单位已存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L151`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L264`); `publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/119 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberAuditController#add(com.shy.common.dto.MemberFullInfoDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L102-L110`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#createMember(com.shy.common.dto.MemberFullInfoDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L605-L608`
- `[L2 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#createMember(com.shy.common.dto.MemberFullInfoDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L150-L159`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#doCreateMember(com.shy.common.dto.MemberFullInfoDto,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L161-L268`
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getExistCompanyByBranchId(java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L176-L179`（条件：`L178 else !(MemberTypeEnum.isPersonal(memberFormDto.getMemberType()))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#checkContactMobile(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L432-L441`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#bindingMemberByUserId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L81-L84`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L61-L64`（条件：`L218 if (memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()))`）
- `[L4 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#getUserById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L76-L79`（条件：`L243 if (memberFullInfoDto.getAdminId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberSortServiceImpl#fillMemberJobFields(com.shy.db.entity.XhyMember,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L55-L63`
- `[L4 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#judgeMemberNoWithMemberId(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L421-L425`
- `[L4 service]` `com.shy.db.service.impl.MemberFormServiceImpl#saveFromAnswer(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136`
- `[L4 component]` `com.shy.db.util.MemberOperationUserSupport#currentCommitteeOpUser()` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/util/MemberOperationUserSupport.java#L40-L58`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510`
- `[L5 service]` `com.shy.db.service.impl.LoginWriteServiceImpl#bindingMemberByUserId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/LoginWriteServiceImpl.java#L63-L71`
- `[L5 service]` `com.shy.db.service.impl.CompanyServiceImpl#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171`（条件：`L218 if (memberFormDto.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType()))`）
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`（条件：`L243 if (memberFullInfoDto.getAdminId() != null)`）
- `[L5 service]` `com.shy.db.service.impl.MemberBranchQueryServiceImpl#getBranchMap(java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberBranchQueryServiceImpl.java#L16-L19`
- `[L5 service]` `com.shy.db.service.impl.MemberJobQueryServiceImpl#findByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberJobQueryServiceImpl.java#L32-L38`
