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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端活动列表 V3（双轨 VO）接口 GET /mina/wx/activity/list_by_categorySnV3，经会员端匿名准入与 Bearer 令牌认证。内部复用 getListByCategorySn：读 xhy_mina_style_config（缺失抛业务码 447），分页查 xhy_activity 并补全已报名人数（xhy_sign_up_info、xhy_sign_up_request、xhy_sign_request_fee），最后把 list 包装为 ActivityListItemVo：清空 activity 上 legacy 报名 Transient，signUpInfo 独立返回。只读，无写库、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 会员端请求经 /mina/** 匿名准入与 Bearer 令牌认证后进入控制器，绑定必填 shId 及 categorySn、page、branchId、limit、roleCode，并调用 activityService.getListByCategorySnV3(shId, categorySn, roleCode, page, limit, branchId)。 | WxActivityController#getListV3 | 参数进入服务层，开始活动列表 V3 查询。 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L69-L71`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L86-L95` |
| 2 | 无条件（前置校验通过后执行） | getListByCategorySnV3 委托 getListByCategorySn 完成后续查询，返回后由 wrapMapListWithActivityListItemVos 复制 map 并将 list 替换为 ActivityListItemVo 列表。 | ActivityServiceImpl#getListByCategorySnV3 | map 的 list 被替换为双轨 VO 列表，其余键保留。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L440-L441`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L469-L470` |
| 3 | 无条件（前置校验通过后执行） | 读取小程序样式配置：chamberConfigService.getMinaStyleConfig(shId) 内部调用 minaStyleConfigMapper.selectByPrimaryKey(shId)，读取 xhy_mina_style_config；为 null 时 throw new ValidateException("参数错误！")。 | xhy_mina_style_config | 配置存在则继续；为 null 时抛 ValidateException，返回业务码 447。 | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L63`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1885-L1887` |
| 4 | 仅在 L1908 if (showOverActivity != null && !showOverActivity) 成立时触发 | PageHelper.startPage(page, limit) 设置分页后，调用 activityMapper.getNotOverActivity(shId,categorySns,title,branchId) 查询未结束活动，读取 xhy_activity 并关联读取 xhy_sign_up_info。 | xhy_activity, xhy_sign_up_info | 返回过滤掉已结束活动的分页结果集。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1908-L1909`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1890-L1891` |
| 5 | 仅在 L1908 if (showOverActivity != null && !showOverActivity) 不成立时触发（showOverActivity 为 null 或 true） | 调用 activityMapper.selectWxListByCategorySn(shId,categorySns,branchId,title) 查询活动列表，读取 xhy_activity 与 xhy_sign_up_info；categorySn 为空或为 14 时 categorySns 置空。 | xhy_activity, xhy_sign_up_info | 返回包含已结束活动的分页结果集。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1911`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1907` |
| 6 | 仅在活动列表非空时触发（setAlreadyRegisterCount 对空列表直接返回） | signUpInfoService.getListBySubjectIds(subjectIds, 1) 内部调用 signUpInfoMapper.selectByExample(example) 读取 xhy_sign_up_info，再经 legacyMinaAssembler.mergeToActivities 合并报名配置并回填已报名人数。 | xhy_sign_up_info | 活动对象获得报名配置与 registrationAlready 已报名人数。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1936`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147` |
| 7 | 仅在报名单 suIds 非空时触发（getRegisterAlreadyNum 对空 suIds 直接返回空 Map） | signUpRequestQuerySupport.getRequestBySuIds(shId, suIds) 内部调用 requestMapper.selectByExample(example) 读取 xhy_sign_up_request（shId、deleted=0、suId in）。 | xhy_sign_up_request | 按 suId 分组得到各报名单下的报名申请集合。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L71` |
| 8 | 仅在报名申请 requestIds 非空时触发（getTotalFeeByRequestId 对空列表直接返回空 Map） | requestFeeMapper.getTotalFeeByRequestId(requestIds) 读取 xhy_sign_request_fee 汇总费用，并按取消状态、审核状态与费用是否大于 0 计算有效报名数。 | xhy_sign_request_fee | 得到报名单到已报名人数的映射。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/support/SignUpRequestQuerySupport.java#L82`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L483` |
| 9 | 仅在活动列表非空时触发（buildActivityListItemVos 对空列表直接返回空集合） | 按活动 id 调 loadSignUpInfoMapByActivityIds → signUpInfoService.getListBySubjectIds → signUpInfoMapper.selectByExample 再读 xhy_sign_up_info；对每个活动执行 legacyMinaAssembler.clearSignUpTransientFields(activity) 清空 legacy 报名字段，组装 ActivityListItemVo(activity, signUpInfo)。 | xhy_sign_up_info, ActivityListItemVo | 活动上 legacy 报名 Transient 被置空，报名配置独立放在 signUpInfo 字段。 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L428-L433`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L147` |
| 10 | 无条件（VO 组装完成后执行） | 控制器通过 ResponseUtil.ok(map) 返回结果，map 含 count 与已替换为双轨 VO 的 list。 | ActivityListItemVo | HTTP 200、业务码 0，data 含 total 计数与 ActivityListItemVo 列表。 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L71`, `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L470-L471` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 统一处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 分页/分类等 Integer 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 统一处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- shId 对应的小程序样式配置不存在（minaStyleConfig == null） → 返回 HTTP 200、业务码 447，提示「参数错误！」。（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1886-L1887`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）

### 5.4 静态不可判定 / 待核实项

- getNotOverActivity 与 selectWxListByCategorySn 的 XML 动态 SQL（foreach/if）细节未完全展开，联表与过滤行为无法逐条确认。
- 两处 getListBySubjectIds 分别传常量 1 与 SignUpTypeEnum.ACTIVITY.getType()，二者取值是否一致无法静态确认。
- PageHelper 生成的 count 语句与分页行为未在源码切片中体现。
- ActivityListItemVo 内部字段结构未在 digest 中展开，返回体字段清单无法静态确认。

### 5.5 静态确定性行为证据表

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
