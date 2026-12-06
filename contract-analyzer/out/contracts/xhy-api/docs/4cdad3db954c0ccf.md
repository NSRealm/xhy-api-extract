# `GET /mina/wx/my/phoneListV2` — 通讯录接口 --数据脱敏

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4cdad3db954c0ccf` |
| 声明路径模板 | `/${minaCp.name}/wx/my/phoneListV2` |
| 解析后路径 | `/mina/wx/my/phoneListV2` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMyInfoController#phoneListV2(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L447-L463` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：35） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 104 | `authorization` | `aop.role-limit` | 根据请求参数 wx_user_openid 与 xh_id 识别小程序用户角色等级（含单位员工权限继承），校验其是否具备注解声明的资源与操作权限，不满足则拒绝访问。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `branchId` | `java.lang.Integer` | 否 | `0` |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `sort` | `java.lang.Integer` | 否 | `0` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `username` | `java.lang.String` | 否 | - |  |
| `query` | `jobId` | `java.lang.Integer` | 否 | - |  |
| `query` | `orgId` | `java.lang.Integer` | 否 | - |  |
| `query` | `regionCode` | `java.lang.Integer` | 否 | - |  |
| `query` | `nativeCode` | `java.lang.Integer` | 否 | - |  |
| `query` | `industryTagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `companyRegion` | `java.lang.Integer` | 否 | - |  |
| `query` | `isOffer` | `java.lang.Boolean` | 否 | `false` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
      "additionalProperties": true,
      "x-observedMapKeys": [
        "total",
        "list"
      ]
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：通讯录分页查询接口（GET /mina/wx/my/phoneListV2），经请求签名、@RoleLimit(CALL_BOOK, ACCESS) 权限校验后执行；先预处理姓名、地区码、默认籍贯配置及行业企业过滤条件，再按 !isOffer 分支分别查询正式会员通讯录（含企业、联系人、对外职务名、行业及自定义标签组装）或入会申请通讯录，最终返回 total 与 list 并由 @DesensitizationData 进行响应脱敏，无写库或外部调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（签名校验、参数绑定及 @RoleLimit(resourceType = ResourceEnum.CALL_BOOK, operation = ResourceOperationEnum.ACCESS) 校验通过后执行） | 调用 wxMyInfoService.getPhoneList(...)，并在 StringUtils.isNotBlank(username) 时将 username 拼接为 "%" + username + "%" | WxMyInfoService#getPhoneList | 完成姓名模糊匹配串预处理 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L448-L457`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L186-L188` |
| 2 | 无条件（前置参数处理后执行） | 调用 RegionCache.getDistrictsByCodeLike 分别转换 nativeCode 与 regionCode 为区域前缀模式（code 为 null 或 0 返回 null；整万除 10000 加 %；整百除 100 加 %；否则转字符串）；若 memberRegions != null && memberRegions.isEmpty() 则直接返回空列表 new ArrayList<>(0) | RegionCache#getDistrictsByCodeLike | 得到区域匹配串，或在 memberRegions 为空串时提前终止查询并返回空列表 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L189-L193`, `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142` |
| 3 | 仅在 nativeCode != null && nativeCode == 0 时触发 | 调用 chamberService.getNativeRegionCode(shId) -> chamberConfigService.getPhotoListConfig(shId) -> phoneListConfigMapper.selectByPrimaryKey(shId) 查询 xhy_phone_list_config，根据配置的 nativeCode 与 nativeLevel 计算籍贯前缀（未配置、nativeCode 空白或 nativeLevel 为 null/3 返回 "%%"，否则截取前 2 或 4 位加 "%"） | xhy_phone_list_config, ChamberServiceImpl#getNativeRegionCode | 得到 nativeRegionCode 过滤条件 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L196-L198`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L278-L286`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L126-L129` |
| 4 | 仅在 industryTagId != null 时触发 | 调用 userIndustryService.getCompanyIdsByIndustryId(industryTagId) 执行 memberIndustryMapper.selectByExample(example) 查询 zp_member_industry（industryId 且 deleted=0）获取 companyIds；若 companyIds.isEmpty() 则直接返回空列表 new ArrayList<>(0) | zp_member_industry, UserIndustryServiceImpl#getCompanyIdsByIndustryId | 获取行业关联企业 ID 列表，若为空则提前返回空列表 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L200-L205`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L90-L95` |
| 5 | 仅在 !isOffer 时触发 | 调用 jobService.filterNotDisplayMember(shId, branchId)（内部调用 getJobsWithUsed(shId, branchId, false) 读取 zp_job / xhy_member）筛选 jobName != null 且 !addressBookDisplay 的职务 ID 为 notShownJobIds，并调用 chamberConfigService.getBranchIdNeed2Null(shId, branchId)（当前直接原样返回 branchId） | zp_job, xhy_member, JobServiceImpl#filterNotDisplayMember | 确定通讯录需隐藏的职务 ID 列表与 branchId | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L208-L211`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L831-L838`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L313-L323`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L750-L759` |
| 6 | 仅在 !isOffer 时触发 | 调用 PageHelper.startPage(page, size) 开启分页，并执行 memberService.getPhoneListByOrg -> memberQueryService.getPhoneListByOrg -> memberMapper.getPhoneListByOrg(...) 联合查询 xhy_member、xhy_user、zp_job、zp_organization_job、xhy_company、zp_chamber_branch 获取会员通讯录列表 list | xhy_member, xhy_user, zp_job, zp_organization_job, xhy_company, zp_chamber_branch | 获取分页后的正式会员通讯录列表 list | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L213-L215`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L944-L950`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-L654` |
| 7 | 仅在 !isOffer 时触发（且查库仅在 !memberIds.isEmpty() 时触发） | 调用 setCompanyAndMemberUsers(shId, list)：仅在 !memberIds.isEmpty() 时查询 companyService.getByIds(companyIds)、memberUserService.getByMemberIds(memberIds, 3)（读取 xhy_member_user、xhy_user、xhy_member）及 memberUserService.setContactTagName(shId, userList)（读取 xhy_classification），填充联系人列表、公司 Logo、公司 ID 及（当 e.getMemberType() == 2 时）公司名称 | xhy_company, xhy_member_user, xhy_user, xhy_member, xhy_classification | 补全通讯录条目的企业与联系人信息 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L217`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L128-L147`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1013-L1031`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324` |
| 8 | 仅在 !isOffer 时触发 | 依次执行 jobService.dealExternalJobName(list)（非空时查询 xhy_member 与 zp_job，优先用 externalDisplayName 替换 jobName）、dealJobName(list)（格式化职务名并填充 regionPlace/nativePlace）、dealIndustryTag(shId, list)（非空时查询 xhy_classification 与 zp_member_industry 拼接 industryTag）及 dealCustomMemberTag(shId, list)（查询 xhy_tag_subject 与 xhy_tag） | xhy_member, zp_job, xhy_classification, zp_member_industry, xhy_tag_subject, xhy_tag | 完成职务对外名称、地区名称、行业标签与自定义会员标签的后处理 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L218-L223`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1082-L1111`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L281-L289`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L261-L278`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L232-L259`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L177`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L291`, `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyTagSubjectMapper.xml#L18-L29` |
| 9 | 仅在 !(!isOffer)（即 isOffer 为 true）时触发 | 调用 PageHelper.startPage(page, size) 开启分页，并执行 memberOfferService.getPhoneListByOrg(shId, branchId, username, jobId) -> memberOfferMapper.getPhoneList(...) 联合查询 xhy_member_offer、xhy_user、zp_job、zp_chamber_branch 获取入会申请通讯录列表 | xhy_member_offer, xhy_user, zp_job, zp_chamber_branch | 获取分页后的申请中会员通讯录列表 list | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L224-L227`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L835-L838`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-L204` |
| 10 | 无条件 | 控制器提取 total = (int) PageInfo.of(phoneList).getTotal()，构造包含 total 和 list 的 Map 并通过 ResponseUtil.ok(map) 返回（响应受 @DesensitizationData 注解切面进行数据脱敏） | WxMyInfoController#phoneListV2 | 返回 HTTP 200、业务码 0 且经脱敏处理的 JSON 响应 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L449`, `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L458-L462` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 443（`xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L451`）
- 查询参数类型转换或绑定校验失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 返回 HTTP 200、业务码 445（`xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L451-L455`）
- memberRegions != null && memberRegions.isEmpty() 或 industryTagId != null 且 companyIds.isEmpty() → 提前返回空列表 new ArrayList<>(0)，控制器返回 total=0 且 list 为空的成功响应（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L191-L193`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L200-L204`）

