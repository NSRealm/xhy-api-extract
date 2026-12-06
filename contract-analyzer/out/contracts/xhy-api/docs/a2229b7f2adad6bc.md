# `POST /admin/user/memberJobCount` — 会员等级人数统计

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a2229b7f2adad6bc` |
| 声明路径模板 | `/admin/user/memberJobCount` |
| 解析后路径 | `/admin/user/memberJobCount` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberController#memberJobCount(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L115-L127` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：30） |

> Javadoc: 会员列表左侧等级栏的数据：各等级人数。<p>入参与列表一致，但忽略 {@code jobId}（保证切换等级时各等级人数不跳变）与分页参数；只返回有会员的等级，0 人等级由前端补 0。</p>

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "jobId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "会员等级 id（xhy_member.job_id）"
          },
          "memberCount": {
            "type": [
              "integer",
              "null"
            ],
            "description": "该等级在当前筛选条件下的会员数"
          }
        },
        "x-javaType": "com.shy.db.vo.MemberJobCountVo"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端会员等级人数统计：POST /admin/user/memberJobCount 接收 @Validated MemberSearchBo 与 @LoginInfo XhyPrincipal，经管理端令牌与主体校验后调用 memberService.countMembersByJob。服务层先 buildSearchFilter 做管理范围、行业/标签/表单条件/从业类型/证书预查询（任一预查询无命中即返回空列表），再按等级统计 xhy_member/zp_job 人数；统计忽略 jobId 与分页参数，只读无副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 接收 POST /admin/user/memberJobCount，@Validated MemberSearchBo 请求体、@LoginInfo 注入 XhyPrincipal，调用 memberService.countMembersByJob(bo, userId, adminBranch, adminLevel)。 | /admin/user/memberJobCount, memberService.countMembersByJob | 进入等级人数统计流程。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L115-L127` |
| 2 | 无条件（进入服务层后执行） | buildSearchFilter 经 adminMapper.selectByExampleLimitOne(example) 读 xhy_admin 取管理员分会/级别、globalConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_config，按分会与区域修正 branchId、currentAdmin。 | xhy_admin, xhy_global_config | 得到管理员可见范围等公共查询条件。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L168-L312` |
| 3 | 仅在 L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds())) 成立时触发 | memberIndustryMapper.selectByExample(example) 读 zp_member_industry 取 companyIds；结果为空则置 filter.empty=true，接口返回空列表。 | zp_member_industry, filter.companyIds | 行业条件无命中时提前终止统计。 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L265-L271` |
| 4 | 仅在 L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds())) 成立时触发 | subjectMapper.selectByExample(example) 读 xhy_tag_subject 取 memberIds；结果为空则置 filter.empty=true 并返回空列表。 | xhy_tag_subject, filter.memberIds | 标签条件无命中时提前终止统计。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309` |
| 5 | 仅在 L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) 成立时触发 | formConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_form_config、fieldMapper.selectByExample 读 xhy_form_field 映射 formId，按表单分组 searchRecord→answerMapper.getByConditions 读 xhy_form_answer 求记录 id。 | xhy_global_form_config, xhy_form_field, xhy_form_answer | 按会员池/单位池/用户池归集 memberIds、companyIds、userIds。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532` |
| 6 | 仅在 L272 if (memberSearchBo.getPractitionerTypeId() != null) 成立时触发 | practitionerMapper.getApprovedSubjectIds(shId,typeId,subjectType) 读 xhy_practitioner、xhy_actor_type_ref、xhy_actor_type 取已审核主体 id 并求交集；为空则置 filter.empty=true。 | xhy_practitioner, xhy_actor_type_ref, xhy_actor_type | 得到从业类型过滤后的主体范围。 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L77-L80` |
| 7 | 仅在 L299 if (memberSearchBo.getHasCert() != null) 成立时触发 | getDefaultCert 经 certMapper.selectByPrimaryKey、certPageMapper/certPageContentMapper.selectByExample 读 zp_cert、zp_cert_page、zp_cert_page_content 得到 certId。 | zp_cert, zp_cert_page, zp_cert_page_content | 得到证书过滤用 certId。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L267-L315` |
| 8 | 仅在 L302 if (certId == null) 成立时触发 | 抛出 ValidateException「请先前往证书管理模块设置会员证书模板！」，不执行后续统计。 | certId, ValidateException | 返回 HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303` |
| 9 | 无条件（filter 组装完成后执行） | 若 filter.empty 为 true，直接返回 new ArrayList<>(0)，不再查询会员大表。 | MemberSearchFilter.empty | 返回 HTTP 200、业务码 0，data 为空数组。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L157-L166` |
| 10 | 无条件（filter 非空时执行） | memberMapper.countMembersByJob(memberSearchBo, companyIds, memberRegions, currentAdmin, nativeRegions, memberIds, userIds, certId) 按等级统计 xhy_member、zp_job 等表人数，ResponseUtil.ok 返回 List<MemberJobCountVo>。 | xhy_member, zp_job, MemberJobCountVo | 返回各等级人数（只含有会员的等级），HTTP 200、业务码 0。 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` |

