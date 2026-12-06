# `POST /minaAdmin/apply_user/updateMemberApplyFieldAnswer` — 编辑入会申请业务字段答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `e1e8c5fbac4dae7d` |
| 声明路径模板 | `/minaAdmin/apply_user/updateMemberApplyFieldAnswer` |
| 解析后路径 | `/minaAdmin/apply_user/updateMemberApplyFieldAnswer` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L49-L55` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：178） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `fieldAnswer` | `com.shy.common.dto.SingleFieldAnswer` | 是 | - |  |

#### 请求对象展开：`fieldAnswer` (`com.shy.common.dto.SingleFieldAnswer`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `fieldId` | `java.lang.Long` | 是 | NotNull |  |
| `recordId` | `java.lang.Long` | 否 | - |  |
| `answerId` | `java.lang.Long` | 否 | - | 4.5 |
| `answers` | `java.util.List<com.shy.common.bo.FormAnswerItem>` | 是 | NotNull |  |
| `answers[].recordId` | `java.lang.Long` | 否 | - |  |
| `answers[].answer` | `java.lang.String` | 否 | - | 答案label |
| `answers[].bizValue` | `java.lang.String` | 否 | - | 答案value/选项id |
| `answers[].otherOption` | `java.lang.String` | 否 | - | 其他，可以填写 |
| `answers[].selectNum` | `java.lang.Integer` | 否 | - | 选项数量 |
| `processType` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（28 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端编辑入会申请业务字段答案。POST /minaAdmin/apply_user/updateMemberApplyFieldAnswer 需 Bearer 令牌管理端认证、请求签名与 @Idempotent 幂等锁；事务内先校验 xhy_form_field 与 xhy_member_apply，再按 answerId 或 formId+recordId 定位并更新 xhy_form_answer，处理选项计数/得分/跳题并发布 MemberModifyEvent。会员字段回写 xhy_member_apply，引用字段级联同步个人/单位/联络人字段池（xhy_user、xhy_member、xhy_company、xhy_member_offer、zp_member_industry、zp_member_committee 等）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | @Idempotent 幂等锁与 Bearer/管理端认证通过后，@RequestBody @Validated 绑定 SingleFieldAnswer 并调用 userApplyService.updateMemberApplyFieldAnswer | SingleFieldAnswer | 重复请求被幂等锁拦截，参数校验失败不进入业务层 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L49-L55`, `xhy-common/src/main/java/com/shy/common/mybatis/aspect/IdempotentAspect.java#L41-L64` |
| 2 | 无条件（前置校验通过后执行） | getFieldById 经 fieldMapper.selectByPrimaryKey 查 xhy_form_field，getById 经 memberApplyMapper.selectByPrimaryKey 查 xhy_member_apply，任一为空分别抛字段不存在/未找到申请信息！ | xhy_form_field, xhy_member_apply | 校验通过继续；否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1033-L1041`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218` |
| 3 | 仅在 L4079 if (fieldAnswer.getAnswerId() != null) 成立时触发 | answerMapper.selectByPrimaryKeyWithTenant(answerId, field.shId) 按答案 id+租户查 xhy_form_answer，为空抛 ValidateException 未找到表单答案！ | xhy_form_answer | 命中答案继续；否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4079-L4084` |
| 4 | 仅在 L4079 else !(fieldAnswer.getAnswerId() != null) 成立时触发 | 按 formId+recordId 用 answerMapper.selectByExample 查 xhy_form_answer；为空再取引用根字段重查，仍空抛 447；同页答案数≠1 抛修改失败！ | xhy_form_answer | 定位到唯一答案继续；否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4090-L4106`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272` |
| 5 | 无条件（前置校验通过后执行） | normalizePresentAnswers 归一化日期“至今”，dealOptionCounter 用 redisUtil.get/incr 维护选项计数，dealAnswerScore 计算得分（异常抛 447） | xhy_form_field, redis | 答案与选项计数就绪；得分计算异常时 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4114-L4124`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295-L1305` |
| 6 | 仅在 L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) 成立时触发 | updateStatAns 中 answerMapper.updateSingleColumnById 与 updateByPrimaryKeySelective 回写统计字段到 xhy_form_answer | xhy_form_answer | 统计字段落库；目标列无法静态绑定（<unknown>） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4743-L4744`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| 7 | 无条件（前置校验通过后执行） | dealJump 处理跳题后 answer.getAnswer().put(...) 并设置 updateTime，answerMapper.updateByPrimaryKeySelective 更新 xhy_form_answer，随后 publishEvent 发布 MemberModifyEvent | xhy_form_answer, MemberModifyEvent | 答案保存成功并发布会员修改事件 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4129-L4136` |
| 8 | 仅在 L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty())) 成立时触发 | 会员字段 APPLY_JOB/OFFER_JOB/COMMITTEES 写回 memberApply 后调用 update(memberApply)，memberApplyMapper.updateByPrimaryKeySelective 更新 xhy_member_apply | xhy_member_apply | 仅会员字段页命中对应属性时更新申请表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1052-L1066`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L687-L690` |
| 9 | 无条件（前置校验通过后执行） | syncApplyFieldToPool 构造字段池答案（fieldId=refId）调用 memberService.updateBizFieldAnswer(poolFieldAnswer, false) 进入字段池同步 | xhy_form_field, xhy_member_apply | 页 flag 为个人/单位/联络人池且字段为引用字段时进入级联写入，否则直接返回 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1076-L1097`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L322-L325` |
| 10 | 仅在 L1126 if (user == null) 成立时触发 | 用户池未命中时 userMapper.insertSelective 新建并 updateByPrimaryKeySelective 回写 xhy_user，answerMapper.batchInsertSelectiveWithoutGeneratedKeys 写 xhy_form_answer | xhy_user, xhy_form_answer | 补建用户与答案记录后继续后续字段池更新 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 11 | 仅在 L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) 成立时触发 | 个人字段池按字段类型分表写入 xhy_user、xhy_member、xhy_member_offer、zp_member_industry，委员同步 zp_member_committee 与 zp_member_committee_log | xhy_user, xhy_member, xhy_member_offer | 个人字段按类型持久化到对应字段池表 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332` |
| 12 | 仅在 L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) 成立时触发 | 单位字段池由 companyMapper.updateByPrimaryKeySelective 写 xhy_company、companyContentMapper 写 zp_company_content，并经 updateStaffCompanyName/updateRegistrationCompanyName 同步 xhy_user、xhy_form_answer | xhy_company, zp_company_content | 单位名称等字段级联同步到用户表与答案表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103-L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181-L183` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.updateByPrimaryKeySelective(answer) 保存字段答案、updateStatAns 的 updateSingleColumnById/updateByPrimaryKeySelective 回写统计字段（目标表未静态绑定，<unknown>）、新建用户时 batchInsertSelectiveWithoutGeneratedKeys 补答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`）
- **db_write** `xhy_member_apply`：memberApplyMapper.updateByPrimaryKeySelective(updateItem) 回写 APPLY_JOB/OFFER_JOB/COMMITTEES 等会员字段（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L690`）
- **db_write** `xhy_user`：userMapper.insertSelective(user) 新建用户、userMapper.updateByPrimaryKeySelective(user) 回写手机号等个人字段，companyMapper.updateStaffCompanyName 同步单位名（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`）
- **db_write** `xhy_member`：memberMapper.updateByPrimaryKeySelective(member) 回写会员编号、会员等级等字段（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61`）
- **db_write** `xhy_member_offer`：memberOfferMapper.updateByPrimaryKeySelective(offer) 与 updateMemberNo(shId, offerId, memberNo) 更新任职编号（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67`）
- **db_write** `xhy_company`：companyMapper.updateByPrimaryKeySelective(company) 更新单位名称、工作地点等字段（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`）
- **db_write** `zp_company_content`：companyContentMapper.insertSelective/updateByPrimaryKeySelective 写入单位简介内容（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114`）
- **db_write** `zp_member_industry`：memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys/updateByExampleSelective 维护会员行业关联（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`）
- **db_write** `zp_member_committee`：memberCommitteeMapper.updateByExampleSelective(remove, removeExample) 删旧、batchInsertSelectiveWithoutGeneratedKeys(addList) 批量新增会员委员（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130`）
- **db_write** `zp_member_committee_log`：memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs) 写委员变更日志（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332`）
- **transaction** `updateMemberApplyFieldAnswer`：@Transactional(rollbackFor=Exception.class) 覆盖 updateMemberApplyFieldAnswer、upsertSingleFieldAnswer 与字段池更新调用（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1025`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`）
- **event** `MemberModifyEvent`：SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build()) 发布会员字段修改事件（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`）
- **redis** `Constants.FIELD_OPTION_COUNT 键`：dealOptionCounter 通过 redisUtil.get 读取、redisUtil.incr 累加选项已选数量（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- 字段不存在（formService.getFieldById 返回 null） → HTTP 200、业务码 447，提示“字段不存在”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1036`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 入会申请记录不存在（按 recordId 查 xhy_member_apply 返回 null） → HTTP 200、业务码 447，提示“未找到申请信息！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1041`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- answerId 非空但按 id+租户查不到表单答案 → HTTP 200、业务码 447，提示“未找到表单答案！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081-L4083`）
- answerId 为空且按 formId 与引用根字段都查不到答案 → HTTP 200、业务码 447，提示“未找到表单答案！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4091-L4096`）
- 答案列表按 pageId 过滤后条数不等于 1 → HTTP 200、业务码 447，提示“修改失败！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4102-L4105`）
- 得分计算抛出异常 → HTTP 200、业务码 447，提示“保存失败，计算得分异常！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4121-L4124`）
- 字段池手机号字段校验失败（仅在 L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) 成立时触发） → HTTP 200、业务码 447，提示“手机号码格式错误，仅支持大陆及港澳台！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L105-L107`）
- 字段池单位名称重复（仅在 L118 if (exist != null && !exist.getId().equals(fieldAnswer.getRecordId())) 成立时触发） → HTTP 200、业务码 447，提示“单位名称已存在！”（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L118-L119`）

