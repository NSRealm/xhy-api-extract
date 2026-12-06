# `POST /server/form/getPageByIds` — getPageByIds

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `5f4eeab5677abad6` |
| 声明路径模板 | `/server/form/getPageByIds` |
| 解析后路径 | `/server/form/getPageByIds` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.FormServer#getPageByIds(java.util.List)` |
| 声明返回类型 | `java.util.List<com.shy.db.entity.XhyFormPage>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L280-L283` |
| 行为复杂度 | `SIMPLE_CRUD`（调用闭包方法数：2） |
| 内部 Feign 调用方 | `FormClient.getPageByIds(java.util.List)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `queryOrForm` | `pageIds` | `java.util.List<java.lang.Long>` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "array",
  "items": {
    "type": "object",
    "properties": {
      "id": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "主键自增"
      },
      "shId": {
        "type": [
          "integer",
          "null"
        ],
        "description": "商会id"
      },
      "formId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "关联主体的id"
      },
      "pageName": {
        "type": [
          "string",
          "null"
        ],
        "description": "该页的名称"
      },
      "multiAble": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "此页是否能提交多份"
      },
      "required": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "是否必须提交，false表示该页可以删除"
      },
      "sortOrder": {
        "type": [
          "integer",
          "null"
        ],
        "description": "排序号"
      },
      "scoreLimit": {
        "type": [
          "number",
          "null"
        ],
        "description": "得分上限"
      },
      "scoreMin": {
        "type": [
          "number",
          "null"
        ],
        "description": "得分下限（打分表单页汇总）"
      },
      "showType": {
        "type": [
          "integer",
          "null"
        ],
        "description": "展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）"
      },
      "docTemplate": {
        "type": [
          "string",
          "null"
        ]
      },
      "flag": {
        "type": [
          "integer",
          "null"
        ],
        "description": "特殊页标识值，仅项目申报页使用"
      },
      "nodeId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "绑定流程节点"
      },
      "fixed": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "是否固定，固定tab无法删除"
      },
      "createTime": {
        "type": [
          "string",
          "null"
        ],
        "format": "date-time",
        "x-pattern": "yyyy-MM-dd HH:mm:ss",
        "description": "创建时间"
      },
      "updateTime": {
        "type": [
          "string",
          "null"
        ],
        "format": "date-time",
        "x-pattern": "yyyy-MM-dd HH:mm:ss",
        "description": "更新时间"
      },
      "deleted": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "逻辑删除"
      },
      "splitByType": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "是否根据类型分页"
      },
      "refPageId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "关联的上级页id"
      },
      "scoreCategory": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "得分类型"
      },
      "multiLimit": {
        "type": [
          "integer",
          "null"
        ],
        "description": "提交多份数量限制"
      },
      "pageNum": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer"
      },
      "tabName": {
        "type": [
          "string",
          "null"
        ]
      }
    },
    "x-javaType": "com.shy.db.entity.XhyFormPage"
  }
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：非鉴权白名单接口 POST /server/form/getPageByIds，按 pageIds 列表批量查询表单页配置；POST 请求体另经请求体缓存与 JSON 参数合并过滤器处理。服务层构造 ZPExample（id in pageIds 且 deleted=false）后执行 pageMapper.selectByExample 读取 xhy_form_page 返回列表。只读接口，无写库、Feign 与缓存副作用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器接收必填 @RequestParam List<Long> pageIds，调用 formService.getPageByIds(pageIds) 委派服务层。 | /server/form/getPageByIds | 进入服务层处理，控制器无额外业务校验。 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L280-L283` |
| 2 | 无条件（前置校验通过后执行） | 服务层构造 ZPExample(XhyFormPage.class)，条件为 id in pageIds 且 equalTo("deleted", false)，用于批量主键过滤。 | ZPExample, XhyFormPage | 得到 id 集合匹配且未删除的查询条件。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2811-L2812` |
| 3 | 无条件（前置校验通过后执行） | 执行 pageMapper.selectByExample(example) 查询 xhy_form_page，并返回 List<XhyFormPage>。 | xhy_form_page, pageMapper.selectByExample | 返回 HTTP 200 JSON 列表，无匹配时为空列表。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2809-L2814` |

### 5.3 边界条件与异常分支

- 缺少必填参数 pageIds → 返回 HTTP 200，业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- pageIds 元素类型转换失败（非 Long 列表） → 返回 HTTP 200，业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 处理）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- pageIds 中无任何 id 命中 → 返回 HTTP 200 与空列表（无业务异常）。（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2809-L2814`）

### 5.4 静态不可判定 / 待核实项

- pageIds 为空集合时 andIn 生成的 SQL 与返回结果未在切片中体现。
- selectByExample 是否被全局逻辑删除插件或示例生成器改写未在切片中体现。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2813` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.FormServer#getPageByIds(java.util.List)` → `xhy-api/src/main/java/com/shy/server/FormServer.java#L280-L283`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getPageByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2809-L2814`
