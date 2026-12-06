# `GET /mina/wx/cert/getCertApplyFee` — 获取待申领证书的费用

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ebdb12c6cf5d559b` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/getCertApplyFee` |
| 解析后路径 | `/mina/wx/cert/getCertApplyFee` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#getCertApplyFee(java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L312-L317` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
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
| `query` | `mcId` | `java.lang.Long` | 是 | - |  |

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
      "type": [
        "number",
        "null"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端证书申领费用查询接口：GET /mina/wx/cert/getCertApplyFee，按 mcId 读取成员证书与证书模板，再依证书等级表单选项返回对应申领费用，最终以 ResponseUtil.ok 返回 BigDecimal。鉴权为 mina Bearer/legacy（/mina/** 匿名准入）并受请求签名校验等横切规则约束。全程只读，无写库、无跨服务 Feign、无事件/缓存副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收必填查询参数 mcId，调用 certService.getMemberCertFee(mcId)，逐层转发至 MemberCertServiceImpl | WxCertController.getCertApplyFee, CertServiceImpl.getMemberCertFee | 进入费用计算逻辑 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L312-L317`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L110-L113` |
| 2 | 无条件（前置校验通过后执行） | 按 mcId 查询 zp_member_cert：memberCertMapper.selectByPrimaryKey(mcId) | zp_member_cert | 成员证书不存在或 deleted=true 时直接返回 BigDecimal.ZERO | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L998-L1000` |
| 3 | 无条件（成员证书有效时执行） | 按 memberCert.getCertId() 查询 zp_cert：certMapper.selectByPrimaryKey(memberCert.getCertId())，取证书模板 | zp_cert | 得到 ZpCert，用于读取基础费用 cert.getCertFee() 与表单 id | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1002` |
| 4 | 仅在 memberCert.getCertLevel() == null 时触发 | 直接返回证书基础费用 cert.getCertFee()，不再查询等级字段 | zp_cert.cert_fee | 返回基础费用 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1003-L1005` |
| 5 | 仅在 memberCert.getCertLevel() 非空时触发 | 调用 certTemplateService.getCertLevelsByCertId(shId,certId)：getLevelPermitField 以 certMapper.selectByPrimaryKeyWithTenant(certId,shId) 校验模板，再经 fieldMapper.selectByExampleLimitOne 查 xhy_form_field 的 CERT_LEVEL 字段 | zp_cert, xhy_form_field | 得到等级选项列表；模板查不到时 AssertUtils.error 抛业务码 447（未找到证书模板！） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L846-L851`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L100-L107` |
| 6 | 仅在等级选项列表 levelList 为空时触发 | 回退返回证书基础费用 cert.getCertFee() | zp_cert.cert_fee | 返回基础费用 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1007-L1009` |
| 7 | 仅在等级选项列表 levelList 非空时触发 | 按 memberCert.getCertLevel() 在选项列表中匹配 option.v，命中取 option.f 作为等级费用，否则回退 cert.getCertFee() | xhy_form_field | 命中且费用非空时返回等级费用，否则返回基础费用 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1010-L1012` |
| 8 | 无条件（费用计算完成后执行） | 控制器以 ResponseUtil.ok(certFee) 包装返回 BigDecimal 费用 | ResponseUtil.ok | HTTP 200、业务码 0，data 为费用金额 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L315-L316`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 mcId → HTTP 200、业务码 443（GlobeExceptionHandler 映射 MissingServletRequestParameterException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- mcId 传入非数字导致类型转换失败 → HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- mcId 对应 zp_member_cert 不存在或 deleted=true → HTTP 200、业务码 0，data 为 0（BigDecimal.ZERO）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L999-L1000`）
- 按租户查询 zp_cert 模板为空（getLevelPermitField 中 cert == null） → HTTP 200、业务码 447，抛 AssertUtils.error 业务异常（未找到证书模板！）（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849`）
- 成员证书等级在 CERT_LEVEL 选项列表中未命中或等级费用为空 → HTTP 200、业务码 0，data 回退为证书基础费用 cert.getCertFee()（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1010-L1011`）

### 5.4 静态不可判定 / 待核实项

- certMapper.selectByPrimaryKey(memberCert.getCertId()) 结果未判空，证书主表记录缺失时可能空指针。
- 等级比较 memberCert.getCertLevel() == option.getV() 为 Integer 拆箱比较，静态无法确认两者类型一致。
- CERT_LEVEL.getFieldProperty() 的常量值及等级选项 JSON 结构未在 digest 中展开。
- FormOption.getF() 费用字段的精度与单位未在切片中说明。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByPrimaryKey(mcId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L998` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKey(memberCert.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1002` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L848` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(cert == null,"未找到证书模板！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L849` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#getCertApplyFee(java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L312-L317`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#getMemberCertFee(java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L110-L113`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getMemberCertFee(java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L996-L1012`
- `[L3 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getCertLevelsByCertId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L449-L456`
- `[L4 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getLevelPermitField(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L846-L851`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590`
- `[L6 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L100-L107`
