# `POST /open/activity/certAward` — certAward

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `3efb86fb4cff2c83` |
| 声明路径模板 | `/open/activity/certAward` |
| 解析后路径 | `/open/activity/certAward` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.thirdPlatform.controller.OpenActivityController#certAward(com.shy.open.thirdPlatform.dto.CertAwardDto,java.lang.String,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L112-L173` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：292） |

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
| `body` | `dto` | `com.shy.open.thirdPlatform.dto.CertAwardDto` | 是 | - |  |
| `queryOrForm` | `appId` | `java.lang.String` | 是 | - |  |
| `queryOrForm` | `secret` | `java.lang.String` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.open.thirdPlatform.dto.CertAwardDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `userId` | `java.lang.Long` | 是 | NotNull |  |
| `certId` | `java.lang.Integer` | 是 | NotNull |  |
| `activityNumber` | `java.lang.String` | 否 | - |  |
| `certInfos` | `java.util.List<com.shy.open.thirdPlatform.dto.PermitResult>` | 否 | - |  |
| `certInfos[].id` | `java.lang.Long` | 否 | - | 对应字段permit的id |
| `certInfos[].title` | `java.lang.String` | 否 | - |  |
| `certInfos[].value` | `java.lang.String` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `456` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 业务校验/异常抛出（1 处） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（77 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 456
    },
    "errmsg": {
      "const": "未找到证书字段！"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：POST /open/activity/certAward 为开放平台证书颁发接口（安全链白名单 /open/**），通过 appId/secret 校验开放账号与 IP 白名单，校验可选活动通行证及目标用户所属租户权限后，按证书模板组装表单字段并调用 certService.createMemberCert(memberCertDto, true) 事务创建或更新会员证书，返回对应环境的 H5 证书提示链接。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | HTTP POST /open/activity/certAward 到达网关/控制器 | 请求进入 /open/activity/certAward，跳过安全链认证并经过全局 IP+URI 频控、请求体缓存合并及参数解析；若缺少必填参数 appId、secret 或请求体绑定校验失败，由 GlobeExceptionHandler 返回业务码 443。 | OpenActivityController#certAward | 参数绑定通过后进入控制器逻辑，否则返回业务码 443 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L112-113` |
| 2 | 每次请求必执行 | 调用 OpenAccountService.check(appId, secret) 校验开放账号凭证、客户端 IP（优先取 X-Real-IP）白名单及关联商会集合 shIds，查询 zp_open_account 表。 | zp_open_account | appId 或 secret 为 null 抛 NoAuthorityException（业务码 426）；账号不存在、IP 不在 whiteList 或 shIds 为空分别抛 ValidateException（业务码 447）；校验通过返回 shIds | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L116`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L31-52`, `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L22-34` |
| 3 | StringUtils.isNotBlank(dto.getActivityNumber()) | 调用 ActivityUserServiceImpl.getByActivityNumber -> SignUpUserBasicServiceImpl.getByScanCode 按 scanCode 查询 xhy_sign_up_user 表。 | xhy_sign_up_user | 记录不存在或 registrationStatus != 1 抛 ValidateException("无效通行证！")（业务码 447）；否则将 signUpUser.getId() 写入 memberCertDto.signUserId | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L119-122`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L2346-2353`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L309-314` |
| 4 | 凭证及可选通行证校验通过后 | 调用 MemberUserService.getByIdWithMemberInfo(dto.getUserId()) 查询 xhy_user、xhy_member_user、xhy_member、xhy_member_offer 填充会员信息，并校验 user 非空且 user.getShId() 在 shIds 内。 | xhy_user, xhy_member_user, xhy_member, xhy_member_offer | user == null 抛 ValidateException("未找到用户信息")（业务码 447）；!shIds.contains(user.getShId()) 抛 ValidateException("无访问权限 -412")（业务码 447） | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L124-126`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-50`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-91`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-47` |
| 5 | 用户与权限校验通过后 | 调用 certService.getPermitList(dto.getCertId(), false) 读取 zp_cert 与 xhy_form_field（多模板时另读 zp_cert、zp_member_cert），按 dto.getCertInfos() 匹配字段及选项并组装 memberCertDto（genCertNo=false, applyStatus=0）。 | zp_cert, xhy_form_field, zp_member_cert | 模板不存在抛 ValidateException（业务码 447）；若返回 permitDto == null 则直接返回业务码 456（"未找到证书字段！"）；否则完成字段答案对象构建 | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L128-157`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L302-328` |
| 6 | 进入证书颁发主事务（operateByAdmin=true） | 在 @Transactional 事务中调用 certService.createMemberCert(memberCertDto, true)，读取校验 zp_cert、xhy_cert_audit、xhy_member、zp_chamber_branch、zp_job、xhy_global_config，对 zp_member_cert 执行查重及更新或新增（updateByPrimaryKey / insertSelective），并按需更新或插入 zp_member_cert_attach。 | zp_member_cert, zp_member_cert_attach, zp_cert, xhy_cert_audit, xhy_member | 校验失败抛 ValidateException（业务码 447）并回滚；成功则持久化 zp_member_cert 与 zp_member_cert_attach | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L161`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L127-221`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| 7 | 在 createMemberCert 事务内保存表单字段及处理学时分支 | 保存证书表单答案：读取 xhy_global_form_config、xhy_form、xhy_form_page、xhy_form_field、xhy_form_answer，向 xhy_form_answer 批量写入或更新答案；若为默认学时证书分支（isDefaultClassHourCert），校验并释放或绑定 xhy_member_class_hour（releaseByMcIds / bindByIdsIfFree）。 | xhy_form_answer, xhy_member_class_hour | 更新 xhy_form_answer 与 xhy_member_class_hour（若适用），校验不通过抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L576` |
| 8 | StringUtils.isBlank(memberCert.getCertNo()) 需自动生成编号时 | 读取编号规则并在独立事务（REQUIRES_NEW）中分配证书编号：更新 xhy_no_rule（incrCurrentValue / batchUpdateSelective），或按职务级别/标签/分支类型读取、插入及递增更新 xhy_no_job_level_config。 | xhy_no_rule, xhy_no_job_level_config | 生成并占用编号序号，更新 xhy_no_rule 与 xhy_no_job_level_config；未配置递增规则抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135` |
| 9 | 触发证书变更记录或审批流程（如 certAudit != null 或重提变更）时 | 在证书变更/审批分支，新增或更新 xhy_cert_change_result 与 xhy_member_cert_change；启动或推进审批流读写 xhy_process_node、xhy_admin、xhy_admin_user_role、xhy_oa_apply，写入或更新 xhy_process 并插入 xhy_process_log；若流程回调进入 ProjectDeclareProcessCallback 且 CollUtil.isNotEmpty(nodes)，调用 Feign 客户端 com.shy.common.client.DeclareClient#getRecordById(java.lang.Long) 请求 xhy-declare 服务 GET /admin/declaration/server/getRecordById。 | xhy_cert_change_result, xhy_member_cert_change, xhy_process, xhy_process_log, com.shy.common.client.DeclareClient#getRecordById(java.lang.Long) | 完成 xhy_cert_change_result、xhy_member_cert_change、xhy_process、xhy_process_log 写入与流程节点事件发布，并按条件完成外部申报服务查询 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |
| 10 | createMemberCert 完成或抛出 IllegalAccessException 时 | 清理 Redis 证书统计缓存 MC_COUNT，按条件发布 MemberCertWxNotifyEvent、MemberCertCreateEvent、MemberCertOfferBindEvent；控制层捕获 IllegalAccessException 时返回业务码 456，成功则按 Constants.isProd() 组装 H5 证书链接并返回 ResponseUtil.ok(map)。 | OpenActivityController#certAward | 成功返回 HTTP 200 业务码 0 及 {"h5": "..."}，发生 IllegalAccessException 返回业务码 456 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L162-172` |

### 5.2 副作用汇总

- **db_write** `zp_member_cert`：在 certDto.getChangeId() != null && certDto.getMemberCertId() != null 分支执行 updateByPrimaryKey，或在新增证书分支执行 insertSelective，写入/更新会员证书主表 zp_member_cert。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775`）
- **db_write** `zp_member_cert_attach`：根据附件记录是否已存在，对 zp_member_cert_attach 执行 updateByPrimaryKeySelective 或 insertSelective。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690`）
- **db_write** `xhy_form_answer`：在保存证书表单答案分支，向 xhy_form_answer 批量插入或更新字段答案（batchInsertSelectiveWithoutGeneratedKeys / batchUpdateSelective / updateByExampleSelective）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`）
- **db_write** `xhy_member_class_hour`：若命中默认学时证书分支 isDefaultClassHourCert(certDto)，对 xhy_member_class_hour 执行 releaseByMcIds 释放占用及 bindByIdsIfFree 绑定学时。（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L576`）
- **db_write** `xhy_no_rule`：在 certNo 为空需分配编号时，通过独立事务更新 xhy_no_rule 递增序号（incrCurrentValue）及批量更新编号片段（batchUpdateSelective）。（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L447`）
- **db_write** `xhy_no_job_level_config`：在按职务级别/标签/分支类型分配编号分支，对 xhy_no_job_level_config 执行 insertSelective 或递增更新（incrJobLevelCurrentValue / incrTagCurrentValue / incrBranchCurrentValue）。（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L97`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L100`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`, `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L135`）
- **db_write** `xhy_cert_change_result`：在证书变更或审核流程分支，对 xhy_cert_change_result 执行 insertSelective 或 updateByPrimaryKeySelective 保存待审核/变更结果快照。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109`）
- **db_write** `xhy_member_cert_change`：在证书变更或回写流程 ID 分支，对 xhy_member_cert_change 执行 insertSelective 或 updateByPrimaryKeySelective。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484`）
- **db_write** `xhy_process`：在启动或流转审批流程时，对 xhy_process 执行 insertSelective、updateByPrimaryKeySelective 或 updateByExampleSelective。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L75`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L93`）
- **db_write** `xhy_process_log`：在启动或推进审批流程时，向 xhy_process_log 插入流程操作日志（insertSelective）。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **feign** `com.shy.common.client.DeclareClient -> GET /admin/declaration/server/getRecordById`：触发条件：流程回调进入 ProjectDeclareProcessCallback 且 L53 if (CollUtil.isNotEmpty(nodes)) 成立时，通过 Feign 客户端 com.shy.common.client.DeclareClient#getRecordById(java.lang.Long) 调用 xhy-declare 服务 GET /admin/declaration/server/getRecordById 查询申报记录。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **cache** `Redis (MC_COUNT / FIELD_OPTION_COUNT)`：批量删除 Redis 证书计数缓存 Constants.MC_COUNT + shId + ":*"；若表单选项启用计数，读取并按 diff 增减 Redis 键 FIELD_OPTION_COUNT 计数。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L258`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）
- **event** `ApplicationEventPublisher / SpringUtil`：发布 Spring 应用事件：MemberCertCreateEvent、MemberCertWxNotifyEvent（userId 非空且不为0且 noticeReceiver=true）、MemberCertOfferBindEvent（offerId > 0）、UserPersonInfoSyncEvent（updateUserInfo=true）及流程节点/终审事件。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 appId、secret 或请求体校验/绑定异常 → 由 GlobeExceptionHandler 处理 MissingServletRequestParameterException 等绑定异常，返回 HTTP 200，业务码 443。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L112-113`）
- appId == null || appSecret == null → 抛出 NoAuthorityException，返回 HTTP 200，业务码 426。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L32-34`）
- openAccount 不存在、客户端 IP 不在 whiteList 内或 shIds 为空 → 分别抛出 ValidateException（"非法请求-411" / "无访问权限-412" / "无访问权限-413"），返回 HTTP 200，业务码 447。（`xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L40-49`）
- dto.activityNumber 非空白且对应报名记录不存在或 registrationStatus != 1 → 抛出 ValidateException("无效通行证！")，返回 HTTP 200，业务码 447。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L119-122`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L2349-2351`）
- user == null 或 !shIds.contains(user.getShId()) → 通过 AssertUtils.error 抛出 ValidateException（"未找到用户信息" / "无访问权限 -412"），返回 HTTP 200，业务码 447。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L125-126`）
- 证书模板不存在（cert == null）或控制层收到 permitDto == null → Service 抛出 ValidateException("证书模板不存在")（业务码 447）；若 getPermitList 返回 null，控制器返回 ResponseUtil.fail(456, "未找到证书字段！")。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307`, `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L129-131`）
- createMemberCert 执行过程中的业务校验失败（如证书不存在/不允许上传/重复申请/单位或身份证或编号冲突/表单或学时或流程状态不合法/编号规则缺失等） → 抛出 ValidateException（业务码 447）或 BizException，触发事务回滚。（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L131`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L634`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523`）
- certService.createMemberCert 抛出 IllegalAccessException → 控制器记录错误日志并返回 ResponseUtil.fail(456, "证书生成失败！")。（`xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L167-170`）

### 5.4 静态不可判定 / 待核实项

- diagnostics 提示源码切片被截断（仅保留 24/289 个核心方法），MemberCertLifecycleSupport#createMemberCert 及下层表单、学时、编号、流程引擎方法体未完全展开，各条件分支（如是否实际进入学时绑定、编号分配、审批流程及 ProjectDeclareProcessCallback 调用 DeclareClient）在当前调用参数组合（如 genCertNo=false、applyStatus=0、operateByAdmin=true）下哪些会实际激活无法仅凭截断切片完全判定。
- OpenActivityController#certAward 第 121 行直接调用 signUpUser.getId()（依赖 getByActivityNumber 非空校验），以及 CertAwardDto 的 @Validated 字段约束和 dto.getCertInfos() 为 null 时的防护未在切片中展开。
- Constants.isProd() 对应的生产/非生产环境判定逻辑依赖外部配置，静态切片未展开。
- XhyMemberClassHourMapper.xml（foreach）、XhyFormAnswerMapper.xml（foreach/if/trim）、XhyProcessLogMapper.xml（if）包含 MyBatis 动态 SQL 标签，具体 SQL 语句及条件分支取决于运行时入参。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_open_account` | 无条件 | `openAccountMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L39` |
| `read` (SELECT) | `xhy_sign_up_user` | L119 if (StringUtils.isNotBlank(dto.getActivityNumber())) | `signUpUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L313` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L305` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L306` |
| `read` (SELECT) | `xhy_member_user` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberUserMapper.getMemberInfoByUserId(userId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L127` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L18-28` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L37` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L800` |
| `read` (SELECT) | `xhy_cert_audit` | 无条件 | `certAuditMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_member_cert_change` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L224` |
| `read` (SELECT) | `zp_member_cert` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L229` |
| `write` (DML) | `zp_member_cert` | L139 if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) | `memberCertMapper.updateByPrimaryKey(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L250` |
| `read` (SELECT) | `zp_member_cert` | L135 if (!operateByAdmin) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L736` |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.insertSelective(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L775` |
| `read` (SELECT) | `xhy_member_cert_change` | L461 if (certAudit != null) | `memberCertChangeMapper.selectByPrimaryKey(changeId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L476` |
| `write` (DML) | `xhy_member_cert_change` | L477 if (change.getProcessId() == null) | `memberCertChangeMapper.updateByPrimaryKeySelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L131` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L332` |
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
| `read` (SELECT) | `zp_job` | 无条件 | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `zp_cert` | L324 if (Boolean.TRUE.equals(cert.getMultiTemplate())) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L831` |
| `read` (SELECT) | `zp_member_cert` | L832 if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) | `memberCertMapper.selectByPrimaryKey(memberCertId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L833` |
| `write` (UPDATE) | `xhy_member_class_hour` | L251 if (isDefaultClassHourCert(certDto)) | `classHourMapper.releaseByMcIds(shId,batch)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L596` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L439-449` |
| `read` (SELECT) | `xhy_member_class_hour` | 无条件 | `classHourMapper.selectApplyClassHours(shId,userId,ids,allowOccupiedMcId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L632` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberClassHourMapper.xml#L467-483` |
| `read` (SELECT) | `zp_member_cert_attach` | 无条件 | `memberCertAttachMapper.selectByPrimaryKey(memberCert.getId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L672` |
| `write` (DML) | `zp_member_cert_attach` | L674 if (exist != null) | `memberCertAttachMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679` |
| `write` (DML) | `zp_member_cert_attach` | L674 else !(exist != null) | `memberCertAttachMapper.insertSelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| `read` (SELECT) | `zp_cert` | L642 if (memberCert.getExpireTime() == null) | `certMapper.selectByPrimaryKey(memberCert.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L651` |
| `read` (SELECT) | `xhy_form_field` | L382 if (certNoField == null) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(user == null,"未找到用户信息")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L125` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!shIds.contains(user.getShId()),"无访问权限 -412")` | `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L126` |
| `com.shy.common.exception.NoAuthorityException` | `426` | L32 if (appId == null \|\| appSecret == null) | `new NoAuthorityException()` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L33` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L40 if (openAccount == null) | `new ValidateException("非法请求-411")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L41` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L44 if (CollUtil.isNotEmpty(openAccount.getWhiteList()) && !openAccount.getWhiteList().contains(clientIp)) | `new ValidateException("无访问权限-412")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L45` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L47 if (CollUtil.isEmpty(openAccount.getShIds())) | `new ValidateException("无访问权限-413")` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L48` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2349 if (signUpUser == null \|\| signUpUser.getRegistrationStatus() != 1) | `new ValidateException("无效通行证！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L2350` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(cert == null,"证书模板不存在")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L307` |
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
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L318`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1468`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L127`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L581`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberClassHourServiceImpl.java#L560`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L194`); `publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L202`); `batchDel` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L218`); `batchDel` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L258`); `publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`); `execute` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L112`); `scan` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L117`); `delete` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L125`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L128`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/292 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.thirdPlatform.controller.OpenActivityController#certAward(com.shy.open.thirdPlatform.dto.CertAwardDto,java.lang.String,java.lang.String)` → `xhy-open-api/src/main/java/com/shy/open/thirdPlatform/controller/OpenActivityController.java#L112-L173`
- `[L1 service]` `com.shy.db.service.OpenAccountService#check(java.lang.String,java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/OpenAccountService.java#L31-L52`
- `[L1 service]` `com.shy.db.service.impl.ActivityUserServiceImpl#getByActivityNumber(java.lang.String)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityUserServiceImpl.java#L2346-L2353`（条件：`L119 if (StringUtils.isNotBlank(dto.getActivityNumber()))`）
- `[L1 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L132-L136`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getPermitList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L307-L310`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#createMemberCert(com.shy.db.dto.MemberCertDto,boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L317-L321`
- `[L2 other]` `com.shy.common.util.IpUtil#getClientIp()` → `xhy-common/src/main/java/com/shy/common/util/IpUtil.java#L18-L34`
- `[L2 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getByScanCode(java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L186-L189`（条件：`L119 if (StringUtils.isNotBlank(dto.getActivityNumber()))`）
- `[L2 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getByIdWithMemberInfo(java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L42-L50`
- `[L2 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getPermitList(java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L297-L300`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#createMemberCert(com.shy.db.dto.MemberCertDto,boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1467-L1471`
- `[L3 other]` `com.shy.common.util.RequestContextUtil#getRequest()` → `xhy-common/src/main/java/com/shy/common/util/RequestContextUtil.java#L21-L27`
- `[L3 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getByScanCode(java.lang.String)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L309-L314`（条件：`L119 if (StringUtils.isNotBlank(dto.getActivityNumber()))`）
- `[L3 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L3 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#setMemberInfos(com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L61-L91`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getPermitList(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L302-L328`
- `[L3 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#createMemberCert(com.shy.db.dto.MemberCertDto,boolean)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L127-L221`
- `[L4 service]` `com.shy.db.service.impl.MemberUserQueryServiceImpl#getMemberInfoByUserId(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserQueryServiceImpl.java#L125-L132`
- `[L4 component]` `com.shy.db.service.support.MemberOfferQuerySupport#getByUserId(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L26-L38`
- `[L4 component]` `com.shy.db.service.support.MemberOfferJobNameSupport#fillJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferJobNameSupport.java#L32-L46`
- `[L4 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getNotExpiredMemberId(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L80-L90`（条件：`L77 if (!memberList.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getMultiTemplatePageIds(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L280-L295`（条件：`L324 if (Boolean.TRUE.equals(cert.getMultiTemplate()))`）
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#getCertByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L796-L801`
