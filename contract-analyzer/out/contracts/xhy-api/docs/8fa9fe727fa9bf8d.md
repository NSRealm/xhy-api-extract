# `GET /mina/wx/cert/searchCert` — 根据证书编号或者身份证号码获取搜索证书

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `8fa9fe727fa9bf8d` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/searchCert` |
| 解析后路径 | `/mina/wx/cert/searchCert` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#searchCert(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L161-L172` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：16） |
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
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `query` | `certNo` | `java.lang.String` | 否 | - |  |
| `query` | `idCard` | `java.lang.String` | 否 | - |  |
| `query` | `username` | `java.lang.String` | 否 | - |  |
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `searchType` | `java.lang.Integer` | 否 | `2` |  |
| `query` | `companyName` | `java.lang.String` | 否 | - |  |
| `query` | `certId` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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
          "uploadUser": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "certId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "multPageIds": {
            "type": [
              "integer",
              "null"
            ]
          },
          "auditStatus": {
            "type": [
              "integer",
              "null"
            ],
            "description": "变更审核状态 -3新增待审核 -2删除待审核 -1拒绝 0变更待审核 1审核通过"
          },
          "awardStatus": {
            "type": [
              "integer",
              "null"
            ],
            "description": "证书颁发状态  0待颁发 1已颁发 已颁发证书无法编辑"
          },
          "certLevel": {
            "type": [
              "integer",
              "null"
            ],
            "description": "证书等级，为大于0的正数，数值越小等级越高"
          },
          "certNo": {
            "type": [
              "string",
              "null"
            ],
            "description": "证书编号"
          },
          "idCard": {
            "type": [
              "string",
              "null"
            ],
            "description": "身份证号"
          },
          "companyName": {
            "type": [
              "string",
              "null"
            ],
            "description": "公司名称"
          },
          "workPlace": {
            "type": [
              "string",
              "null"
            ],
            "description": "单位地址"
          },
          "username": {
            "type": [
              "string",
              "null"
            ]
          },
          "proceed": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "online": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "invalid": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "是否无效证书，作废后为1"
          },
          "awardTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "颁发时间"
          },
          "awardSource": {
            "type": [
              "string",
              "null"
            ],
            "description": "颁发部门"
          },
          "certImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "证书图片"
          },
          "certPdf": {
            "type": [
              "string",
              "null"
            ],
            "description": "证书图片pdf版"
          },
          "qrCode": {
            "type": [
              "string",
              "null"
            ],
            "description": "颁发部门"
          },
          "expireTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "过期时间"
          },
          "renewTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss",
            "description": "续费时间"
          },
          "createTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "updateTime": {
            "type": [
              "string",
              "null"
            ],
            "format": "date-time",
            "x-pattern": "yyyy-MM-dd HH:mm:ss"
          },
          "deleted": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "fieldAnswers": {
            "type": "object",
            "additionalProperties": true
          },
          "certName": {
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
          "address": {
            "type": [
              "string",
              "null"
            ]
          },
          "certType": {
            "type": [
              "integer",
              "null"
            ]
          },
          "certIds": {
            "type": [
              "string",
              "null"
            ]
          },
          "multiPageName": {
            "type": [
              "string",
              "null"
            ]
          },
          "certNames": {
            "type": "array",
            "items": {
              "type": [
                "string",
                "null"
              ]
            }
          },
          "certOwn": {
     
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序端证书搜索接口，按证书编号、身份证号、姓名、单位名称或指定证书模板查询对外可查的会员证书记录。请求经 /mina/** 匿名准入、Bearer 令牌/开发内网免登鉴权与请求签名校验，@DesensitizationData 对响应脱敏；核心为读取 zp_cert 可查询模板与 zp_member_cert 证书记录、回填证书名称，再按 xhy_global_config 的欠费展示开关结合 xhy_member 欠费数据剔除欠费会员。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 经 /mina/** 匿名准入、Bearer 令牌与开发内网免登鉴权、请求签名拦截及 @DesensitizationData 脱敏后进入控制器；按 searchType 做入参前置校验，条件不满足直接返回 null | WxCertController#searchCert, searchCert 入参前置校验 | 不满足查询条件时 HTTP 200、业务码 0，data 为 null 且不查库 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L161-L171`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L653-L658`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L95` |
| 2 | 仅在 L660 if (certId == null) 成立时触发 | certTemplateService.getQueryableCertByShId(shId,searchType,null) 以 shId、deleted=false、searchShow=true 构造 example，调用 certMapper.selectByExample(example) 查询 zp_cert 可查询模板并取 id 集合 | zp_cert, certMapper.selectByExample(example) | 可查询模板为空时 HTTP 200、业务码 0 返回 null；否则得到 certIds | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L785`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L662-L666` |
| 3 | 仅在 L660 else !(certId == null) 成立时触发 | certMapper.selectByPrimaryKey(certId) 读取指定 zp_cert；证书为空、不属于当前 shId 或未开启查询时抛 ValidateException，否则 certIds 取该证书 id | zp_cert, certMapper.selectByPrimaryKey(certId) | 校验失败返回 HTTP 200、业务码 447 与文案“该证书暂不支持查询”；通过则继续 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L670-L674` |
| 4 | 无条件（前置校验通过后执行） | 以 deleted=0、shId、certId in certIds、online=1、invalid=0、awardStatus=1、auditStatus=1 及可选 idCard/username/certNo/companyName 构造 example，memberCertMapper.selectByExample(example) 查询 zp_member_cert | zp_member_cert, memberCertMapper.selectByExample(example) | 得到符合条件的会员证书记录列表（可能为空） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L676-L695` |
| 5 | 无条件（前置校验通过后执行） | setCertName 对结果 certId 去重后调用 certTemplateService.getCertByIds，其内部 certMapper.selectByExample(example) 查询 zp_cert 并回填证书名称 | zp_cert, certTemplateService.getCertByIds | 证书记录补全 certName 字段 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1061-L1073` |
| 6 | 仅在 L583 if (memberCertList != null && !memberCertList.isEmpty()) 成立时触发 | dealOweFeeUser 调用 chamberConfigReadSpi.getGlobalConfig(shId)，即 xhyGlobalConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_config 的 certConfig.oweFeeDisplay 欠费展示开关 | xhy_global_config, chamberConfigReadSpi.getGlobalConfig | 欠费展示开启时保留全部记录并直接返回结果列表 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L582-L584` |
| 7 | 仅在 L598 if (!companyMap.isEmpty()) 成立时触发 | 按 companyId 分组后调用 memberFeeReadSpi.getOweFeeCompanyIds，最终执行 memberMapper.getOweFeeMembersByCompanyIds(shId,companyIds) 查询 xhy_member 中欠费单位并移除其证书 | xhy_member, memberMapper.getOweFeeMembersByCompanyIds | 欠费单位对应的证书从结果列表剔除 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L765`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1110-L1127` |
| 8 | 仅在 L604 if (!userMap.isEmpty()) 成立时触发 | 按 userId 分组后调用 memberFeeReadSpi.getOweFeeUserIds，最终执行 memberMapper.getOweFeeMembersByUserIds(shId,userIds) 查询 xhy_member 中欠费个人会员并移除其证书 | xhy_member, memberMapper.getOweFeeMembersByUserIds | 欠费个人会员证书被剔除，返回过滤后的列表 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L770`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1129-L1146` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId → HTTP 200、业务码 443，缺少必填请求参数（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId/searchType/certId 等非字符串参数无法转换为目标类型 → HTTP 200、业务码 445，参数类型转换失败（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- certId 非空但证书不存在、不属于当前 shId 或 searchShow 未开启 → HTTP 200、业务码 447，文案“该证书暂不支持查询”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L670-L672`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- searchType=2 且 certNo、idCard、username 均为空 → HTTP 200、业务码 0，data 返回 null，不执行数据库查询（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L653-L655`）
- searchType=1 且 certNo 或 companyName 为空 → HTTP 200、业务码 0，data 返回 null，不执行数据库查询（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L656-L658`）
- certId 为空且该协会没有已开启查询的证书模板 → HTTP 200、业务码 0，data 返回 null（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L662-L665`）
- 欠费展示开关关闭且结果命中欠费单位或欠费个人会员 → HTTP 200、业务码 0，命中记录从结果列表中剔除后返回（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L598-L608`）

### 5.4 静态不可判定 / 待核实项

- ZPExample 实际生成的 SQL、排序方式与慢 SQL（>1000ms）监控细节未在闭包中展开，无法确认数据库层执行计划。
- certConfig.oweFeeDisplay 与 GlobalConfigBo 的映射关系仅由方法名与字段名推断，实体定义未展示。
- 请求签名校验（SignValidInterceptor）的具体校验项与失败返回码未在响应对照表中列出。
- @DesensitizationData 脱敏作用于哪些返回字段未展开，无法逐字段说明脱敏结果。
- getOweFeeMembersByCompanyIds/UserIds 的 XML 含 foreach 动态条件，实际 SQL 形态未完整展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_cert` | L660 else !(certId == null) | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L670` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L695` |
| `read` (SELECT) | `zp_cert` | L660 if (certId == null) | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L785` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597` |
| `read` (SELECT) | `xhy_global_config` | L583 if (memberCertList != null && !memberCertList.isEmpty()) | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_member` | L598 if (!companyMap.isEmpty()) | `memberMapper.getOweFeeMembersByCompanyIds(shId,companyIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L765` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1110-1127` |
| `read` (SELECT) | `xhy_member` | L604 if (!userMap.isEmpty()) | `memberMapper.getOweFeeMembersByUserIds(shId,userIds)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L770` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberMapper.xml#L1129-1146` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L671 if (target == null \|\| !shId.equals(target.getShId()) \|\| !Boolean.TRUE.equals(target.getSearchShow())) | `new ValidateException("该证书暂不支持查询")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L672` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#searchCert(java.lang.String,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L161-L172`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L382-L395`
- `[L2 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L374-L379`
- `[L3 service]` `com.shy.db.service.impl.MemberCertServiceImpl#searchCert(java.lang.String,java.lang.String,java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L650-L698`
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#dealOweFeeUser(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L582-L612`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getQueryableCertByShId(java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L772-L786`（条件：`L660 if (certId == null)`）
- `[L4 service]` `com.shy.db.service.impl.MemberCertServiceImpl#setCertName(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1061-L1073`
- `[L4 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#oweFeeDisplay(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617`（条件：`L583 if (memberCertList != null && !memberCertList.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.spi.MemberFeeReadSpiImpl#getOweFeeCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L31-L34`（条件：`L598 if (!companyMap.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.spi.MemberFeeReadSpiImpl#getOweFeeUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/spi/MemberFeeReadSpiImpl.java#L36-L39`（条件：`L604 if (!userMap.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertByIds(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599`
- `[L5 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`（条件：`L583 if (memberCertList != null && !memberCertList.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberServiceImpl#getOweFeeMembersByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L424-L432`（条件：`L598 if (!companyMap.isEmpty())`）
- `[L5 service]` `com.shy.db.service.impl.MemberServiceImpl#getOweFeeMembersByUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberServiceImpl.java#L434-L437`（条件：`L604 if (!userMap.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getOweFeeMembersByCompanyIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L763-L766`（条件：`L598 if (!companyMap.isEmpty())`）
- `[L6 service]` `com.shy.db.service.impl.MemberFeeServiceImpl#getOweFeeMembersByUserIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFeeServiceImpl.java#L768-L771`（条件：`L604 if (!userMap.isEmpty())`）
