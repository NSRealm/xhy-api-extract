# `POST /minaAdmin/user/list` — 会员列表

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5d5eae2ddf8f884c` |
| 声明路径模板 | `/minaAdmin/user/list` |
| 解析后路径 | `/minaAdmin/user/list` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.minaAdmin.controller.MinaUserController#memberList(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L50-L56` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：53） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.login-info` | 服务端向标注 @LoginInfo 的 XhyPrincipal 形参注入完整登录主体（含 id、shId、username、mobile、adminBranch、isAdmin、userId、memberId、offerId、companyId、isMember、principalType[1=ADMIN/2=USER/3=LOGIN/5=COMPANY]），调用方无需传参；正常非白名单接口未登录由安全链拦 401。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `memberSearchBo` | `com.shy.db.bo.MemberSearchBo` | 是 | - |  |

#### 请求对象展开：`memberSearchBo` (`com.shy.db.bo.MemberSearchBo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `exportTitle` | `java.lang.String` | 否 | - |  |
| `needAttachments` | `java.lang.Boolean` | 否 | - |  |
| `needPage` | `java.lang.Boolean` | 否 | - |  |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `sortField` | `java.lang.String` | 否 | - | 列表排序字段以及排序方式 |
| `sortType` | `java.lang.String` | 否 | - |  |
| `keyword` | `java.lang.String` | 否 | - |  |
| `page` | `java.lang.Integer` | 是 | NotNull, Min | 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，导出、详情等不分页入参不受影响。 |
| `size` | `java.lang.Integer` | 是 | NotNull, Min |  |
| `searchCondition` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 否 | - |  |
| `searchCondition[].staticFieldId` | `java.lang.Long` | 否 | - | 默认字段的常量id |
| `searchCondition[].fieldId` | `java.lang.Long` | 否 | - |  |
| `searchCondition[].fieldName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].fieldProperty` | `java.lang.String` | 否 | - |  |
| `searchCondition[].canVague` | `java.lang.Boolean` | 否 | - | 是否支持模糊查询 |
| `searchCondition[].select` | `boolean` | 否 | - | 是否是下拉选择 |
| `searchCondition[].region` | `boolean` | 否 | - | 是否是区域选择 |
| `searchCondition[].isBiz` | `boolean` | 否 | - | 是否是业务字段 |
| `searchCondition[].keyword` | `java.lang.String` | 否 | - | 输入的关键字 |
| `searchCondition[].optionId` | `java.lang.String` | 否 | - | 选项id |
| `searchCondition[].optionIds` | `java.util.List<java.lang.String>` | 否 | - | 多选条件的选项id列表；同一字段内按任一选项命中 |
| `searchCondition[].paramType` | `java.lang.String` | 否 | - | 字段类型 |
| `searchCondition[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `searchCondition[].idxName` | `java.lang.String` | 否 | - |  |
| `searchCondition[].startTime` | `java.lang.String` | 否 | - | 日期类型的字段选择的时区间 |
| `searchCondition[].endTime` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - |  |
| `searchCondition[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `searchCondition[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `searchCondition[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `searchCondition[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `searchCondition[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `searchCondition[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `searchCondition[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `searchCondition[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `searchCondition[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `searchCondition[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `searchCondition[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `searchCondition[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `searchCondition[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `searchCondition[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `searchCondition[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `searchCondition[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `searchCondition[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `searchCondition[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `searchCondition[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `searchCondition[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `searchCondition[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `searchCondition[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `searchCondition[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `searchCondition[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `searchCondition[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `searchCondition[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `searchCondition[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `searchCondition[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端小程序会员列表查询接口：注入登录主体信息后先构建多维度预查询过滤条件（行业、标签、动态表单、从业类型、证书模板等），空命中时直接短路返回；否则分页执行多表动态 SQL 查询会员主列表，依次回填动态表单答案与联系人/代表人、会员标签及资料未读修改状态，最终经 @DesensitizationData 脱敏后返回列表与总数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（上下文与请求体绑定通过后执行） | 接收管理端小程序请求体 MemberSearchBo 与 @LoginInfo 注入的 XhyPrincipal（经全局频控、Bearer 认证、管理端主体校验、请求签名、TenantShIdBody.shId 租户覆盖），转发至 MemberServiceImpl.searchMembers 与 MemberSearchServiceImpl.searchMembers | MinaUserController#memberList, MemberSearchServiceImpl#searchMembers | 进入会员条件检索流程（默认传参 fillAnswers=true） | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L50-56`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L514-517`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L97-101` |
| 2 | 无条件（进入 buildSearchFilter，内部各维度的预查询仅在对应请求过滤条件非空时触发） | 调用 buildSearchFilter(memberSearchBo, userId, currentAdminBranch, currentAdminLevel) 构建过滤条件：基础流程读取 xhy_admin、xhy_user、xhy_global_config、zp_chamber_branch；并按入参条件分支分别执行预查询：仅在 CollUtil.isNotEmpty(memberSearchBo.getIndustryIds()) 时查询 zp_member_industry；仅在 CollUtil.isNotEmpty(memberSearchBo.getTagIds()) 时查询 xhy_tag_subject；仅在 CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()) 时查询 xhy_global_form_config、xhy_form_field 与 xhy_form_answer（动态 SQL）；仅在 memberSearchBo.getPractitionerTypeId() != null 时联表查询 xhy_practitioner、xhy_actor_type_ref、xhy_actor_type；仅在 memberSearchBo.getHasCert() != null 时查询默认证书模板（涉及 zp_cert、zp_cert_page、zp_cert_page_content，若 certId == null 抛 ValidateException） | xhy_admin, xhy_user, xhy_global_config, zp_chamber_branch, zp_member_industry, xhy_tag_subject, xhy_global_form_config, xhy_form_field, xhy_form_answer, xhy_practitioner, xhy_actor_type_ref, xhy_actor_type, zp_cert, zp_cert_page, zp_cert_page_content | 生成 MemberSearchFilter；若表单条件无命中且 throwException=true 或证书模板缺失则抛 ValidateException（业务码 447） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L132`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L168-312`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-76`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-59`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-400`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L265-271`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-309`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-2532`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48`, `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L77-80`, `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L267-315`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |
| 3 | 仅在 if (filter.empty) 时触发 | 判断预查询结果，直接返回 new ArrayList<>(0) 跳过主表查询 | MemberSearchFilter.empty | 短路返回空会员列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L134-136` |
| 4 | 仅在 !(filter.empty) 时触发（其中分页仅在 page 与 size 均非空时触发） | 在 !filter.empty 时执行主列表查询：仅在 memberSearchBo.getPage() != null && memberSearchBo.getSize() != null 时调用 PageHelper.startPage 开启分页；随后执行动态 SQL memberMapper.getMembersByCondition 联表查询 xhy_member、xhy_member_offer、zp_job、xhy_company、xhy_user、xhy_admin、zp_member_cert；仅在 if (memberSearchBo.isOfferList()) 时将 memberType 设为 4 | xhy_member, xhy_member_offer, zp_job, xhy_company, xhy_user, xhy_admin, zp_member_cert | 得到会员列表与分页上下文 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L138-148`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| 5 | 仅在 if (fillAnswers) 时触发（本接口内部调用固定传入 true） | 调用 memberFormService.fillMemberListFieldAnswers 回填会员动态表单答案：按 userType == null、userType == 1 及 fillAnswers 条件查询联系人/代表人（xhy_member_user、xhy_member、xhy_user），读取 xhy_form_field 与 xhy_form_page（仅在 memberType == null \|\| memberType == 0 时），并在 e.getCounterEnable() && e.getOption() != null 时读取 Redis 选项计数 | xhy_member_user, xhy_member, xhy_user, xhy_form_field, xhy_form_page, Redis(FIELD_OPTION_COUNT) | 会员列表项回填表单字段答案与联系人/代表人信息 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L125`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L150-152`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L153-233`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870-878`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-387`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| 6 | 无条件（主列表查询返回后执行） | 调用 fillMemberTags(shId, memberList) 读取租户全量标签 xhy_tag；并在 subjectIds 非空时读取 xhy_tag_subject 拼接回填每条记录的 memberTags | xhy_tag, xhy_tag_subject | 完成会员标签名称回填 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L103`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L340-351`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L63-68`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-284` |
| 7 | 无条件组装返回 Map（仅在 !userList.isEmpty() 时触发 zp_user_modify_log 查询） | 组装包含 list 与 count（PageInfo.of(memberList).getTotal()）的 Map；仅在 if (!userList.isEmpty()) 时调用 getModifyUnRead 查询表 zp_user_modify_log（type=1, readStatus=0）并回填每条记录的 modifyRead 状态 | zp_user_modify_log | 完成未读修改状态回填并构造结果 Map | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L105-109`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L795-813` |
| 8 | 无条件（查询与装配完成后执行） | Controller 返回 ResponseUtil.ok(map)，并经 @DesensitizationData 响应脱敏拦截器处理后输出（HTTP 200，业务码 0） | ResponseUtil.ok(map) | 返回脱敏后的分页会员列表与总数 | `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L52-55` |

### 5.2 副作用汇总

- **redis_read** `Redis(FIELD_OPTION_COUNT)`：当 fillAnswers 为 true 时，读取动态表单字段配置并按 if (e.getCounterEnable() && e.getOption() != null) 条件从 Redis 读取选项计数 Constants.FIELD_OPTION_COUNT + e.getId() + ":" + a.getId()（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L150-151`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`）
- **read_only** `none`：本接口为纯只读查询接口，无数据库写操作（tablesWritten 为空）及外部 Feign 调用（`xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L50-56`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L97-110`）

### 5.3 边界条件与异常分支

- @LoginInfo 上下文登录主体注入缺失 → 抛出 NoAuthorityException，由全局异常处理器 GlobeExceptionHandler 返回 HTTP 200、业务码 426（`xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L53`）
- CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()) 且 FormServiceImpl.searchRecord 中 throwException && formAnswers.isEmpty() → 抛出 cn.hutool.core.exceptions.ValidateException("暂无数据！")（HTTP 200，业务码 447）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2528-2529`）
- memberSearchBo.getHasCert() != null 且 certId == null（未配置默认会员证书模板） → 抛出 cn.hutool.core.exceptions.ValidateException("请先前往证书管理模块设置会员证书模板！")（HTTP 200，业务码 447）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L302-303`）
- buildSearchFilter 预查询判定 filter.empty == true → 短路返回空列表，不查询主表与表单答案，最终返回 list=[]、count=0（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L134-136`）

### 5.4 静态不可判定 / 待核实项

- 源码切片仅保留前 24/53 个核心方法（SLICE_TRUNCATED），MemberSearchServiceImpl#buildSearchFilter（L168-312）、MemberFormServiceImpl#fillMemberListFieldAnswers（L153-233）、MemberCertServiceImpl#getDefaultCert（L267-315）仅给出方法签名与行号范围而未包含方法体源码，MemberUserServiceImpl 相关方法体亦未在切片中展开，内部完整分支条件与字段映射无法逐行核实。
- XhyMemberMapper.xml#L179-244、XhyMemberUserMapper.xml#L363-387 与 XhyFormAnswerMapper.xml#L42-48 含 MyBatis 动态 SQL 标签（choose/when/otherwise/foreach/if/trim），实际执行的筛选与联表语句取决于运行时入参。
- @DesensitizationData 响应脱敏拦截器及 Jackson 脱敏注解的具体脱敏字段规则未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberMapper.getMembersByCondition(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.mem...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L142` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L179-244` |
| `read` (SELECT) | `xhy_tag` | 无条件 | `tagMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L67` |
| `read` (SELECT) | `xhy_tag_subject` | 无条件 | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L282` |
| `read` (SELECT) | `zp_user_modify_log` | L796 if (!userList.isEmpty()) | `modifyLogMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L812` |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L70` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L398` |
| `read` (SELECT) | `zp_member_industry` | L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds())) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L270` |
| `read` (SELECT) | `xhy_tag_subject` | L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds())) | `subjectMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L308` |
| `read` (SELECT) | `xhy_form_field` | L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_practitioner` | L272 if (memberSearchBo.getPractitionerTypeId() != null) | `practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264` |
| `read` (SELECT) | `xhy_actor_type_ref` | L272 if (memberSearchBo.getPractitionerTypeId() != null) | `practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264` |
| `read` (SELECT) | `xhy_actor_type` | L272 if (memberSearchBo.getPractitionerTypeId() != null) | `practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L79` / XML `xhy-biz/xhy-biz-practitioner/src/main/resources/com/shy/db/dao/XhyPractitionerMapper.xml#L254-264` |
| `read` (SELECT) | `xhy_global_form_config` | L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member_user` | L150 if (fillAnswers) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L150 if (fillAnswers) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_form_field` | L150 if (fillAnswers) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_page` | L2870 if (memberType == null \|\| memberType == 0) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657` |
| `read` (SELECT) | `xhy_form_answer` | L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `zp_cert` | L282 if (defaultPersonalCert != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `xhy_form_field` | L2870 if (memberType == null \|\| memberType == 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L302 if (certId == null) | `new ValidateException("请先前往证书管理模块设置会员证书模板！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2528 if (throwException && formAnswers.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.minaAdmin.controller.MinaUserController#memberList(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/minaAdmin/controller/MinaUserController.java#L50-L56`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#searchMembers(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L514-L517`
- `[L2 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#searchMembers(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L97-L110`
- `[L3 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#getMembersByCondition(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L122-L126`
- `[L3 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#fillMemberTags(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L340-L351`
- `[L3 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#setNoticeTime(java.lang.Integer,java.util.Map,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L795-L803`
- `[L4 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#getMembersByCondition(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L128-L155`
- `[L4 service]` `com.shy.db.service.impl.TagServiceImpl#getTagsByShId(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L63-L68`
- `[L4 service]` `com.shy.db.service.impl.TagServiceImpl#getTagIdsBySubjectIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L273-L284`
- `[L4 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#getModifyUnRead(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L805-L813`（条件：`L796 if (!userList.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#buildSearchFilter(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L168-L312`
- `[L5 service]` `com.shy.db.service.impl.MemberFormServiceImpl#fillMemberListFieldAnswers(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFormServiceImpl.java#L153-L233`（条件：`L150 if (fillAnswers)`）
- `[L6 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L6 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L6 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`
- `[L6 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251`
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getIsCommittee(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-L400`
- `[L6 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getCompanyIdsByIndustryIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L265-L271`（条件：`L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds()))`）
- `[L6 service]` `com.shy.db.service.impl.TagServiceImpl#getSubjectIdsByTagIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309`（条件：`L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds()))`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#searchRecord(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L6 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getApprovedSubjectIds(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L77-L80`（条件：`L272 if (memberSearchBo.getPractitionerTypeId() != null)`）
- `[L6 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getDefaultCert(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L267-L315`（条件：`L299 if (memberSearchBo.getHasCert() != null)`）
