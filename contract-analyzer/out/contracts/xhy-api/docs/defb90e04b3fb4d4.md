# `GET /pcWeb/home/periodicals` — periodical

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `defb90e04b3fb4d4` |
| 声明路径模板 | `/pcWeb/home/periodicals` |
| 解析后路径 | `/pcWeb/home/periodicals` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcHomeController#periodical(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L151-L156` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：9） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `tagId` | `java.lang.Integer` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `10` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shIdMapping` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：官网 PC 端电子会刊列表接口，公开白名单路径（SecurityConfig 忽略认证），仍受全局限流与请求签名约束，@DomainMapping/@RequestUser 注入站点与登录用户。按 shId 分页查询 zp_periodical（仅已发布且发布时间不晚于当前），校验 tagId 属于该租户会刊分类，再回填标签名与等级名称后返回 list/count。若租户角色表为空，会触发 zp_role 批量初始化写入。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（入口必执行） | 解析请求：shIdMapping 由 @DomainMapping、userId 由 @RequestUser(false) 注入，page/size 默认 1/10，调用 getWxPeriodicalList(shId,page,size,userId,tagId,"")。 | PcHomeController#periodical, periodicalService.getWxPeriodicalList | 进入会刊列表查询流程。 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L151-L156` |
| 2 | 无条件（前置校验通过后执行） | getPeriodicalList 构造 ZPExample（shId、deleted=0、publishStatus=1、publishTime<=now，tagId 可选），PageHelper.startPage(page,size) 后 periodicalMapper.selectByExample 查 zp_periodical。 | zp_periodical, periodicalMapper.selectByExample | 得到分页后的会刊列表。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L68-L88` |
| 3 | 无条件（前置校验通过后执行） | classificationService.getListByType(shId,PERIODICAL,null) 查 xhy_classification，得到本租户会刊分类 id 列表，用于 tagId 校验与标签名映射。 | xhy_classification, classificationService.getListByType | 得到分类 id 列表 tagIdList。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |
| 4 | 仅在 L84 if (tagId != null && !tagIdList.contains(tagId)) 成立时触发 | 抛出 ValidateException("该分类不存在")，中止列表查询与后续回填。 | ValidateException, tagId | HTTP 200、业务码 447。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L84-L85`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84` |
| 5 | 仅在 L53 if (null == list \|\| list.isEmpty()) 成立时触发 | getWxPeriodicalList 直接返回 null，跳过标签名与权限回填。 | getWxPeriodicalList | HTTP 200、业务码 0，data 为 null。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L52-L55` |
| 6 | 无条件（前置校验通过后执行） | setTagName 再次查 xhy_classification 组成 id→tagName 映射并回填每个会刊的 tagName。 | setTagName, xhy_classification | 列表元素带上标签名称。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L56`, `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L188-L197` |
| 7 | 无条件（前置校验通过后执行） | setPermission 调 roleService.getList(shId) 查 zp_role（按 role_code 排序），取 roleCode<4 组成权限名称映射。 | zp_role, roleService.getList | 得到等级名称映射 roleMap。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L209-L214` |
| 8 | 仅在 L36 if (roleList == null \|\| roleList.isEmpty()) 成立时触发 | 取 shId=0 的角色复制为本租户并置 id=null，roleMapper.batchInsertSelective(list) 写入 zp_role，随后重新读取本租户角色。 | zp_role, roleMapper.batchInsertSelective | 本租户角色初始化完成，继续回填权限名称。 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L36-L44` |
| 9 | 无条件（前置校验通过后执行） | resourcePath/pdfImg 置空，组装 map{list,count=PageInfo.of(list).getTotal()}，ResponseUtil.ok(map) 返回。 | ResponseUtil.ok, PageInfo | HTTP 200、业务码 0，返回 list 与 count。 | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L58-L65` |

### 5.2 副作用汇总

- **db_write** `zp_role`：roleService.getList 中本租户角色为空时，取 shId=0 角色复制并 roleMapper.batchInsertSelective(list) 写入 zp_role（L43）（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43`）

### 5.3 边界条件与异常分支

- tagId 不在该租户会刊分类列表中 → HTTP 200、业务码 447（ValidateException：该分类不存在）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L84-L85`）
- page/size 无法转换为 Integer → HTTP 200、业务码 445（MethodArgumentTypeMismatchException）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 上下文注入缺失（@DomainMapping/@RequestUser 解析失败抛 NoAuthorityException） → HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 按条件查询不到任何会刊 → HTTP 200、业务码 0，data 为 null（未返回空 list 结构）（`xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L52-L55`）

### 5.4 静态不可判定 / 待核实项

- count 取 PageInfo.of(list).getTotal()，PageHelper 的分页 count 语句由插件生成，静态未展开
- getWxPeriodicalList 返回 null 时 controller 仍 ResponseUtil.ok(null)，前端可观测结构未定义
- RoleLevelEnum 与 roleCode<4 的等级语义未在切片中给出
- classificationService.getListByType(shId,type,null) 的 isShow 过滤为 null，是否包含隐藏分类未确认

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_periodical` | 无条件 | `periodicalMapper.selectByExample(example)` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L88` |
| `write` (DML) | `zp_role` | L36 if (roleList == null \|\| roleList.isEmpty()) | `roleMapper.batchInsertSelective(list)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L43` |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |
| `read` (SELECT) | `zp_role` | 无条件 | `roleMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L213` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L84 if (tagId != null && !tagIdList.contains(tagId)) | `new ValidateException("该分类不存在")` | `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L85` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcHomeController#periodical(java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcHomeController.java#L151-L156`
- `[L1 service]` `com.shy.db.service.impl.PeriodicalServiceImpl#getWxPeriodicalList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L50-L66`
- `[L2 service]` `com.shy.db.service.impl.PeriodicalServiceImpl#getPeriodicalList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L68-L89`
- `[L2 service]` `com.shy.db.service.impl.PeriodicalServiceImpl#setTagName(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L188-L197`
- `[L2 service]` `com.shy.db.service.impl.PeriodicalServiceImpl#setPermission(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-content/src/main/java/com/shy/db/service/impl/PeriodicalServiceImpl.java#L91-L97`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41`
- `[L3 service]` `com.shy.db.service.impl.RoleServiceImpl#getList(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L33-L47`
- `[L4 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`
- `[L4 service]` `com.shy.db.service.impl.RoleServiceImpl#getRolesByShId(java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/RoleServiceImpl.java#L209-L214`