### 5.3 边界条件与异常分支

- hasCert 条件命中但未配置会员证书模板（certId 为 null） → 返回 HTTP 200、业务码 447，消息「请先前往证书管理模块设置会员证书模板！」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303`）
- 表单搜索条件无命中（getByConditions 返回空且 throwException=true） → 抛出 ValidateException「暂无数据！」，被 buildSearchFilter 捕获并置 filter.empty，最终返回 HTTP 200、业务码 0 的空数组（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529`）
- 行业/标签/从业类型等预查询无命中 → filter.empty=true，接口直接返回 HTTP 200、业务码 0 的空数组，不查询会员大表（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L157-L166`）
- 无法解析 @LoginInfo 登录主体（未登录或免登上下文缺失） → 返回 HTTP 200、业务码 426（NoAuthorityException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- buildSearchFilter 源码切片在 L267 后被截断，证书、区域等剩余条件细节依静态事实推断。
- countMembersByJob 动态 SQL（XhyMemberMapper.xml#L297-308）分组表达式未完全展开，等级口径以 XML 为准。
- 若 xhy_admin 记录缺失且 principal 未提供 adminBranch，L180-L181 可能空指针，实际映射未静态确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308` |
| `read` (SELECT) | `xhy_company` | 无条件 | `memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberMapper.countMembersByJob(memberSearchBo,filter.companyIds,filter.memberRegions,filter.currentAdmin,filter.nativeRegions,filter.memberI...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L164` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L297-308` |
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
| `read` (SELECT) | `xhy_user` | 无条件 | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(branchId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L657` |
| `read` (SELECT) | `xhy_form_answer` | L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `zp_cert` | L282 if (defaultPersonalCert != null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L249` |
| `read` (SELECT) | `zp_cert_page` | L259 if (cert != null && Boolean.TRUE.equals(needContent)) | `certPageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L335` |
| `read` (SELECT) | `zp_cert_page_content` | L336 if (withContent && pages != null && !pages.isEmpty()) | `certPageContentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L354` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L302 if (certId == null) | `new ValidateException("请先前往证书管理模块设置会员证书模板！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L303` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2528 if (throwException && formAnswers.isEmpty()) | `new ValidateException("暂无数据！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2529` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/30 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberController#memberJobCount(com.shy.db.bo.MemberSearchBo,com.shy.common.auth.entity.XhyPrincipal)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberController.java#L115-L127`
- `[L1 service]` `com.shy.db.service.impl.MemberServiceImpl#countMembersByJob(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L519-L522`
- `[L2 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#countMembersByJob(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L157-L166`
- `[L3 service]` `com.shy.db.service.impl.MemberSearchServiceImpl#buildSearchFilter(com.shy.db.bo.MemberSearchBo,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberSearchServiceImpl.java#L168-L312`
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#getByUserId(java.lang.Long)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L64-L76`
- `[L4 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L56-L59`
- `[L4 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`
- `[L4 service]` `com.shy.db.service.impl.AdminServiceImpl#getAdminRegion(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L242-L251`
- `[L4 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getIsCommittee(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L393-L400`
- `[L4 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getCompanyIdsByIndustryIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L265-L271`（条件：`L212 if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds()))`）
- `[L4 service]` `com.shy.db.service.impl.TagServiceImpl#getSubjectIdsByTagIds(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L302-L309`（条件：`L220 if (CollUtil.isNotEmpty(memberSearchBo.getTagIds()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#searchRecord(java.lang.Integer,java.lang.Long,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2525-L2532`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L4 service]` `com.shy.db.service.impl.PractitionerQueryServiceImpl#getApprovedSubjectIds(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerQueryServiceImpl.java#L77-L80`（条件：`L272 if (memberSearchBo.getPractitionerTypeId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getDefaultCert(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L267-L315`（条件：`L299 if (memberSearchBo.getHasCert() != null)`）
- `[L5 service]` `com.shy.db.service.impl.AdminServiceImpl#applyUserInfo(com.shy.db.entity.XhyAdmin,com.shy.db.entity.XhyUser)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L110-L118`
- `[L5 service]` `com.shy.db.service.impl.UserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L113-L116`
- `[L5 service]` `com.shy.db.member.spi.ChamberBranchReadSpiImpl#getServiceRegionCodeIfServiceCentre(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/ChamberBranchReadSpiImpl.java#L33-L36`
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4339-L4342`（条件：`L228 if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition()))`）
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertById(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L242-L245`（条件：`L282 if (defaultPersonalCert != null)`）
- `[L6 service]` `com.shy.db.service.impl.UserQueryServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L41-L47`
- `[L6 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getServiceRegionCodeIfServiceCentre(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L647-L662`
