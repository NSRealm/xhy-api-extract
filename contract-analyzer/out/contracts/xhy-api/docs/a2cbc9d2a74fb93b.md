# `GET /mina/wx/my/coverPhoneList` — 通讯录接口 --数据脱敏

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `a2cbc9d2a74fb93b` |
| 声明路径模板 | `/${minaCp.name}/wx/my/coverPhoneList` |
| 解析后路径 | `/mina/wx/my/coverPhoneList` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxMyInfoController#coverPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L429-L445` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：35） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 通讯录接口---数据加密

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
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "userId"
          },
          "memberId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "offerId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "userId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "username": {
            "type": [
              "string",
              "null"
            ]
          },
          "companyId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "wxAvatar": {
            "type": [
              "string",
              "null"
            ]
          },
          "ownAvatar": {
            "type": [
              "string",
              "null"
            ]
          },
          "mobile": {
            "type": [
              "string",
              "null"
            ]
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ]
          },
          "companyJob": {
            "type": [
              "string",
              "null"
            ]
          },
          "idPhoto": {
            "type": [
              "string",
              "null"
            ]
          },
          "jobName": {
            "type": [
              "string",
              "null"
            ]
          },
          "branchId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "branchName": {
            "type": [
              "string",
              "null"
            ]
          },
          "joinTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "industryId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "mobilePrivate": {
            "type": [
              "integer",
              "null"
            ]
          },
          "roleCode": {
            "type": [
              "string",
              "null"
            ]
          },
          "socialDuty": {
            "type": [
              "string",
              "null"
            ]
          },
          "nativeCode": {
            "type": [
              "string",
              "null"
            ]
          },
          "nativePlace": {
            "type": [
              "string",
              "null"
            ]
          },
          "regionCode": {
            "type": [
              "string",
              "null"
            ]
          },
          "regionPlace": {
            "type": [
              "string",
              "null"
            ]
          },
          "gender": {
            "type": [
              "string",
              "null"
            ]
          },
          "industryTag": {
            "type": [
              "string",
              "null"
            ]
          },
          "memberType": {
            "type": [
              "integer",
              "null"
            ]
          },
          "showType": {
            "type": [
              "integer",
              "null"
            ]
          },
          "companyLogo": {
            "type": [
              "string",
              "null"
            ]
          },
          "memberUsers": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "id": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "shId": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "companyId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer",
                  "description": "单位id"
                },
                "username": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "用户姓名"
                },
                "nickname": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "用户昵称"
                },
                "birthday": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "format": "date",
                  "x-pattern": "yyyy-MM-dd",
                  "description": "生日"
                },
                "isLunarCalendar": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "1-为阴历生日，0-阳历生日，默认是阳历"
   
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序会员端通讯录查询接口（GET /mina/wx/my/coverPhoneList），shId 必填，branchId/page/size/username/jobId/regionCode/nativeCode/industryTagId/isOffer 等可选，受 @RoleLimit(CALL_BOOK, ACCESS) 角色授权、@DesensitizationData 响应脱敏以及 /mina/** 准入与请求签名校验约束。按 isOffer 分支分别走 memberMapper.getPhoneListByOrg 或 memberOfferMapper.getPhoneList 分页查询，再补充公司/联系人、职务对外名与行业/自定义标签后返回，全部为读操作不写库。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | WxMyInfoController.coverPhoneList 接收 shId（必填）及 12 个可选参数，默认 branchId=0、page=1、sort=0、size=10、isOffer=false；方法标注 @RoleLimit(CALL_BOOK, ACCESS) 与 @DesensitizationData。 | WxMyInfoController#coverPhoneList | 参数绑定完成后调用 wxMyInfoService.getPhoneList | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L432-L440` |
| 2 | 无条件（前置校验通过后执行） | username 非空时前后拼 %；RegionCache.getDistrictsByCodeLike 将 nativeCode/regionCode 转为区县 code 前缀；memberRegions 为空串时直接返回空列表。 | ZpPhoneList 查询参数, RegionCache#getDistrictsByCodeLike | 得到模糊匹配串、userNatives 与 memberRegions；region 无匹配时提前返回 [] | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L186-L193`, `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142` |
| 3 | 仅在 L196 if (nativeCode != null && nativeCode == 0) 成立时触发 | chamberService.getNativeRegionCode(shId) 经 chamberConfigService.getPhotoListConfig(shId) → phoneListConfigMapper.selectByPrimaryKey(shId) 读取 xhy_phone_list_config 生成 nativeRegionCode（无配置或 nativeLevel=3 时返回 "%%"）。 | xhy_phone_list_config, nativeRegionCode | 得到籍贯区域 code 前缀，供后续会员查询过滤 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L278-L286`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L126-L129` |
| 4 | 仅在 L200 if (industryTagId != null) 成立时触发 | userIndustryService.getCompanyIdsByIndustryId(industryTagId) 执行 memberIndustryMapper.selectByExample(example) 按 industryId、deleted=0 查询 zp_member_industry 得到 companyIds；为空则直接返回空列表。 | zp_member_industry, companyIds | 得到公司 ID 过滤集合；无匹配公司时提前返回 [] | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L90-L95`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L200-L205` |
| 5 | 仅在 L208 if (!isOffer) 成立时触发 | jobService.filterNotDisplayMember(shId, branchId) 读取职务并过滤出不展示职务的 jobId 集合；chamberConfigService.getBranchIdNeed2Null(shId, branchId) 处理 branchId（当前实现原样返回）。 | notShownJobIds, branchId | 得到需排除的职务 ID 列表与最终 branchId | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L831-L838`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L305-L323` |
| 6 | 仅在 L208 if (!isOffer) 成立时触发 | PageHelper.startPage(page, size) 后调用 memberService.getPhoneListByOrg(...)，底层 memberMapper.getPhoneListByOrg 以 <if>/<foreach> 动态 SQL 查询会员通讯录。 | xhy_member, xhy_user, zp_job | 返回当前页 List<ZpPhoneList> 会员通讯录 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L213-L215`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L390-L397` |
| 7 | 仅在 L208 if (!isOffer) 成立时触发 | setCompanyAndMemberUsers(shId, list) 补充公司 logo/名称与联系人：companyService.getByIds、memberUserService.getByMemberIds(memberIds, 3)、setContactTagName，读取 xhy_company、xhy_member_user、xhy_user、xhy_classification。 | xhy_company, xhy_member_user, xhy_user | 每条记录填充 companyLogo/companyName、memberUsers 联系人及联系标签 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L128-L147`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879` |
| 8 | 仅在 L208 if (!isOffer) 成立时触发 | jobService.dealExternalJobName(list) 读会员与职务信息、以对外展示名替换 jobName；dealJobName(list) 用 JobNameFormatUtil 修正职务名并补 regionPlace/nativePlace。 | xhy_member, zp_job, jobName | jobName 被替换为对外展示名并完成格式修正与区域名补全 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/JobServiceImpl.java#L1078-L1111`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L281-L289` |
| 9 | 仅在 L208 if (!isOffer) 成立时触发 | dealIndustryTag(shId, list) 读取 xhy_classification 与 zp_member_industry 拼接行业标签；dealCustomMemberTag(shId, list) 处理自定义会员标签（下层切片被截断）。 | xhy_classification, zp_member_industry, industryTag | industryTag 与自定义会员标签写入返回对象 | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L261-L278`, `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L219-L223` |
| 10 | 仅在 L208 else !(!isOffer) 成立时触发 | isOffer 为 true 时 PageHelper.startPage(page, size) 后调用 memberOfferService.getPhoneListByOrg(shId, branchId, username, jobId)，底层 memberOfferMapper.getPhoneList 动态 SQL 查询。 | xhy_member_offer, xhy_user, zp_job | 返回报价会员分页列表 List<ZpPhoneList> | `xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L224-L227`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L835-L838` |
| 11 | 无条件（前置校验通过后执行） | ResponseUtil.ok(phoneList) 返回统一响应体，响应经 @DesensitizationData 脱敏拦截器处理。 | HTTP 响应体 | HTTP 200、业务码 0，data 为脱敏后的通讯录分页列表 | `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L441-L444`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填参数 shId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- branchId/page/size/isOffer 等参数类型转换失败 → 返回 HTTP 200、业务码 445（参数类型转换失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- regionCode 经 getDistrictsByCodeLike 得到的 memberRegions 为空字符串 → HTTP 200、业务码 0，直接返回空列表 []，不执行后续分页查询（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L191-L193`）
- industryTagId 对应的公司集合为空 → HTTP 200、业务码 0，直接返回空列表 []，不执行后续分页查询（`xhy-api/src/main/java/com/shy/wx/service/WxMyInfoService.java#L200-L205`）
- nativeCode=0 但商会未配置通讯录籍贯信息（config 为空或 nativeLevel=3） → getNativeRegionCode 返回 "%%"，接口不报错，按全部籍贯范围查询（`xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberServiceImpl.java#L281-L285`）
- @RoleLimit(resourceType=CALL_BOOK, operation=ACCESS) 权限校验不通过 → 被 AuthorityInterceptor 拦截，不下发通讯录数据（具体响应码 digest 未给出）（`xhy-api/src/main/java/com/shy/wx/aop/AuthorityInterceptor.java#L31-L59`）

### 5.4 静态不可判定 / 待核实项

- dealCustomMemberTag 及若干下层方法源码切片被预算截断，其内部数据来源与处理细节无法静态确认。
- isOffer=true 路径与 MemberOfferQuerySupport/MemberQueryServiceImpl 中 L753 if (isOffer) 分支的对应关系未在 digest 中明示。
- 返回对象 ZpPhoneList 的字段结构与脱敏规则（哪些字段被掩码）未在 digest 中展开。
- 动态 SQL 的 <if>/<foreach> 组合条件较多，分页总数与过滤结果需按 XhyMemberMapper.xml 运行时判定。
- roleLimit 校验失败时的具体错误码与响应结构未在 digest 中给出。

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

- `[L0 controller]` `com.shy.wx.controller.WxMyInfoController#coverPhoneList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/wx/controller/WxMyInfoController.java#L429-L445`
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
