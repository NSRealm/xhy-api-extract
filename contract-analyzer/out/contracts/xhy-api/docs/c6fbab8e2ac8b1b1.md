# `GET /mms/supplyDemand/tagTree` — 供求分类树

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c6fbab8e2ac8b1b1` |
| 声明路径模板 | `/mms/supplyDemand/tagTree` |
| 解析后路径 | `/mms/supplyDemand/tagTree` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSupplyDemandController#tagTree(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L77-L84` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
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

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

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
              "integer",
              "null"
            ]
          },
          "parentId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "type": {
            "type": [
              "integer",
              "null"
            ]
          },
          "tagName": {
            "type": [
              "string",
              "null"
            ]
          },
          "tagImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）"
          },
          "btnText": {
            "type": [
              "string",
              "null"
            ],
            "description": "底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）"
          },
          "unfoldText": {
            "type": [
              "string",
              "null"
            ],
            "description": "展开全文自定义文字（迁自 zp_supply_tag，供需专用）"
          },
          "isShow": {
            "type": [
              "boolean",
              "null"
            ]
          },
          "formId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "supplyId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "deleted": {
            "type": [
              "integer",
              "null"
            ]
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
          "childNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "二级子分类数量（一级分类列表回显用，非表字段）"
          },
          "childTags": {
            "type": "array",
            "items": {
              "type": [
                "object",
                "null"
              ],
              "x-ref": "com.shy.db.entity.XhyClassification"
            },
            "description": "二级子分类（树形接口装配用，非表字段）"
          },
          "industryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categoryName": {
            "type": [
              "string",
              "null"
            ]
          },
          "categorySn": {
            "type": [
              "integer",
              "null"
            ]
          }
        },
        "x-javaType": "com.shy.db.entity.XhyClassification"
      }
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/supplyDemand/tagTree 查询供求分类树。请求需 Bearer 令牌并经过请求签名校验；按必填 query 参数 shId 将客户端 type=0 映射为存储分类 type 后查询 xhy_classification，按 parentId 组装两级树，再把存储 type 递归转换回客户端 type 后返回。接口只读，无写库、无跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | @RequestParam 解析必填 shId，空值/类型错误由全局异常处理映射；请求已通过 Bearer 令牌与签名校验 | shId | 参数缺失返回 443、类型错误返回 445；通过后继续 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L77-L84`, `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54` |
| 2 | 无条件（前置校验通过后执行） | SupplyTypeMapper.toClassificationType(0) 将客户端供求类型映射为存储分类 type | XhyClassification.type | 得到供求分类对应的存储 type，用于后续查询 | `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40`, `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L77-L84` |
| 3 | 无条件（前置校验通过后执行） | classificationService.getTagTree 内 classificationMapper.selectByExample(example) 按 shId+type+deleted=0 查询 xhy_classification，按 sort_order asc, id 排序 | xhy_classification | 得到同协会同类型的全量分类记录 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`, `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L270-L294` |
| 4 | 无条件（前置校验通过后执行） | 以 parentId=0 作为一级、parentId>0 挂入对应父节点 childTags，组装两级树 | childTags | 返回两级分类树；无数据时返回空列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L270-L294` |
| 5 | 无条件（前置校验通过后执行） | toClientView 递归将存储 type 转回客户端 type，随后 ResponseUtil.ok(tree) 返回 | response | HTTP 200、业务码 0，data 为分类树 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L169-L179`, `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L42-L62` |

### 5.3 边界条件与异常分支

- 缺少必填 query 参数 shId → 返回 HTTP 200、业务码 443（缺少必填请求参数）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 类型转换失败（如传非整数字符串） → 返回 HTTP 200、业务码 445（参数类型转换或校验失败）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 该 shId + 供求分类 type 下无任何分类数据 → 返回 HTTP 200、业务码 0，data 为空数组（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L270-L294`）

### 5.4 静态不可判定 / 待核实项

- ClassificationTypeEnum.SUPPLY_DEMAND.getType() 的具体数值未在 digest 中直接给出（注释称存储 type 为 19）
- shId 传空白串时经空白串转 null 解析器处理后的最终返回码未静态确认
- childTags 的初始化与持久化无写入，仅在返回视图上生效，具体实体初始化逻辑未在切片中给出

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSupplyDemandController#tagTree(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L77-L84`
- `[L1 mapper]` `com.shy.common.util.SupplyTypeMapper#toClassificationType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L21-L40`
- `[L1 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getTagTree(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L270-L294`
- `[L1 controller]` `com.shy.mms.controller.MmsSupplyDemandController#toClientView(java.util.List)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSupplyDemandController.java#L169-L179`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`
- `[L2 mapper]` `com.shy.common.util.SupplyTypeMapper#toClientType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/SupplyTypeMapper.java#L42-L62`
