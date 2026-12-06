# `GET /superAdmin/wechatWork/followList` — followList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-super-admin` (`xhy-super-admin`, 端口 `8088`) |
| 路由 ID | `dbcd2712fde2f62f` |
| 声明路径模板 | `/superAdmin/wechatWork/followList` |
| 解析后路径 | `/superAdmin/wechatWork/followList` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.superAdmin.controller.SuperWechatWorkController#followList(java.lang.String,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L186-L203` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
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
| `query` | `roomId` | `java.lang.String` | 否 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | - |  |
| `query` | `size` | `java.lang.Integer` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `return` | 200 | `-1` | `application/json` | `json` |  |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": -1
    },
    "errmsg": {
      "const": "当前群未关联协会"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开白名单 GET 分页查询接口：根据企业微信群 roomId 查询关联协会 shId 后，分页返回该协会未删除的技术支持跟进记录列表（list 与 total）。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 收到 GET /superAdmin/wechatWork/followList 请求（白名单接口，跳过认证） | 调用 wechatWorkService.findShIdByRoomId(roomId)，若 roomId 非空白则查询表 `xhy_wechat_room`（deleted=false）获取关联协会 shId | `xhy_wechat_room` | 若 shId == null，直接返回 HTTP 200、业务码 -1（"当前群未关联协会"）；否则继续执行 | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L186-L192`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L579-L583`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L804-L811`, `xhy-common/src/main/java/com/shy/common/util/CommonUtil.java#L374-L376` |
| 2 | 已获取到关联协会 shId | 规范化分页参数（page < 1 或 null 时设为 1；size < 1 或 null 时设为 10），调用 techSupportChamberService.followList(shId, page, size) 分页查询表 `xhy_tech_support_follow` | `xhy_tech_support_follow` | 按 deleted=0、shId 匹配并按 create_time desc 排序分页查询，返回 HTTP 200、业务码 0 及包含 list 与 total 的分页数据（若捕获 ValidateException 则返回业务码 -1） | `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L193-L202`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/TechSupportChamberServiceImpl.java#L176-L187` |

### 5.3 边界条件与异常分支

- roomId 为空白、或表 `xhy_wechat_room` 未查到未删除记录、或对应 shId 为 null → 返回 HTTP 200、业务码 -1（"当前群未关联协会"）（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L189-L192`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L579-L583`, `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L804-L811`）
- page 为 null 或小于 1；size 为 null 或小于 1 → 自动兜底修正为 page = 1、size = 10（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L193-L198`）
- 查询参数类型转换/绑定失败或方法内抛出 ValidateException → 参数绑定异常由全局异常处理返回业务码 445；ValidateException 被 Controller 捕获返回业务码 -1（`xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L200-L202`）

### 5.4 静态不可判定 / 待核实项

- PageHelper 与 PageInfo 分页插件的具体方言配置与自动改写 SQL 细节未在源码切片中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_tech_support_follow` | 无条件 | `followMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/TechSupportChamberServiceImpl.java#L183` |
| `read` (SELECT) | `xhy_wechat_room` | 无条件 | `xhyWechatRoomMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L810` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.superAdmin.controller.SuperWechatWorkController#followList(java.lang.String,java.lang.Integer,java.lang.Integer)` → `xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperWechatWorkController.java#L186-L203`
- `[L1 service]` `com.shy.db.service.impl.WechatWorkServiceImpl#findShIdByRoomId(java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L579-L583`
- `[L1 service]` `com.shy.db.service.impl.TechSupportChamberServiceImpl#followList(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/TechSupportChamberServiceImpl.java#L176-L187`
- `[L2 service]` `com.shy.db.service.impl.WechatWorkServiceImpl#findRoomByRoomId(java.lang.String)` → `xhy-biz/xhy-biz-thirdparty/src/main/java/com/shy/db/service/impl/WechatWorkServiceImpl.java#L804-L811`
