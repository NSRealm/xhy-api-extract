# `GET /mms/form/subFormAnswers` — 获取子表单答案

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `4ca07aacc4c04fcf` |
| 声明路径模板 | `/mms/form/subFormAnswers` |
| 解析后路径 | `/mms/form/subFormAnswers` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.mms.controller.MmsFormController#getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L88-L93` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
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
| `query` | `formIds` | `java.util.List<java.lang.Long>` | 是 | - |  |
| `query` | `recordId` | `java.lang.Long` | 否 | - |  |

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
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer",
            "description": "入参时为pageId出参时为answerId"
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
          "flag": {
            "type": [
              "integer",
              "null"
            ],
            "description": "项目申报用 tab类型，对应SubjectEnum枚举"
          },
          "pageName": {
            "type": [
              "string",
              "null"
            ],
            "description": "该页的tab名称"
          },
          "multiAble": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "此表单 tab页 是否能提交多份"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ],
            "description": "排序号"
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
          "recordId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "docTemplate": {
            "type": [
              "string",
              "null"
            ]
          },
          "required": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "此页是否必须提交"
          },
          "scoreLimit": {
            "type": [
              "number",
              "null"
            ]
          },
          "scoreMin": {
            "type": [
              "number",
              "null"
            ],
            "description": "页得分下限（打分表单）"
          },
          "nodeId": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "showType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个（i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）"
          },
          "pageFieldAnswers": {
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
                  "description": "answerId"
                },
                "pageId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "shId": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "userId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "formId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer",
                  "description": "配置关联主体的id，可能为活动、新闻、培训"
                },
                "recordId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "idx": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "sortOrder": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "flag": {
                  "type": [
                    "integer",
                    "null"
                  ]
                },
                "pageName": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "fields": {
                  "type": "array",
                  "items": {
                    "type": [
                      "object",
                      "null"
                    ],
                    "x-ref": "com.shy.common.bo.FormFieldBo"
                  }
  
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：获取子表单答案（GET /mms/form/subFormAnswers），该路径在 SecurityConfig 安全链白名单中完全跳过认证与主体校验，仅受请求签名拦截器与非 String 空白串转 null 解析器影响。查询参数 shId、formIds 必填、recordId 可选；formIds 为空直接返回空列表，recordId 非空时按 shId+recordId+formIds 查询 xhy_form_answer，再按 formIds 查询 xhy_form_field 字段定义，按字段结构把答案组装为 FormPageBo 列表返回；全程只读，无写库、无事务、无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 以 @RequestParam 绑定 shId、formIds（必填）与 recordId（可选），非 String 空白串经参数解析器转 null | shId, formIds, recordId | 参数绑定完成后进入服务方法 getSubFormAnswers(shId, formIds, recordId, true) | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L88-L93`, `xhy-common/src/main/java/com/shy/common/config/CustomerBeanPostProcessor.java#L44-L54` |
| 2 | 仅在 L6666 if (formIds.isEmpty()) 成立时触发 | 直接返回 Collections.emptyList()，不再查询答案与字段定义 | formIds | HTTP 200、业务码 0，返回空数组 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6666-L6668` |
| 3 | 仅在 L6670 if (recordId == null) 成立时触发 | 把 answers 置为 Collections.emptyList()，不查询 xhy_form_answer | xhy_form_answer | 后续仅按字段定义返回空答案页 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6670-L6671` |
| 4 | 仅在 L6670 else !(recordId == null) 时触发 | getAnswerByFormIds 执行 answerMapper.selectByExample(example) 查询 xhy_form_answer（shId+recordId+formId in+deleted=0，按 idx asc,id asc 排序） | xhy_form_answer | 得到该记录下指定子表单的答案行 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6699-L6703` |
| 5 | 无条件（前置校验通过后执行） | getFieldsByFormIds 执行 fieldMapper.selectByExample(example) 查询 xhy_form_field（deleted=0、formId in、onlyShow 为 true 时 onShow=1、shId 非空时过滤，按 page_id,sort_order 排序） | xhy_form_field | 得到参与展示的子表单字段定义 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6675` |
| 6 | 无条件（前置校验通过后执行） | answers.trans2Answers 按字段定义转换答案结构，并把答案与字段分别按 formId 分组 | answers, fieldMap | 得到按 formId 归档的答案列表与字段列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6676-L6678` |
| 7 | 无条件（前置校验通过后执行） | 逐个 formId 组装 FormPageBo：无答案时 FormAnswerUtils.transField2Page 由字段定义生成页面，有答案时填充 pageFieldAnswers，null 页面被过滤 | FormPageBo | 得到按请求 formIds 顺序排列的页面与答案列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6680-L6692`, `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L116-L122` |
| 8 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok(pages)，响应体为子表单页面与答案列表 | pages | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L91-L92`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId 或 formIds → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 查询参数类型转换失败（如 formIds 非数字、recordId 非 Long） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- formIds 为空列表 → HTTP 200、业务码 0，直接返回空数组且不查库（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6666-L6668`）
- recordId 未传或为空 → HTTP 200、业务码 0，不查 xhy_form_answer，仅按字段定义生成空页面（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6670-L6671`）

### 5.4 静态不可判定 / 待核实项

- onlyShow 固定传 true，故字段查询强制 onShow=1，非展示字段不会返回
- answers.trans2Answers 与 FormAnswerUtils.buildIdx 的转换细节未在切片中展开
- 子表单答案按 idx asc,id asc 排序，历史数据序号为空或重复的行顺序未静态确认
- 该方法在控制器被声明为查询参数 recordId 可不传，未传时答案恒为空列表

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_form_answer` | L6670 else !(recordId == null) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6704` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsFormController#getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsFormController.java#L88-L93`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getSubFormAnswers(java.lang.Integer,java.util.List,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6664-L6693`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getAnswerByFormIds(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6695-L6705`（条件：`L6670 else !(recordId == null)`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`
- `[L2 other]` `com.shy.common.util.FormAnswerUtils#transField2Page(java.lang.Long,java.util.List)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L90-L98`（条件：`L6684 if (list == null)`）
- `[L3 other]` `com.shy.common.util.FormAnswerUtils#buildPage(java.util.Map.Entry,java.lang.Long)` → `xhy-common/src/main/java/com/shy/common/util/FormAnswerUtils.java#L116-L122`（条件：`L6684 if (list == null)`）
