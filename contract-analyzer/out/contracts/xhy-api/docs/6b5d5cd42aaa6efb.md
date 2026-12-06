# `GET /mina/wx/activity/list_by_categorySnV3` — 活动列表（双轨 VO）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `6b5d5cd42aaa6efb` |
| 声明路径模板 | `/${minaCp.name}/wx/activity/list_by_categorySnV3` |
| 解析后路径 | `/mina/wx/activity/list_by_categorySnV3` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityController#getListV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L67-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `categorySn` | `java.lang.Integer` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `branchId` | `java.lang.Integer` | 否 | - |  |
| `query` | `limit` | `java.lang.Integer` | 否 | `10` |  |
| `query` | `roleCode` | `java.lang.Integer` | 否 | `5` |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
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

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_mina_style_config` | 无条件 | `minaStyleConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L63` |
| `read` (SELECT) | `xhy_activity` | L1908 if (showOverActivity != null && !showOverActivity) | `activityMapper.getNotOverActivity(shId,categorySns,title,branchId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1909` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L182-299` |
| `read` (SELECT) | `xhy_sign_up_info` | L1908 if (showOverActivity != null && !showOverActivity) | `activityMapper.getNotOverActivity(shId,categorySns,title,branchId)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1909` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L182-299` |
| `read` (SELECT) | `xhy_activity` | 无条件 | `activityMapper.selectWxListByCategorySn(shId,categorySns,branchId,title)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1911` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L300-358` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `activityMapper.selectWxListByCategorySn(shId,categorySns,branchId,title)` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1911` / XML `xhy-biz/xhy-biz-activity/src/main/resources/com/shy/db/dao/XhyActivityMapper.xml#L300-358` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147` |
| `read` (SELECT) | `xhy_sign_up_request` | 无条件 | `requestMapper.selectByExample(example)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L71` |
| `read` (SELECT) | `xhy_sign_request_fee` | 无条件 | `requestFeeMapper.getTotalFeeByRequestId(requestIds)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L82` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignRequestFeeMapper.xml#L69-78` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1886 if (minaStyleConfig == null) | `new ValidateException("参数错误！")` | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1887` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityController#getListV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L67-L72`
- `[L1 service]` `com.shy.db.service.impl.ActivityServiceImpl#getListByCategorySnV3(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L438-L442`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#wrapMapListWithActivityListItemVos(java.util.Map)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L459-L472`
- `[L2 service]` `com.shy.db.service.impl.ActivityServiceImpl#getListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1882-L1898`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#buildActivityListItemVos(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L419-L436`
- `[L3 service]` `com.shy.db.service.impl.ChamberConfigServiceImpl#getMinaStyleConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L61-L64`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#selectWxListByCategorySn(java.lang.Integer,java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1900-L1903`
- `[L3 service]` `com.shy.db.service.impl.ActivityServiceImpl#setAlreadyRegisterCount(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1930-L1953`
- `[L4 service]` `com.shy.db.service.impl.ActivityServiceImpl#loadSignUpInfoMapByActivityIds(java.util.List)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L474-L483`
- `[L4 component]` `com.shy.db.support.LegacyMinaActivitySignUpAssembler#clearSignUpTransientFields(com.shy.db.entity.XhyActivity)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L86-L113`
- `[L4 service]` `com.shy.db.service.impl.ActivityServiceImpl#selectPcListByCategorySn(java.lang.Integer,java.lang.String,java.lang.String,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1905-L1912`
- `[L4 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getListBySubjectIds(java.util.List,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L139-L148`
- `[L4 component]` `com.shy.db.support.LegacyMinaActivitySignUpAssembler#mergeToActivities(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L51-L59`
- `[L4 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getRegisterAlreadyNum(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L285-L288`
- `[L5 component]` `com.shy.db.support.LegacyMinaActivitySignUpAssembler#mergeToActivity(com.shy.db.entity.XhyActivity,com.shy.db.entity.XhySignUpInfo)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/support/LegacyMinaActivitySignUpAssembler.java#L61-L84`
- `[L5 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getRegisterAlreadyNum(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L472-L487`
- `[L6 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getRequestBySuIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L60-L72`
- `[L6 component]` `com.shy.db.service.support.SignUpRequestQuerySupport#getTotalFeeByRequestId(java.util.List)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L74-L84`
- `[L6 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getEffectiveCount(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L489-L512`
