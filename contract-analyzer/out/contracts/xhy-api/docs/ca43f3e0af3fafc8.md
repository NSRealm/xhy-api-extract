# `GET /admin/sms/getRecordCountByType` — 短信统计

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ca43f3e0af3fafc8` |
| 声明路径模板 | `/admin/sms/getRecordCountByType` |
| 解析后路径 | `/admin/sms/getRecordCountByType` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminSmsController#getRecordCountByType(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminSmsController.java#L253-L264` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |

> Javadoc: 按类型统计短信发送数量 @param shId  协会 id @return 各类型短信统计

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

调用方无显式业务参数。

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端短信统计接口，GET /admin/sms/getRecordCountByType，需管理端登录态并由 @RequestShId 注入租户，无 query 参数。先按 shId 查 zp_chamber 取短信余额与关闭类型 close_sms，再调 smsRecordMapper.selectRecordTotalByShId 与 getSmsRecordCountByType 统计 zp_sms_record，遍历 SmsTemplateEnum 全量模板组装发送状态、关闭标记与历史发送条数，返回 smsNumber/costCountTotal/recordTotal/resultList。只读接口，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 管理端鉴权通过后由 @RequestShId 注入 shId，controller 直接调用 smsService.getSmsRecordCountByType(shId)；service 先 chamberMapper.selectByPrimaryKey(shId) 读 zp_chamber | zp_chamber | 得到协会实体（余额 smsNumber、close_sms）；chamber 为 null 时直接 return null | `xhy-api/src/main/java/com/shy/admin/controller/AdminSmsController.java#L261-L263`, `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1099-L1103` |
| 2 | 无条件（前置校验通过后执行） | SmsTemplateEnum.getAll 取全部短信模板，按 chamber.smsNumber<1 且 overdraft==0 置 sendStatus=0，否则置 1 | SmsTemplateEnum, sendStatus | 得到各模板当前是否可发送的初始状态 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1105-L1110` |
| 3 | 无条件（前置校验通过后执行） | 调用 smsRecordMapper.selectRecordTotalByShId(shId) 统计 zp_sms_record 该协会发送总条数；并把 chamber.close_sms 按逗号拆分、过滤空白后 parseInt 得到关闭类型列表 | zp_sms_record, chamber.close_sms | 得到 recordTotal 与 closed 关闭类型列表 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1114-L1117`, `xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L36-L38` |
| 4 | 无条件（前置校验通过后执行） | 调用 smsRecordMapper.getSmsRecordCountByType(shId) 按短信类型聚合 zp_sms_record，转成 Map<type, 统计对象> | zp_sms_record | 得到各模板类型的历史发送条数映射 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1119-L1120`, `xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L24-L30` |
| 5 | 无条件（前置校验通过后执行） | 遍历模板组装 TkSmsTemplateForStatistics（id/type/content/receiver/overdraft/close/total），累计 costCountTotal，当 sendStatus=1 且 close=1 时把 sendStatus 置 2 | resultList, costCountTotal | 得到全部模板的统计行列表，缺省类型 total 记 0 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1122-L1144` |
| 6 | 无条件（前置校验通过后执行） | map 放入 smsNumber/costCountTotal/recordTotal/resultList，controller 用 ResponseUtil.ok(map) 包装返回 | ResponseUtil.ok, {smsNumber,costCountTotal,recordTotal,resultList} | 返回 HTTP 200、业务码 0，data 为四项统计映射 | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1146-L1152`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- shId 对应的协会在 zp_chamber 中不存在 → service 直接 return null，最终返回 HTTP 200、业务码 0、data=null（不抛业务异常）（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1100-L1103`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20`）
- @RequestShId 无法取到当前租户（登录上下文缺失，抛 NoAuthorityException） → 返回 HTTP 200、业务码 426，由 GlobeExceptionHandler 统一包装（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- 协会短信余额 smsNumber<1 且模板 overdraft=0（非透支类型） → 该模板 sendStatus=0，前端据此禁止发送该类短信（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1107-L1110`）
- 模板类型在 close_sms 关闭列表中且 sendStatus 原为 1 → sendStatus 被置为 2（可开通/已关闭态），close 字段为 1（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1135-L1141`）
- 某短信类型在 zp_sms_record 中无历史发送记录 → countMap 取不到时使用空统计对象，total 记为 0，接口仍返回该模板行（`xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1131-L1134`）

### 5.4 静态不可判定 / 待核实项

- close_sms 若含非数字内容，Integer::parseInt 会抛 NumberFormatException，该异常的全局映射未在 digest 中体现。
- chamber.smsNumber 为 null 时 L1109 的 smsNumber < 1 拆箱可能空指针，digest 未体现该字段的非空约束。
- TkSmsRecordMapper.xml 中两个统计 SQL 的过滤条件（deleted/result 等）未在摘要中完整展开。
- SmsTemplateEnum.getAll 的模板全集与 overdraft/receiver 配置来源未在 digest 中给出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_chamber` | 无条件 | `chamberMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1100` |
| `read` (SELECT) | `zp_sms_record` | 无条件 | `smsRecordMapper.selectRecordTotalByShId(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1114` / XML `xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L36-38` |
| `read` (SELECT) | `zp_sms_record` | 无条件 | `smsRecordMapper.getSmsRecordCountByType(shId)` | `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1119` / XML `xhy-biz/xhy-biz-message/src/main/resources/com/shy/db/dao/TkSmsRecordMapper.xml#L24-30` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminSmsController#getRecordCountByType(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminSmsController.java#L253-L264`
- `[L1 service]` `com.shy.db.service.impl.SmsServiceImpl#getSmsRecordCountByType(java.lang.Integer)` → `xhy-biz/xhy-biz-message/src/main/java/com/shy/db/service/impl/SmsServiceImpl.java#L1098-L1153`
