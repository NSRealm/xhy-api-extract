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
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |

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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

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
