# `POST /open/ai/member/updateMember` — 修改会员

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `cccb6f78b51d4b7d` |
| 声明路径模板 | `/open/ai/member/updateMember` |
| 解析后路径 | `/open/ai/member/updateMember` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.ai.admin.AiMemberController#bindingForm(java.lang.String,com.shy.common.dto.SingleFieldAnswer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L58-L80` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：140） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `appKey` | `java.lang.String` | 是 | - |  |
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
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（22 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": -1
    },
    "errmsg": {
      "const": "answerId不能为空"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：开放平台 AI 修改会员单字段接口（POST /open/ai/member/updateMember），跳过网关认证与主体校验，通过 appKey 鉴权并核验 MEMBER_LIST_EDIT 按钮权限与租户归属后，在事务内按字段属性同步更新会员/任职/单位/用户/专委会/行业等关联表及表单答案，并发布 MemberModifyEvent。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | POST /open/ai/member/updateMember 命中 /open/** 安全链白名单并经频控、请求体缓存等过滤器后，若 fieldAnswer.getAnswerId() == null | 进入接口并执行基础参数非空校验 | AiMemberController#bindingForm, fieldAnswer.answerId | 直接返回 ResponseUtil.fail(-1, "answerId不能为空")（businessCode -1）；否则继续执行 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L58-63` |
| 2 | answerId 非空时，调用 adminService.getByAppKey(appKey) 查询 appKey 且 deleted=0 的记录 | 查询并校验 appKey 凭证 | xhy_admin | 若 admin == null 或 admin.getShId() == 0 抛出 BizException("无效凭证！")；否则获取管理员实体 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L65`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L340-348` |
| 3 | 非平台账号与超级管理员/技术支持时，经 xhy_admin_user_role 与 xhy_admin_role 查询按钮权限集合 | 校验管理员编辑会员按钮权限 | xhy_admin_user_role, xhy_admin_role | 若不包含 MEMBER_LIST_EDIT 权限，返回 ResponseUtil.fail(-1, "无操作权限")（businessCode -1）；否则继续 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L66-69`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/XhyAdminRoleServiceImpl.java#L219-229`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/XhyAdminRoleServiceImpl.java#L205-217`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L66-75` |
| 4 | 调用 formService.getAnswerById(fieldAnswer.getAnswerId()) 查询答案与表单字段（含从 Redis 读取选项计数回填） | 查询表单答案与字段配置并校验租户归属 | xhy_form_answer, xhy_form_field, Redis | 若 formAnswer == null 返回 businessCode -1（"answerId错误"）；若 admin.getShId() 与 formAnswer.getShId() 不等返回 businessCode -1（"无操作权限"）；否则将 formAnswer.getRecordId() 写入 fieldAnswer.recordId | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L70-77`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5240-5249`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L33-39`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-56`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L140-146` |
| 5 | 进入 MemberFormServiceImpl#updateBizFieldAnswer（@Transactional），查询 xhy_form_field 根字段后进入 memberFormFieldSideEffectHandler.onBeforeUpdateSingleField，按字段属性与业务分支条件触发不同表同步 | 开启事务查询根字段并按字段属性执行业务表前置副作用更新 | xhy_form_field, xhy_member, xhy_member_offer, zp_member_industry, xhy_company, zp_company_content, xhy_user, xhy_form_answer, xhy_practitioner, xhy_actor_type_ref, xhy_practitioner_type_config, xhy_practitioner_registration, zp_member_committee, zp_member_committee_log | 若 formField == null 或业务校验失败，抛出 ValidateException（businessCode 447）并回滚。校验通过时按分支更新 xhy_member、xhy_member_offer、zp_member_industry、xhy_company、zp_company_content、xhy_user、xhy_form_answer、zp_member_committee 及 zp_member_committee_log。从业登记及其关联表用于定位要同步的表单答案。 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L78`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L322-325`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L138-143`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L145-151`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-2669`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L52-59`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L44-53`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L54-63`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111-116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332` |
| 6 | 调用 formService.updateSingleFieldAns(fieldAnswer, false, false, null)（传入 isUserEdit=false, outerModify=false）；若字段存在于 StaticFieldPool 且非 ignoreTableField 与 bizFields 时追加更新静态列 | 保存表单答案、更新静态映射列、更新 Redis 选项计数并发布事件，最终返回成功响应 | xhy_form_answer, Redis, MemberModifyEvent | 更新 xhy_form_answer，按需增减 Redis 选项计数并发布 MemberModifyEvent，Controller 最终返回 ResponseUtil.ok()（businessCode 0） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-4746`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36`, `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L79` |

### 5.2 副作用汇总

- **db_write** `xhy_member, xhy_member_offer, zp_member_industry, zp_member_committee, zp_member_committee_log`：在字段副作用前置处理中，按字段属性及分支条件更新会员表 xhy_member（职务排序/会员编号等）、会员任职表 xhy_member_offer（职务与任职编号）、会员行业表 zp_member_industry（更新并批量插入）、专委会成员表 zp_member_committee（更新删除标记与批量插入）及日志表 zp_member_committee_log（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L39-46`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L130`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L332`）
- **db_write** `xhy_company, zp_company_content, xhy_user, xhy_form_answer`：在工作地或单位/个人表单字段分支下，更新 xhy_company、插入或更新 zp_company_content、更新 xhy_user。同步员工单位名称时更新 xhy_user 和 xhy_form_answer。同步注册单位名称时，根据从业登记及关联表匹配行，更新 xhy_form_answer。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48`, `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60`）
- **db_write** `xhy_form_answer`：在 upsertSingleFieldAnswer 与 updateSingleFieldAns 中更新 xhy_form_answer 表单答案及静态映射列（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36`）
- **cache_write** `Redis (Constants.FIELD_OPTION_COUNT 选项计数)`：当字段选项变更计数 diff != 0 时，调用 redisUtil.incr 更新 Redis 选项计数键（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`, `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`）
- **event_publish** `MemberModifyEvent`：保存表单答案后通过 SpringUtil.publishEvent 发布 MemberModifyEvent 事件（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`）

### 5.3 边界条件与异常分支

- 请求缺少必填参数 appKey 或 fieldAnswer → Spring MVC 参数绑定抛出 MissingServletRequestParameterException，由 GlobeExceptionHandler 返回 HTTP 200 / businessCode 443（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L60`）
- fieldAnswer.getAnswerId() == null → 直接返回 ResponseUtil.fail(-1, "answerId不能为空")（businessCode -1）（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L61-63`）
- appKey 对应 xhy_admin 记录不存在或 admin.getShId() == 0 → 抛出 BizException("无效凭证！")（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L345-347`）
- 操作人不具备 MEMBER_LIST_EDIT 按钮权限 → 返回 ResponseUtil.fail(-1, "无操作权限")（businessCode -1）（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L66-69`）
- 按 answerId 未查到 xhy_form_answer 记录 → 返回 ResponseUtil.fail(-1, "answerId错误")（businessCode -1）（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L70-73`）
- admin.getShId() 与 formAnswer.getShId() 不一致 → 返回 ResponseUtil.fail(-1, "无操作权限")（businessCode -1）（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L74-76`）
- formField == null 或 field == null（字段不存在） → 抛出 ValidateException("字段不存在")（businessCode 447）并触发事务回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L148`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717`）
- 字段前置副作用校验失败（如手机号格式错误/已被占用、单位名称为空或已存在、任职编号/会员编号已存在、未设置会员等级、职务信息有误、会员等级与类型不匹配、会员信息不存在等） → 抛出 ValidateException（businessCode 447）并回滚事务（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L107`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L116`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L119`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L366`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482`）
- 更新表单答案时未找到表单答案、匹配多条答案、得分计算异常或 Redis 选项计数扣减不足 → 抛出 ValidateException（businessCode 447）并回滚事务（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`）

### 5.4 静态不可判定 / 待核实项

- diagnostics 显示源码切片仅保留 24/140 个核心方法（SLICE_TRUNCATED），MemberFormFieldSideEffectHandlerImpl#onBeforeUpdateSingleField、UserIndustryServiceImpl#updateOrInsertUserIndustry、MemberFormFieldSideEffectHandlerImpl#updateOrInsertMemberCommittees 及 CompanyPoolFormSupport、MemberRowWriteSupport、OfferNoGenerateServiceImpl、FormServiceImpl#upsertSingleFieldAnswer 等未展开完整方法体，其内部具体条件分支与字段赋值明细无法仅靠切片完全确认，写表范围依据 staticFacts.dbOps 全闭包确定。
- @OpLogAnnotation(UPDATE_MEMBER_FIELD) 切面行为及 MemberModifyEvent 的下游事件监听器副作用未在当前切片中展开。
- FormServiceImpl#updateSingleFieldAns 中 answerMapper.updateSingleColumnById 对应的具体静态目标列依赖运行时 field.getFieldProperty() 与 StaticFieldPool 映射。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L344` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByPrimaryKey(answerId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5242` |
| `read` (SELECT) | `xhy_admin_role` | 无条件 | `adminRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/XhyAdminRoleServiceImpl.java#L215` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_admin_user_role` | 无条件 | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L74` |
| `write` (UPDATE) | `<unknown>` | L4743 if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) | `answerMapper.updateSingleColumnById(field.getShId(),staticField,fieldAnswer.getRecordId(),answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4744` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L34-36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByPrimaryKey(fieldId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3470` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3480` |
| `read` (SELECT) | `xhy_member_offer` | L63 if (member == null \|\| member.getDeleted()) | `memberOfferMapper.selectByPrimaryKey(offerId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L54` |
| `write` (DML) | `xhy_member_offer` | L63 if (member == null \|\| member.getDeleted()) | `memberOfferMapper.updateByPrimaryKeySelective(offer)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L58` |
| `write` (DML) | `xhy_member` | L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L52` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `write` (DML) | `xhy_company` | L75 if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty())) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L62` |
| `write` (UPDATE) | `xhy_member_offer` | L90 if (member == null \|\| Boolean.TRUE.equals(member.getDeleted())) | `memberOfferMapper.updateMemberNo(shId,offerId,StringUtils.isBlank(memberNo) ? null : memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L67` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L39-46` |
| `write` (DML) | `xhy_member` | L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) | `memberMapper.updateByPrimaryKeySelective(member)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L61` |
| `read` (SELECT) | `xhy_form_answer` | L4079 if (fieldAnswer.getAnswerId() != null) | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4081` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4134` |
| `read` (SELECT) | `xhy_member` | L48 if (oldJob == null \|\| !oldJob.equals(member.getJobId())) | `memberMapper.getJobMaxSortOrder(member.getShId(),member.getBranchId(),member.getJobId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L89` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1830-1832` |
| `read` (SELECT) | `zp_member_industry` | L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294` |
| `write` (DML) | `zp_member_industry` | L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty())) | `memberIndustryMapper.updateByExampleSelective(memberIndustry,example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| `read` (SELECT) | `xhy_member_offer` | L90 if (member == null \|\| Boolean.TRUE.equals(member.getDeleted())) | `memberOfferMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L504` |
| `read` (SELECT) | `xhy_user` | L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L166` |
| `read` (SELECT) | `xhy_global_form_config` | L109 if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_company` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyMapper.selectByPrimaryKey(company.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| `read` (SELECT) | `zp_company_content` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyContentMapper.selectByPrimaryKey(companyContent.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109` |
| `write` (DML) | `zp_company_content` | L110 if (content == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| `write` (DML) | `zp_company_content` | L110 else !(content == null) | `companyContentMapper.updateByPrimaryKeySelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| `write` (DML) | `xhy_company` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| `read` (SELECT) | `xhy_form_answer` | L4079 else !(fieldAnswer.getAnswerId() != null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1271` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(),field.getShId())` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4773` |
| `write` (DML) | `xhy_form_answer` | 无条件 | `answerMapper.updateByPrimaryKeySelective(answer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4785` |
| `read` (SELECT) | `zp_job` | L63 if (member == null \|\| member.getDeleted()) | `jobMapper.selectByPrimaryKey(jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L275` |
| `read` (SELECT) | `zp_job` | L63 if (member == null \|\| member.getDeleted()) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L828` |
| `read` (SELECT) | `xhy_member_offer` | L63 if (member == null \|\| member.getDeleted()) | `memberOfferMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L83` |
| `read` (SELECT) | `xhy_member` | L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty())) | `memberMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberNoOccupancyChecker.java#L52` |
| `read` (SELECT) | `xhy_user` | L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `write` (DML) | `xhy_user` | L113 if (subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L577` |
| `write` (UPDATE) | `xhy_user` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `read` (UPDATE_JOIN_READ) | `xhy_company` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L345 if (admin == null \|\| admin.getShId() == 0) | `new BizException("无效凭证！")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L346` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formField == null,"字段不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L105 if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) | `AssertUtils.error(!PhoneUtil.isPhone(mobile),"手机号码格式错误，仅支持大陆及港澳台！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L107` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L113 else !(subjectEnum == SubjectEnum.PERSON_FIELD_FORM) | `AssertUtils.error(StringUtils.isBlank(companyName),"单位名称不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L116` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L118 if (exist != null && !exist.getId().equals(fieldAnswer.getRecordId())) | `new ValidateException("单位名称已存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L119` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(field == null,"字段不存在")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4718 if (outerModify && (bizFields().contains(field.getFieldProperty()) \|\| checkFields().contains(field.getFi...) | `new ValidateException("调用错误！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4720` |
| `com.shy.common.exception.BizException` | `-` | L4722 if (isUserEdit && !field.getEditable()) | `new BizException("该字段无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4723` |
| `com.shy.common.exception.BizException` | `-` | L4725 if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) | `new BizException("信息无法修改！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4726` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L365 if (existsOfferNo(shId,memberNo,excludeOfferId)) | `new ValidateException("任职编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/OfferNoGenerateServiceImpl.java#L366` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L72 if (existsMemberNo(shId,branchId,memberNo,memberId)) | `new ValidateException("会员编号:{}已存在！",memberNo)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberRowWriteSupport.java#L73` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4082 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4083` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4095 if (answerList.isEmpty()) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4096` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4104 if (pageAnswers.size() != 1) | `new ValidateException("修改失败！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4105` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4109 if (answer == null) | `new ValidateException("参数错误，未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4110` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `new ValidateException("保存失败，计算得分异常！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4124` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L57 if (jobIds.isEmpty()) | `new ValidateException("未设置会员等级！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L58` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L167 if (user != null) | `new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}",user.getUsername(),user.getCompanyName())` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L168` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (company == null \|\| company.getId() == null) | `new ValidateException("数据异常!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L4774 if (answer == null) | `new ValidateException("未找到表单答案！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4775` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L96 if (!jobList.isEmpty()) | `AssertUtils.error(branchIds.size() != 1,"职务信息有误！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L80 else !(committeeMember == null \|\| Boolean.TRUE.equals(committeeMember.getDeleted())) | `AssertUtils.error(member == null \|\| Boolean.TRUE.equals(member.getDeleted()) \|\| !Objects.equals(member.getShId(),shId),"会员信息不存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L482` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L80 else !(committeeMember == null \|\| Boolean.TRUE.equals(committeeMember.getDeleted())) | `AssertUtils.error(true,message)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L182` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L68 if (!CollUtil.isEqualList(jobIds,oldJobIds)) | `AssertUtils.error(!matched,"会员等级与会员类型不匹配，请重新选择")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L146` |
| `com.shy.common.exception.BizException` | `-` | L37 if (request == null) | `new BizException("系统异常，未获取到请求")` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L38` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L44 if (authentication == null) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L45` |
| `com.shy.common.exception.BizException` | `-` | L178 if (parser.pos != s.length()) | `new BizException("统计计算公式解析异常：存在多余字符")` | `xhy-common/src/main/java/com/shy/common/util/StatFormulaUtil.java#L179` |
| `com.shy.common.exception.AuthorityExpiredException` | `-` | L134 if (mustExist && StringUtils.isBlank(token)) | `new AuthorityExpiredException()` | `xhy-common/src/main/java/com/shy/common/util/TokenUtils.java#L135` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L139`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4074`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L145`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L83`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberCommitteeServiceImpl.java#L93`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4136`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[WARNING] SQL_WRITE_TARGET_UNRESOLVED`：SET 的目标列无法全部绑定到具体表。
- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/140 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.ai.admin.AiMemberController#bindingForm(java.lang.String,com.shy.common.dto.SingleFieldAnswer)` → `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiMemberController.java#L58-L80`
- `[L1 service]` `com.shy.db.service.impl.AdminServiceImpl#getByAppKey(java.lang.String)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L339-L349`
- `[L1 service]` `com.shy.db.service.impl.XhyAdminRoleServiceImpl#getEffectiveButtonPermission(java.lang.Integer,com.shy.db.entity.XhyAdmin,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/XhyAdminRoleServiceImpl.java#L219-L229`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getAnswerById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5240-L5249`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L322-L325`
- `[L2 service]` `com.shy.db.service.impl.XhyAdminRoleServiceImpl#getButtonPermission(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/XhyAdminRoleServiceImpl.java#L205-L217`
- `[L2 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L2 service]` `com.shy.db.service.impl.MemberFormServiceImpl#updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L138-L143`
- `[L3 service]` `com.shy.db.service.impl.AdminUserRoleServiceImpl#getAdminUserRoles(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L66-L75`
- `[L3 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`
- `[L3 service]` `com.shy.db.service.impl.MemberFormServiceImpl#updateBizFieldAnswer(com.shy.common.dto.SingleFieldAnswer,boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L145-L151`
- `[L4 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2659-L2669`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getRootField(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3483-L3496`
- `[L4 service]` `com.shy.db.service.impl.MemberFormFieldSideEffectHandlerImpl#onBeforeUpdateSingleField(com.shy.common.dto.SingleFieldAnswer,com.shy.db.entity.XhyFormField,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L57-L127`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#updateSingleFieldAns(com.shy.common.dto.SingleFieldAnswer,boolean,boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4714-L4746`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3468-L3471`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldById(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3473-L3481`
- `[L5 service]` `com.shy.db.service.impl.MemberOfferWriteServiceImpl#updateJob(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferWriteServiceImpl.java#L52-L59`（条件：`L63 if (member == null || member.getDeleted())`）
- `[L5 service]` `com.shy.db.service.impl.MemberSortServiceImpl#setMemberSort(com.shy.db.entity.XhyMember,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSortServiceImpl.java#L44-L53`（条件：`L68 if (!CollUtil.isEqualList(jobIds,oldJobIds))`）
- `[L5 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#updateOrInsertUserIndustry(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L52-L78`（条件：`L72 if (formField.getFieldProperty().equals(INDUSTRY_IDS.getFieldProperty()))`）
- `[L5 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#updateWorkPlace(java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L54-L63`（条件：`L75 if (formField.getFieldProperty().equals(WORK_PLACE.getFieldProperty()))`）
- `[L5 service]` `com.shy.db.service.impl.MemberFormFieldSideEffectHandlerImpl#updateOrInsertMemberCommittees(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormFieldSideEffectHandlerImpl.java#L129-L133`（条件：`L80 else !(committeeMember == null || Boolean.TRUE.equals(committeeMember.getDeleted()))`）
- `[L5 other]` `com.shy.common.util.FormAnswerUtils#getAnswer(java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L31-L38`（条件：`L87 if (formField.getFieldProperty().equals(MEMBER_NO.getFieldProperty()))`）
