# `GET /mina/wx/cert/memberCertList` — 查询所有证书

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `82bdedaee55c6b5a` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/memberCertList` |
| 解析后路径 | `/mina/wx/cert/memberCertList` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#memberCertsForCertCenter(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L68-L88` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：10） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 证书中心改版新接口，查询所有证书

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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `keyword` | `java.lang.String` | 否 | - |  |
| `query` | `classificationId` | `java.lang.Integer` | 否 | - |  |
| `query` | `certId` | `java.lang.Integer` | 否 | - |  |
| `query` | `version` | `java.lang.Integer` | 否 | `1` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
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
      "type": "integer"
    },
    "errmsg": {
      "type": "string"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：证书中心改版“查询所有证书”接口（GET /mina/wx/cert/memberCertList），WxCertController 暴露，经 /mina/** 匿名准入、Bearer/内网免登与请求签名拦截，响应加 @DesensitizationData 脱敏。version=1 时直接返回 ResponseUtil.levelUp() 升级提示；否则先读 xhy_global_config 判欠费展示与过期证书隐藏，再按分类读 zp_cert 模板、分页查 zp_member_cert 并回填证书名，返回 list 与总数。纯读接口，无写库与 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 仅在 L80 if (version == 1) 成立时触发 | 直接 return ResponseUtil.levelUp()，返回版本升级提示，不再查询任何数据 | HTTP 响应 data | HTTP 200，data 为升级提示结构，不是证书列表 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L80-L82` |
| 2 | 无条件（version != 1 时执行） | chamberConfigReadSpi.getGlobalConfig 经 xhyGlobalConfigMapper.selectByPrimaryKey(shId) 读 xhy_global_config；为空抛 ValidateException(“未找到配置信息！”) | xhy_global_config | 得到 GlobalConfigBo；配置缺失时 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L621-L623` |
| 3 | 仅在 oweFeeDisplay(shId) 为 false 时触发 | 调用 memberCertMapper.getExpiredMemberCert(shId) 经 XML 查询过期会员证书 id 列表作为隐藏集合 | xhy_member | 得到需隐藏的成员证书 id 集合；欠费展示开启时返回 null，不做隐藏过滤 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L625-L632`, `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L254-266` |
| 4 | 无条件（前置校验通过后执行） | certTemplateService.certList 按 shId+deleted=0 及 classificationId 调用 certMapper.selectByExample(example) 读 zp_cert 模板，为空即返回空列表 | zp_cert | 得到模板 id 列表；无模板时 data.list=[]、size=0 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L475-L478` |
| 5 | 无条件（前置校验通过后执行） | PageHelper 分页后调用 memberCertMapper.selectByExample(example) 读 zp_member_cert：审核/颁发/有效/上线/未删除且 certImg 非空，keyword 模糊 username 或 companyName，排除隐藏集合并按 certId 过滤 | zp_member_cert | 得到按 award_time desc,id desc 排序的成员证书分页数据 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L480-L502`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L503` |
| 6 | 无条件（前置校验通过后执行） | setCertName 经 certTemplateService.getCertByIds 调用 certMapper.selectByExample(example) 批量读 zp_cert，回填 certName | zp_cert, zp_member_cert | 每条成员证书补全模板名称 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1066`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597` |
| 7 | 无条件（前置校验通过后执行） | 控制器组装 map：list=成员证书、size=PageInfo 分页总数，调用 ResponseUtil.ok(map) 返回 | HTTP 响应 data | HTTP 200、业务码 0，data 含 list 与 size，响应经 @DesensitizationData 脱敏 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L83-L87` |

### 5.3 边界条件与异常分支

- version 参数为 1（旧版客户端） → HTTP 200，返回 ResponseUtil.levelUp() 升级提示结构，而非证书列表（`xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L80-L82`）
- shId 无对应 xhy_global_config 全局配置 → 返回 HTTP 200、业务码 447，message 为“未找到配置信息！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L622-L623`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）
- 租户按分类查不到任何 zp_cert 模板 → HTTP 200、业务码 0，data.list=[]、data.size=0（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L475-L478`）
- 缺少必填查询参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- page/size/classificationId 等参数类型无法转换 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 无满足过滤条件的成员证书 → HTTP 200、业务码 0，data.list=[]、data.size=0（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L503-L505`, `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L84-L87`）

### 5.4 静态不可判定 / 待核实项

- getExpiredMemberCert 的 XML 标注表为 xhy_member，实际查询表以 ZpMemberCertMapper.xml 为准。
- oweFeeDisplay 内部再次读取 xhy_global_config，与 getGlobalConfig 重复查询，缓存一致性未体现。
- ResponseUtil.levelUp() 的具体返回字段与业务码未在 digest 中给出。
- hiddenMemberCert 为 null 时（欠费展示开启）不做隐藏过滤，业务意图需确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L503` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberCertMapper.getExpiredMemberCert(shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L632` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L254-266` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L124` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L597` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L622 if (globalConfig == null) | `new ValidateException("未找到配置信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#memberCertsForCertCenter(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L68-L88`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getMemberCertsForWxCertCenter(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L478-L482`
- `[L2 service]` `com.shy.db.service.impl.CertServiceImpl#getHiddenMemberCert(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L173-L176`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getMemberCertsForWxCertCenter(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L472-L506`
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#getHiddenMemberCert(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L619-L633`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#certList(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L110-L125`
- `[L3 service]` `com.shy.db.service.impl.MemberCertServiceImpl#setCertName(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1061-L1073`
- `[L4 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`
- `[L4 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#oweFeeDisplay(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertByIds(java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L590-L599`