### 5.4 静态不可判定 / 待核实项

- updateSingleColumnById 目标表无法静态绑定（<unknown>），实际写入表与列未确认
- dealOptionCounter/dealAnswerScore/updateStatAns/dealJump 源码被预算截断，内部细节未完全展开
- 字段池处理按字段类型策略分发，MemberFormServiceImpl 下游各 handler 完整分支未展开
- 字段池同步以页 flag 与字段 refId 为前提，虚拟页（pageId=0）取不到页对象时整体跳过
- @Idempotent 锁 key 与过期时间由 IdempotentKeyUtil 生成，具体规则未展开
- Redis 选项计数按 xhy_form_field.counterEnable/option 配置生效，配置来自数据库

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1217` |
| `read` (SELECT) | `xhy_member_apply` | 无条件 | `memberApplyMapper.selectByPrimaryKeyWithTenant(applyId,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1225` |
| `read` (SELECT) | `xhy_form_answer` | L4079 if (fieldAnswer.getAnswerId() != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByPrimaryKey(pageId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2806` |
| `write` (DML) | `xhy_member_apply` | L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty())) | `memberApplyMapper.updateByPrimaryKeySelective(updateItem)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L690` |
| `read` (SELECT) | `xhy_form_answer` | L4079 else !(fieldAnswer.getAnswerId() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| `read` (SELECT) | `xhy_member_apply_type` | L712 else !(apply.getApplyType() == 13) | `memberApplyTypeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_actor_type` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_practitioner_type_config` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `zp_cert` | L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) | `practitionerTypeConfigMapper.getTypeInfo(practitionerType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerTypeConfigMapper.xml#L78-102` |
| `read` (SELECT) | `xhy_form_answer` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `answerMapper.selectByPrimaryKey(answerId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5242` |
| `read` (SELECT) | `xhy_user` | L746 if (apply.getMemberType() == 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_global_form_config` | L709 if (apply.getApplyType() == 12) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5111` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5120` |
| `read` (SELECT) | `xhy_form_field` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_user` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L1126 if (user == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L252` |
| `write` (UPDATE) | `<unknown>` | L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | `answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |
| `write` (DML) | `xhy_user` | L1126 if (user == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_member_offer` | L63 if (member == null \|\| member.getDeleted()) | `memberOfferMapper.selectByPrimaryKey(offerId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L54` |
| `write` (DML) | `xhy_member_offer` | L63 if (member == null \|\| member.getDeleted()) | `memberOfferMapper.updateByPrimaryKeySelective(offer)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58` |
| `write` (DML) | `xhy_member` | L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `write` (DML) | `xhy_company` | L75 if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty())) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62` |
| `write` (UPDATE) | `xhy_member_offer` | L90 if (member == null \|\| Boolean.TRUE.equals(member.getDeleted())) | `memberOfferMapper.updateMemberNo(shId,offerId,StringUtils.isBlank(memberNo) ? null : memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L39-46` |
| `write` (DML) | `xhy_member` | L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61` |
| `read` (SELECT) | `xhy_member_user` | L165 if (user != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | L165 if (user != null) | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | L165 if (user != null) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `write` (DML) | `xhy_form_answer` | L1126 if (user == null) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `read` (SELECT) | `xhy_member` | L48 if (oldJob == null \|\| !oldJob.equals(member.getJobId())) | `memberMapper.getJobMaxSortOrder(member.getShId(),member.getBranchId(),member.getJobId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832` |
| `read` (SELECT) | `zp_member_industry` | L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formField == null,"字段不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1036` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(memberApply == null,"未找到申请信息！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1041` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4082 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4095 if (answerList.isEmpty()) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4104 if (pageAnswers.size() != 1) | `new ValidateException("修改失败！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4109 if (answer == null) | `new ValidateException("参数错误，未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("保存失败，计算得分异常！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4774 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `AssertUtils.error(fieldAnswer.getAnswerId() == null,"联络人答案ID不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `AssertUtils.error(contactAnswer == null,"未找到联络人表单答案！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1121` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1101 if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) | `AssertUtils.error(CommonUtil.isBlank(mobile),"联络人手机号不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1123` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L712 else !(apply.getApplyType() == 13) | `AssertUtils.error(applyType == null \|\| applyType.getFormId() == 0,"未找到对应会员类型的申请表单！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyConfigServiceImpl.java#L307` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formField == null,"字段不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | `AssertUtils.error(!PhoneUtil.isPhone(mobile),"手机号码格式错误，仅支持大陆及港澳台！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L107` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `AssertUtils.error(StringUtils.isBlank(companyName),"单位名称不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L116` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (exist != null && !exist.getId().equals(fieldAnswer.getRecordId())) | `new ValidateException("单位名称已存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(field == null,"字段不存在")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) \|\| checkFields().contains(field.getFi...) | `new ValidateException("调用错误！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720` |
| `com.shy.common.exception.BizException` | `-` | L4722 if (isUserEdit && !field.getEditable()) | `new BizException("该字段无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723` |
| `com.shy.common.exception.BizException` | `-` | L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | `new BizException("信息无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L365 if (existsOfferNo(shId,memberNo,excludeOfferId)) | `new ValidateException("任职编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L366` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | `new ValidateException("会员编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L57 if (jobIds.isEmpty()) | `new ValidateException("未设置会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L167 if (user != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName())` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (company == null \|\| company.getId() == null) | `new ValidateException("数据异常!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (!jobList.isEmpty()) | `AssertUtils.error(branchIds.size() != 1,"职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L80 else !(committeeMember == null \|\| Boolean.TRUE.equals(committeeMember.getDeleted())) | `AssertUtils.error(member == null \|\| Boolean.TRUE.equals(member.getDeleted()) \|\| !Objects.equals(member.getShId(),shId),"会员信息不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1025`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1031`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L139`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L243`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L145`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L83`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L93`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`)

**静态分析诊断与截断提示**：

- `[WARNING] SQL_WRITE_TARGET_UNRESOLVED`：SET 的目标列无法全部绑定到具体表。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/178 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaAdminMemberApplyController#updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaAdminMemberApplyController.java#L49-L55`
- `[L1 service]` `com.shy.db.service.impl.UserApplyServiceImpl#updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1024-L1028`
- `[L2 service]` `com.shy.db.service.impl.UserApplyServiceImpl#updateMemberApplyFieldAnswer(com.shy.common.dto.SingleFieldAnswer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1030-L1070`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1215-L1218`
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#getByIdAndShId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1220-L1226`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#upsertSingleFieldAnswer(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4073-L4137`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2804-L2807`
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#update(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L687-L691`（条件：`L1055 if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty()))`）
- `[L3 service]` `com.shy.db.service.impl.UserApplyServiceImpl#syncApplyFieldToPool(com.shy.db.entity.XhyFormField,com.shy.db.entity.XhyFormPage,com.shy.db.entity.XhyMemberApply,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1072-L1097`
- `[L4 service]` `com.shy.db.service.impl.UserApplyServiceImpl#fillApplyDetail(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1228-L1240`
- `[L4 other]` `com.shy.common.util.FormAnswerUtils#normalizePresentAnswers(java.util.List,java.lang.String,com.shy.common.entity.FormParamLimit)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L75-L88`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1267-L1272`（条件：`L4079 else !(fieldAnswer.getAnswerId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669`（条件：`L4091 if (answerList.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(com.shy.db.entity.XhyFormField,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1282-L1309`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealAnswerScore(com.shy.db.entity.XhyFormAnswer,java.util.List,java.util.List,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4279-L4305`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#updateStatAns(com.shy.db.entity.XhyFormField,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4757-L4786`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealJump(com.shy.db.entity.XhyFormField,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4139-L4157`
- `[L4 service]` `com.shy.db.service.impl.UserApplyServiceImpl#resolveBizRecordId(com.shy.db.entity.XhyFormPage,com.shy.db.entity.XhyMemberApply,com.shy.common.dto.SingleFieldAnswer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyServiceImpl.java#L1099-L1113`
- `[L4 service]` `com.shy.db.service.impl.MemberServiceImpl#updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L322-L325`
- `[L5 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#setApplySubject(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L737-L754`
- `[L5 service]` `com.shy.db.service.impl.UserApplyAuditServiceImpl#getApplyFormId(com.shy.db.entity.XhyMemberApply)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/UserApplyAuditServiceImpl.java#L704-L718`
- `[L5 service]` `com.shy.db.service.impl.PractitionerServiceImpl#getTypeInfo(java.lang.Long)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerServiceImpl.java#L87-L91`（条件：`L1235 if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0)`）
