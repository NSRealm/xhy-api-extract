# `GET /mina/wx/activity/category_list` — getNewsCategoryList

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `f60e51bbedfbd13d` |
| 声明路径模板 | `/${minaCp.name}/wx/activity/category_list` |
| 解析后路径 | `/mina/wx/activity/category_list` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxActivityController#getNewsCategoryList(java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L278-L281` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：4） |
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
| `query` | `branchId` | `java.lang.Integer` | 否 | `0` |  |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：查询活动分类列表（GET /mina/wx/activity/category_list），shId 必填、branchId 默认 0。鉴权为 mina_bearer_or_legacy（Bearer 或 /mina 匿名准入），并经过请求签名/防重放校验。流程：controller 调 activityService.getClassification，固定按 type=活动分类类型、isShow=1、deleted=0 构造 ZPExample，由 classificationMapper.selectByExample 读 xhy_classification，按 sort_order asc,id 排序返回列表；注意 branchId 参数未参与查询，全程只读。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 接收 GET 请求，绑定必填 shId 与默认值 0 的 branchId，调用 activityService.getClassification(shId,branchId) | WxActivityController#getNewsCategoryList, activityService.getClassification | 进入活动分类查询链路 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L278-L280` |
| 2 | 无条件（前置校验通过后执行） | activityService.getClassification 委托 classificationService.getListByType(shId, ClassificationTypeEnum.ACTIVITY.getType(), true)，branchId 未传入 | ActivityServiceImpl#getClassification, ClassificationServiceImpl.getListByType | 以活动分类类型与 isShow=true 进入下游查询 | `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1824-L1827` |
| 3 | 无条件（前置校验通过后执行） | getListByType 构造 ZPExample：shId、type、deleted=0、isShow=1 条件，parentId 传 null 不加条件，排序 sort_order asc,id，执行 classificationMapper.selectByExample 读 xhy_classification | xhy_classification, classificationMapper.selectByExample | 返回符合条件的活动分类实体列表 | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L59` |
| 4 | 无条件（前置校验通过后执行） | controller 用 ResponseUtil.ok 包装分类列表并返回 | ResponseUtil.ok | 返回 HTTP 200、业务码 0 的分类列表 | `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L280`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId → 返回 HTTP 200、业务码 443（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId 或 branchId 参数类型转换失败 → 返回 HTTP 200、业务码 445（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 请求传入 branchId（含非 0 值） → branchId 未参与查询条件，返回结果与 branchId=0 相同（`xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1826`）
- 该 shId 下无匹配的活动分类（或分类均被隐藏/删除） → 返回 HTTP 200、业务码 0，data 为空数组（`xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L59`）

### 5.4 静态不可判定 / 待核实项

- branchId 请求参数未参与查询，可能为历史兼容字段，无法静态确认是否应作为过滤条件。
- ClassificationTypeEnum.ACTIVITY 的 type 具体数值未在切片中展开。
- isShow=true 为固定过滤，后台隐藏分类不会出现在结果中。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_classification` | 无条件 | `classificationMapper.selectByExample(example)` | `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L59` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxActivityController#getNewsCategoryList(java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxActivityController.java#L278-L281`
- `[L1 service]` `com.shy.db.service.impl.ActivityServiceImpl#getClassification(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-activity/src/main/java/com/shy/db/service/impl/ActivityServiceImpl.java#L1824-L1827`
- `[L2 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Boolean)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L38-L41`
- `[L3 service]` `com.shy.db.service.impl.ClassificationServiceImpl#getListByType(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.String,java.lang.String)` → `xhy-biz/xhy-db-kernel/src/main/java/com/shy/db/service/impl/ClassificationServiceImpl.java#L43-L60`