### 5.4 静态不可判定 / 待核实项

- 受 LLM 源码切片截断（保留 24/35 个核心方法）影响，WxMyInfoService#dealCustomMemberTag、JobServiceImpl#getJobsWithUsed（含 staticFacts 中标注 L753 if/else (isOffer) 查询 xhy_member_offer/xhy_member 的逻辑）、MemberQueryServiceImpl#getPhoneListByOrg、CompanyServiceImpl#getByIds、MemberUserServiceImpl#getByMemberIds、MemberUserServiceImpl#setContactTagName、MemberQueryServiceImpl#getByIds、JobServiceImpl#getByIds 的方法体代码未在切片中展开。
- XhyMemberMapper.xml#L570-654、XhyMemberOfferMapper.xml#L162-204、XhyMemberUserMapper.xml#L363-387、XhyTagSubjectMapper.xml#L18-29 中包含 foreach、if 等动态 SQL 标签，具体 SQL 条件与联表细节未在切片中展开。
- @DesensitizationData 脱敏切面针对哪些字段脱敏以及 @RoleLimit、签名校验切面的具体拦截细节未在切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_industry` | L200 if (industryTagId != null) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_member_offer` | L208 else !(!isOffer) | `memberOfferMapper.getPhoneList(shId,branchId,username,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `xhy_user` | L208 else !(!isOffer) | `memberOfferMapper.getPhoneList(shId,branchId,username,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `zp_job` | L208 else !(!isOffer) | `memberOfferMapper.getPhoneList(shId,branchId,username,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `zp_chamber_branch` | L208 else !(!isOffer) | `memberOfferMapper.getPhoneList(shId,branchId,username,jobId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L837` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `xhy_phone_list_config` | L196 if (nativeCode != null && nativeCode == 0) | `phoneListConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L128` |
| `read` (SELECT) | `xhy_member` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `xhy_user` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `zp_job` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `zp_organization_job` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `xhy_company` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `zp_chamber_branch` | L208 if (!isOffer) | `memberMapper.getPhoneListByOrg(shId,branchId,username,jobId,notShownJobIds,orgId,memberRegions,nativeCodes,nativeCode,sort,companyIds,compan...` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L395` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L570-654` |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member_user` | L131 if (!memberIds.isEmpty()) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L131 if (!memberIds.isEmpty()) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `zp_job` | L208 if (!isOffer) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L848` |
| `read` (SELECT) | `zp_member_industry` | L208 if (!isOffer) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L177` |
| `read` (SELECT) | `xhy_tag_subject` | L208 if (!isOffer) | `subjectMapper.getBySubjectIds(shId,subjectIds,subjectType)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L291` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyTagSubjectMapper.xml#L18-29` |
| `read` (SELECT) | `xhy_tag` | L208 if (!isOffer) | `subjectMapper.getBySubjectIds(shId,subjectIds,subjectType)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/TagServiceImpl.java#L291` / XML `xhy-biz/xhy-db-kernel/src/main/resources/com/shy/db/dao/XhyTagSubjectMapper.xml#L18-29` |
| `read` (SELECT) | `xhy_member_offer` | L753 if (isOffer) | `memberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/support/MemberOfferQuerySupport.java#L61` |
| `read` (SELECT) | `xhy_member` | L753 else !(isOffer) | `memberMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L254` |
| `read` (SELECT) | `zp_job` | L208 if (!isOffer) | `jobMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L874` |
| `read` (SELECT) | `xhy_classification` | L131 if (!memberIds.isEmpty()) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L324` |
| `read` (SELECT) | `xhy_classification` | L208 if (!isOffer) | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/35 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxMyInfoController#phoneListV2(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L447-L463`
- `[L1 service]` `com.shy.wx.service.WxMyInfoService#getPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L182-L230`
- `[L2 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`
- `[L2 service]` `com.shy.db.service.impl.ChamberServiceImpl#getNativeRegionCode(int)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L278-L286`（条件：`L196 if (nativeCode != null && nativeCode == 0)`）
- `[L2 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getCompanyIdsByIndustryId(java.lang.Integer)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L90-L95`（条件：`L200 if (industryTagId != null)`）
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#filterNotDisplayMember(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L831-L838`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getBranchIdNeed2Null(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L305-L323`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.db.service.impl.MemberServiceImpl#getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L944-L950`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#setCompanyAndMemberUsers(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L128-L147`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.db.service.impl.JobServiceImpl#dealExternalJobName(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1078-L1111`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#dealJobName(java.util.List)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L281-L289`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#dealIndustryTag(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L261-L278`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.wx.service.WxMyInfoService#dealCustomMemberTag(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L232-L259`（条件：`L208 if (!isOffer)`）
- `[L2 service]` `com.shy.db.service.impl.MemberOfferServiceImpl#getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L835-L838`（条件：`L208 else !(!isOffer)`）
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getPhotoListConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L126-L129`（条件：`L196 if (nativeCode != null && nativeCode == 0)`）
- `[L3 service]` `com.shy.db.service.impl.JobServiceImpl#getJobsWithUsed(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L750-L759`（条件：`L208 if (!isOffer)`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getPhoneListByOrg(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer,java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L390-L397`（条件：`L208 if (!isOffer)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L98-L101`（条件：`L131 if (!memberIds.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879`（条件：`L131 if (!memberIds.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#setContactTagName(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L1013-L1031`（条件：`L131 if (!memberIds.isEmpty())`）
- `[L3 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`（条件：`L208 if (!isOffer)`）
- `[L3 service]` `com.shy.db.service.impl.JobServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L840-L849`（条件：`L208 if (!isOffer)`）
- `[L3 other]` `com.shy.common.itfc.JobNameExternalDisplay#getMemberId()` → `xhy-common/src/main/java/com/shy/common/itfc/JobNameExternalDisplay.java#L12-L16`（条件：`L208 if (!isOffer)`）
- `[L3 other]` `com.shy.common.itfc.JobNameExternalDisplay#setJobName(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/JobNameExternalDisplay.java#L18-L22`（条件：`L208 if (!isOffer)`）
