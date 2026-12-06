# `POST /admin/chamber_audit/updateUser` — 修改入驻企业

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e84b932dcb8bf8ae` |
| 声明路径模板 | `/admin/chamber_audit/updateUser` |
| 解析后路径 | `/admin/chamber_audit/updateUser` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminChamberAuditController#updateAndBranch(com.shy.common.dto.MemberFullInfoDto)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L112-L119` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：140） |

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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（32 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端修改入驻企业/会员资料（POST /admin/chamber_audit/updateUser），需 admin 主体 Bearer 令牌鉴权、@Idempotent 幂等锁与 @Validated 请求体校验。事务内先按 id+租户校验会员归属与类型，再按会员类型更新单位/行业、负责人、会员等级排序、委员会与表单答案，最后发布 MemberAddOrUpdateEvent；共写 xhy_member、xhy_company、zp_company_content、xhy_user、zp_member_committee、zp_member_committee_log、zp_member_industry、xhy_form_answer 8 张表。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | validUpdate 按 id+租户查 xhy_member 并校验会员类型，getUserById 读 xhy_user，手机号非空时 checkMobileWithId 查重。 | xhy_member, xhy_user | 校验失败返回 HTTP 200、业务码 447；通过后得到旧会员 exist 与负责人 primary。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L443-L475`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L95-L102` |
| 2 | 仅在 L104 if (exist.getMemberType() == 2) 成立时触发 | upsertCompanyInfo 更新或新建单位：companyMapper.updateByPrimaryKeySelective(company)/insertSelective(company) 写 xhy_company，companyContentMapper 写 zp_company_content。 | xhy_company, zp_company_content | 单位资料落库，单位名变化时回填冗余单位名。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L104-L108`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| 3 | 仅在 L117 if (company.getIndustryIds() != null) 成立时触发；批量新增另受 L71 if (!adds.isEmpty()) 控制 | UserIndustryServiceImpl 维护 zp_member_industry：memberIndustryMapper.updateByExampleSelective 更新、batchInsertSelectiveWithoutGeneratedKeys 批量新增。 | zp_member_industry | 单位行业关联按传入 industryIds 更新或批量插入。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| 4 | 仅在 L297 if (exist == null) 成立时触发 | updatePersonInfo 内 userMapper.insertSelective(user) 新建 xhy_user 负责人账号（UserWriteServiceImpl.insertUser）。 | xhy_user | 负责人用户记录新建。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| 5 | 仅在 L297 else !(exist == null) 成立时触发 | updatePersonInfo 内 userMapper.updateByPrimaryKeySelective(user) 更新已有 xhy_user 负责人资料。 | xhy_user | 负责人用户记录更新；姓名与系统不一致等校验失败抛 447。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| 6 | 仅在 L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) 成立时触发 | AssertUtils.error 校验会员 jobId 非空（空抛 447），并计算 jobIds/oldJobIds 供等级比较。 | xhy_member | 等级为空时返回 HTTP 200、业务码 447“请选择会员等级！”。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L112-L118` |
| 7 | 仅在 L120 if (memberInfo.getJoinTime() == null \|\| memberInfo.getExpireTime() == null) 成立时触发（L137 if (memberInfo.getJoinTime() == null \|\| memberInfo.getExpireTime() == null) 同条件二次触发） | memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime()) 清空 xhy_member 入会/到期时间，L138 再次执行。 | xhy_member | 入会时间/到期时间按入参清空。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L121`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L138` |
| 8 | 仅在 L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) 成立时触发 | judgeMemberNoWithMemberId 经 MemberRowWriteSupport 校验会员编号占用，编号非空且已存在则抛 447。 | xhy_member | 编号冲突返回 HTTP 200、业务码 447“会员编号已存在！”。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L123`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L68-L75` |
| 9 | 仅在 L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) \|\| !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) 成立时触发 | memberSortService.setMemberSort(member,jobIds,exist.getJobId()) 重算等级排序后 memberMapper.updateByPrimaryKeySelective(member) 写 xhy_member。 | xhy_member | 会员等级/排序字段更新；等级与会员类型不匹配抛 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L131-L133` |
| 10 | 仅在 L131 else !(!CollUtil.isEqualList(jobIds,oldJobIds) \|\| !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) 成立时触发 | 等级与会员类型均未变化时，memberMapper.updateByPrimaryKeySelective(member) 直接更新 xhy_member。 | xhy_member | 会员基础资料按入参更新。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L135` |
| 11 | 仅在 L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) 成立时触发 | updateOrInsertMemberCommitteesWithLimit 增删 zp_member_committee，批量写 zp_member_committee_log，并 publishMemberAddOrUpdate 发布会员事件。 | zp_member_committee, zp_member_committee_log, MemberAddOrUpdateEvent | 委员会成员与变更日志落库且事件发布；超等级上限新增抛 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332` |
| 12 | 无条件（前置校验通过后执行） | memberFormService.saveFromAnswer 组装 formAnswers 后调用 formService.saveAnswers 保存 xhy_form_answer，控制器返回 ResponseUtil.ok()。 | xhy_form_answer | 会员表单答案落库，接口返回 HTTP 200、业务码 0。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L147`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136` |

### 5.2 副作用汇总

- **db_write** `xhy_member`：memberMapper.clearTime 清空入会/到期时间，memberMapper.updateByPrimaryKeySelective(member) 更新会员资料与等级排序。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L121`）
- **db_write** `xhy_company`：companyMapper.insertSelective/updateByPrimaryKeySelective 新建或更新单位，单位名变更时 updateStaffCompanyName 回填冗余单位名。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`）
- **db_write** `zp_company_content`：companyContentMapper.insertSelective/updateByPrimaryKeySelective 维护单位内容扩展记录。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111`）
- **db_write** `xhy_user`：userMapper.insertSelective/updateByPrimaryKeySelective 新建或更新负责人，单位名变更时 updateStaffCompanyName 同步。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`）
- **db_write** `zp_member_committee`：memberCommitteeMapper.updateByExampleSelective 删除、batchInsertSelectiveWithoutGeneratedKeys 批量新增委员会成员。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116`）
- **db_write** `zp_member_committee_log`：memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) 批量写委员会成员变更日志。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332`）
- **db_write** `zp_member_industry`：memberIndustryMapper.updateByExampleSelective 更新、batchInsertSelectiveWithoutGeneratedKeys 批量新增单位行业关联。（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`）
- **db_write** `xhy_form_answer`：answerMapper.insertSelective/updateByPrimaryKeySelective/batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective 保存会员表单答案。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`）
- **transaction** `MemberWriteServiceImpl#updateMemberInfo`：@Transactional(rollbackFor=Exception.class) 覆盖 updateMemberInfo 全流程，内层单位/用户/表单服务方法另有独立事务。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L88`）
- **event** `Spring ApplicationEventPublisher`：publishEvent(new MemberAddOrUpdateEvent(memberId,userId,shId,isNew,oldJobName,joinTime)) 发布会员新增/更新事件。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L169`）

### 5.3 边界条件与异常分支

- memberInfo.memberId 为空 → 返回 HTTP 200、业务码 447“会员id不能为空！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L444-L445`）
- 按 memberId+登录租户查不到会员（跨租户或已删除） → 返回 HTTP 200、业务码 447“未找到会员信息”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L449-L450`）
- 入参会员类型与库中会员类型不一致（试图修改类型） → 返回 HTTP 200、业务码 447“会员类型无法修改！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L451-L452`）
- SYSTEM_ADMIN 分支下 memberInfo.jobId 为空 → 返回 HTTP 200、业务码 447“请选择会员等级！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L113`）
- 会员编号非空且在同租户/分支下已被占用 → 返回 HTTP 200、业务码 447“会员编号已存在！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L72-L73`）
- 单位会员改单位名且新单位名在租户内已存在 → 返回 HTTP 200、业务码 447“单位名称已存在，请删除原信息后重新添加！”。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L466-L470`）

### 5.4 静态不可判定 / 待核实项

- MemberSortServiceImpl#calcSortOrder 排序重算源码被截断，细节未展开。
- FormServiceImpl.saveAnswers 内 xhy_form_answer 插入/更新分支（L3254/L3738）未逐行展开。
- MemberCommitteeServiceImpl 等级上限的具体来源（配置或全局）未展开。
- @Idempotent 幂等锁 Redis key 生成与冲突返回码未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (UPDATE) | `xhy_member` | L120 if (memberInfo.getJoinTime() == null \|\| memberInfo.getExpireTime() == null) | `memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L121` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L47-59` |
| `write` (DML) | `xhy_member` | L131 else !(!CollUtil.isEqualList(jobIds,oldJobIds) \|\| !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L135` |
| `write` (UPDATE) | `xhy_member` | L137 if (memberInfo.getJoinTime() == null \|\| memberInfo.getExpireTime() == null) | `memberMapper.clearTime(memberInfo.getMemberId(),memberInfo.getJoinTime(),memberInfo.getExpireTime())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L138` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L47-59` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByPrimaryKeyWithTenant(memberInfo.getMemberId(),shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L449` |
| `write` (DML) | `xhy_member` | L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) \|\| !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52` |
| `read` (SELECT) | `xhy_company` | L466 if (!oldCompany.getCompanyName().equals(company.getCompanyName())) | `companyMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L151` |
| `read` (SELECT) | `xhy_member` | L48 if (oldJob == null \|\| !oldJob.equals(member.getJobId())) | `memberMapper.getJobMaxSortOrder(member.getShId(),member.getBranchId(),member.getJobId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832` |
| `read` (SELECT) | `xhy_company` | L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | `companyMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L76` |
| `read` (SELECT) | `zp_company_content` | L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | `companyContentMapper.selectByPrimaryKey(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L80` |
| `read` (SELECT) | `zp_honesty_wx_evaluate` | L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) | `companyMapper.getAverage(companyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L84` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L61-63` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_user` | L100 if (StringUtils.isNotBlank(userDto.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_company` | L262 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L263` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(company.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| `read` (SELECT) | `zp_company_content` | L274 if (companyFormDto.getCompanyId() != null) | `companyContentMapper.selectByPrimaryKey(companyContent.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109` |
| `write` (DML) | `zp_company_content` | L110 if (content == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| `write` (DML) | `zp_company_content` | L110 else !(content == null) | `companyContentMapper.updateByPrimaryKeySelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| `write` (DML) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| `write` (DML) | `xhy_company` | L287 if (exist == null) | `companyMapper.insertSelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79` |
| `write` (DML) | `zp_company_content` | L287 if (exist == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | 无条件 | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_member` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52` |
| `read` (SELECT) | `zp_chamber` | L357 if (needChamberName) | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L358` |
| `read` (SELECT) | `zp_job` | L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) \|\| !Objects.equals(memberInfo.getMemberType(),exist.getMembe...) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `xhy_member` | L120 if (member.getId() != null) | `memberMapper.selectByPrimaryKey(member.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L121` |
| `read` (SELECT) | `zp_job` | L48 if (oldJob == null \|\| !oldJob.equals(member.getJobId())) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| `read` (SELECT) | `xhy_member` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `memberMapper.selectByPrimaryKey(memberId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L116` |
| `read` (SELECT) | `zp_member_committee` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `memberCommitteeMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L302` |
| `write` (DML) | `zp_member_committee` | L109 if (!toRemove.isEmpty()) | `memberCommitteeMapper.updateByExampleSelective(remove,removeExample)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116` |
| `write` (DML) | `zp_member_committee` | L118 if (!toAdd.isEmpty()) | `memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `AssertUtils.error(CollUtil.isEmpty(memberInfo.getJobId()),"请选择会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L113` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L444 if (memberInfo.getMemberId() == null) | `new ValidateException("会员id不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L445` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(oldMember == null,"未找到会员信息")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L450` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L451 if (memberInfo.getMemberType() != null && !oldMember.getMemberType().equals(memberInfo.getMemberType())) | `new ValidateException("会员类型无法修改！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L452` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L456 if (StringUtils.isBlank(user.getMobile())) | `new ValidateException("请填写负责人手机号！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L457` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L462 if (company == null \|\| StringUtils.isBlank(company.getCompanyName())) | `new ValidateException("单位信息不完整！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L463` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L469 if (exist != null) | `new ValidateException("单位名称已存在，如果需要更换会员的单位信息，请删除此条信息后重新添加！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L470` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | `new ValidateException("会员编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L57 if (jobIds.isEmpty()) | `new ValidateException("未设置会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L167 if (user != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName())` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L254 if (StringUtils.isBlank(companyFormDto.getCompanyName())) | `new ValidateException("单位名称不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L275 if (exist != null && !Objects.equals(exist.getId(),companyFormDto.getCompanyId())) | `new ValidateException("该单位已存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (!jobList.isEmpty()) | `AssertUtils.error(branchIds.size() != 1,"职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `AssertUtils.error(member == null \|\| Boolean.TRUE.equals(member.getDeleted()) \|\| !Objects.equals(member.getShId(),shId),"会员信息不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode())) | `AssertUtils.error(true,message)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L182` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (company == null \|\| company.getId() == null) | `new ValidateException("数据异常!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L88`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L145`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L83`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L93`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L169`); `publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/140 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminChamberAuditController#updateAndBranch(com.shy.common.dto.MemberFullInfoDto)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminChamberAuditController.java#L112-L119`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#updateMemberInfo(com.shy.common.dto.MemberFullInfoDto,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L590-L593`
- `[L2 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#updateMemberInfo(com.shy.common.dto.MemberFullInfoDto,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L87-L148`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#validUpdate(java.lang.Integer,com.shy.common.dto.bizForm.UserFormDto,com.shy.common.dto.bizForm.CompanyFormDto,com.shy.common.dto.bizForm.MemberFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L443-L475`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#getUserById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L76-L79`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L71-L74`（条件：`L100 if (StringUtils.isNotBlank(userDto.getMobile()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L61-L64`（条件：`L104 if (exist.getMemberType() == 2)`）
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L66-L69`
- `[L3 service]` `com.shy.db.service.impl.MemberWriteServiceImpl#judgeMemberNoWithMemberId(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteServiceImpl.java#L421-L425`（条件：`L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberSortServiceImpl#setMemberSort(com.shy.db.entity.XhyMember,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L44-L53`（条件：`L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)`）
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#updateOrInsertMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L98-L102`（条件：`L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberWriteOrchestrationSupport#publishMemberAddOrUpdate(java.lang.Long,java.lang.Long,java.lang.Integer,boolean,java.lang.String,java.util.Date)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberWriteOrchestrationSupport.java#L166-L170`（条件：`L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))`）
- `[L3 service]` `com.shy.db.service.impl.MemberFormServiceImpl#saveFromAnswer(java.lang.Integer,com.shy.common.dto.bizForm.MemberFormDto)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L123-L136`
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#findById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L57-L60`（条件：`L461 if (oldMember.getMemberType() == MemberTypeEnum.COMPANY.getMemberType())`）
- `[L4 service]` `com.shy.db.service.impl.CompanyQueryServiceImpl#getExistByCompanyNameWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyQueryServiceImpl.java#L140-L152`（条件：`L466 if (!oldCompany.getCompanyName().equals(company.getCompanyName()))`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#checkMobileWithId(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L247-L250`（条件：`L100 if (StringUtils.isNotBlank(userDto.getMobile()))`）
- `[L4 service]` `com.shy.db.service.impl.CompanyServiceImpl#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171`（条件：`L104 if (exist.getMemberType() == 2)`）
- `[L4 service]` `com.shy.db.service.impl.UserServiceImpl#updatePersonInfo(com.shy.common.dto.bizForm.UserFormDto,java.lang.String,boolean,boolean)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L506-L510`
- `[L4 component]` `com.shy.db.service.impl.MemberRowWriteSupport#judgeMemberNoWithMemberId(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L64-L75`（条件：`L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))`）
- `[L4 service]` `com.shy.db.service.impl.MemberSortServiceImpl#fillMemberJobFields(com.shy.db.entity.XhyMember,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L55-L63`（条件：`L131 if (!CollUtil.isEqualList(jobIds,oldJobIds) || !Objects.equals(memberInfo.getMemberType(),exist.getMembe...)`）
- `[L4 service]` `com.shy.db.service.impl.MemberSortServiceImpl#calcSortOrder(com.shy.db.entity.XhyMember)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L80-L91`（条件：`L48 if (oldJob == null || !oldJob.equals(member.getJobId()))`）
- `[L4 service]` `com.shy.db.service.impl.MemberCommitteeServiceImpl#updateMemberCommitteesWithLimit(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L139-L153`（条件：`L112 if (opName.equals(OpEnum.SYSTEM_ADMIN.getCode()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
