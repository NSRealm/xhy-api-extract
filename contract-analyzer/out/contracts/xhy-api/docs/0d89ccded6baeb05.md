# `POST /mms/practitioner/equipment/remove` — 删除从业机构仪器设备

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0d89ccded6baeb05` |
| 声明路径模板 | `/mms/practitioner/equipment/remove` |
| 解析后路径 | `/mms/practitioner/equipment/remove` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsPractitionerController#removeEquipment(java.lang.Integer,java.util.List)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L229-L234` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：2） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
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
| `queryOrForm` | `shId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `ids` | `java.util.List<java.lang.Long>` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（2 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：删除从业机构仪器设备（POST /mms/practitioner/equipment/remove）：Bearer 令牌认证（开发环境内网直连免登），方法带 @Transactional。先校验 shId 与 ids 非空，按 shId + id in ids + deleted=false 读取 xhy_practitioner_equipment，查不到则报错；查到后构造 deleted=true、updateTime 的更新列表，调用 equipmentMapper.batchUpdateSelective(updateList) 批量逻辑删除，最后返回成功。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（参数绑定与前置校验通过后执行） | 校验 shId、ids 均非空，否则 AssertUtils.error 抛 ValidateException(“参数不能为空”) | shId, ids | 为空返回 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L106` |
| 2 | 无条件（前置校验通过后执行） | 构造 ZPExample（shId、id in ids、deleted=false）并调用 equipmentMapper.selectByExample(example) 读取待删除设备 | xhy_practitioner_equipment | 为空抛 ValidateException(“仪器设备不存在”)，HTTP 200/447 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L108-L111` |
| 3 | 无条件（前置校验通过后执行） | 将查得设备逐条构造为仅含 id、deleted=true、updateTime 的更新对象列表 updateList | xhy_practitioner_equipment | 得到待软删对象列表，字段保持最小更新集 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L113-L120` |
| 4 | 无条件（前置校验通过后执行） | 调用 equipmentMapper.batchUpdateSelective(updateList) 批量写回逻辑删除标记与更新时间 | xhy_practitioner_equipment | 事务内批量更新成功，异常时回滚 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L121` |
| 5 | 无条件（删除完成后执行） | 由控制器调用 ResponseUtil.ok() 返回删除成功 | response | 返回 HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L229-L234` |

### 5.2 副作用汇总

- **db_write** `xhy_practitioner_equipment`：equipmentMapper.batchUpdateSelective(updateList) 将命中设备的 deleted 置 true 并更新 updateTime（逻辑删除）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L121`）
- **transaction** `PractitionerEquipmentServiceImpl#remove`：@Transactional(rollbackFor=Exception.class) 包裹删除流程（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L104`）

### 5.3 边界条件与异常分支

- shId 为空或 ids 为空集合 → 返回 HTTP 200、业务码 447（参数不能为空）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L106`）
- 按 shId + ids 未查到任何未删除设备 → 返回 HTTP 200、业务码 447（仪器设备不存在）（`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L111`）
- 缺少必填请求参数 shId 或 ids → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 请求参数类型转换失败（如 ids 非数字） → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）

### 5.4 静态不可判定 / 待核实项

- 查询只按 shId + ids 过滤，若 ids 中部分不属于当前租户会被静默忽略（只要命中至少一条即不报错）。
- batchUpdateSelective 的分批与字段更新策略未展开，批量上限无法确认。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_practitioner_equipment` | 无条件 | `equipmentMapper.selectByExample(example)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L110` |
| `write` (DML) | `xhy_practitioner_equipment` | 无条件 | `equipmentMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L121` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null \|\| ids == null \|\| ids.isEmpty(),"参数不能为空")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L106` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(equipmentList == null \|\| equipmentList.isEmpty(),"仪器设备不存在")` | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L111` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L104`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsPractitionerController#removeEquipment(java.lang.Integer,java.util.List)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsPractitionerController.java#L229-L234`
- `[L1 service]` `com.shy.db.service.impl.PractitionerEquipmentServiceImpl#remove(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/service/impl/PractitionerEquipmentServiceImpl.java#L103-L122`
