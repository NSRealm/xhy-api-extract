# `GET /server/form/getConditions` — getConditions

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0bcd7d9e2a4ebafd` |
| 声明路径模板 | `/server/form/getConditions` |
| 解析后路径 | `/server/form/getConditions` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.FormServer#getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)` |
| 声明返回类型 | `java.util.List<com.shy.common.bo.FieldSearchConditionBo>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L258-L261` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：9） |
| 内部 Feign 调用方 | `FormClient.getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)` |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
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
| `query` | `shId` | `java.lang.Integer` | 是 | - |  |
| `query` | `subjectId` | `java.lang.Long` | 是 | - |  |
| `query` | `subjectType` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `-` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

**主返回体线格式（JSON Schema）**：
```json
{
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
      "shId": {
        "type": [
          "integer",
          "null"
        ]
      },
      "subjectId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "证书id/信息查询id"
      },
      "subjectType": {
        "type": [
          "integer",
          "null"
        ],
        "description": "1 证书 / 2 信息查询"
      },
      "fieldId": {
        "type": [
          "string",
          "null"
        ],
        "x-javaType": "java.lang.Long",
        "x-jacksonRule": "CustomLongSerializer",
        "description": "检索字段的id"
      },
      "searchType": {
        "type": [
          "integer",
          "null"
        ],
        "description": "检索方式 0 模糊 1 精准"
      },
      "required": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "是否必填"
      },
      "sortOrder": {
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
      "deleted": {
        "type": [
          "boolean",
          "null"
        ]
      },
      "fieldName": {
        "type": [
          "string",
          "null"
        ]
      },
      "fieldProperty": {
        "type": [
          "string",
          "null"
        ]
      },
      "paramType": {
        "type": [
          "string",
          "null"
        ]
      },
      "options": {
        "type": "array",
        "items": {
          "type": "object",
          "properties": {
            "id": {
              "type": [
                "integer",
                "null"
              ],
              "description": "选项id"
            },
            "t": {
              "type": [
                "string",
                "null"
              ],
              "description": "选项文字 label"
            },
            "j": {
              "type": [
                "string",
                "null"
              ],
              "description": "跳题的字段id jump"
            },
            "i": {
              "type": [
                "integer",
                "null"
              ],
              "description": "选项是否带输入框 input"
            },
            "p": {
              "type": [
                "string",
                "null"
              ],
              "description": "选项是输入框提示语 placeholder"
            },
            "v": {
              "type": [
                "number",
                "null"
              ],
              "description": "选项对应分值 value"
            },
            "c": {
              "type": [
                "integer",
                "null"
              ],
              "description": "选项计数器 counter"
            },
            "f": {
              "type": [
                "number",
                "null"
              ],
              "description": "选项对应金额 fee"
            },
            "d": {
              "type": [
                "boolean",
                "null"
              ],
              "description": "选项是否禁用 disabled"
            },
            "page": {
              "type": [
                "integer",
                "null"
              ],
              "description": "证书使用，选项对应的模版页"
            },
            "children": {
              "type": "array",
              "items": {
                "type": [
                  "object",
                  "null"
                ],
                "x-ref": "com.shy.common.entity.FormOption"
              }
            },
            "level": {
              "type": [
                "string",
                "null"
              ]
            },
            "optionId": {
              "type": [
                "integer",
                "null"
              ]
            }
          },
          "x-javaType": "com.shy.common.entity.SearchFieldOption"
        }
      },
      "formParamLimit": {
        "type": "object",
        "properties": {
          "openWatermark": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "图片上传字段水印配置"
          },
          "watermark": {
            "type": [
              "string",
              "null"
            ]
          },
          "watermarkType": {
            "type": [
              "string",
              "null"
            ]
          },
          "alloweUploadFileType": {
            "type": [
              "string",
              "null"
            ],
            "description": "文件上传格式"
          },
          "fileSize": {
            "type": [
              "number",
              "null"
            ],
            "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
          },
          "minFileSize": {
            "type": [
              "number",
              "null"
            ],
            "description": "文件大小 图片 10-50M 文件 50-200M 视频 200-1000M"
          },
          "fileNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "文件数量 0-9"
          },
          "numberType": {
            "type": [
              "string",
              "null"
            ],
            "description": "输入数字类型"
          },
          "imgScale": {
            "type": [
              "string",
              "null"
            ],
            "description": "图片上传比例限制"
          },
          "imgSource": {
            "type": [
              "string",
              "null"
            ],
            "description": "图片上传来源"
      
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开 GET 接口（安全链白名单，完全跳过认证与主体校验），按 shId、subjectId、subjectType 查询列表的字段搜索条件。先由 searchConditionMapper.getConditionsWithFieldName 连表读 xhy_field_search_condition 与 xhy_form_field 映射为 BO，再按 subjectType 经策略 Context 分发到具体 handler；证书分类分支读 zp_cert 与 xhy_form_field 求字段交集并回填字段名与类型。无写库、无跨服务 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 getConditions 绑定必填查询参数 shId、subjectId、subjectType，调用 fieldSearchService.getConditions(shId, subjectId, subjectType) | FormServer#getConditions, getConditions | 进入搜索条件查询流程 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L258-L261` |
| 2 | 无条件（前置校验通过后执行） | searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) 连表查询 xhy_field_search_condition 与 xhy_form_field（XML 中带动态 if 条件），再映射为 FieldSearchConditionBo 列表 | xhy_field_search_condition, xhy_form_field, getConditionsWithFieldName | 得到带字段名的基础搜索条件列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-L38` |
| 3 | 无条件（前置校验通过后执行） | SearchFieldGetHandlerContext.getConditions 按 subjectType 取 SubjectEnum 并从 handlerMap 取处理器；subjectEnum 未注册时抛 BizException("不支持该列表类型") | SearchFieldGetHandlerContext, handlerMap, SubjectEnum | 命中处理器继续处理，未命中抛业务异常 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67` |
| 4 | 仅在 subjectType 命中 PractitionerSearchFieldGetHandler 注册的枚举时触发 | PractitionerSearchFieldGetHandler.getConditions 不做字段改写，原样返回条件列表 | PractitionerSearchFieldGetHandler, getConditions | 返回基础搜索条件列表 | `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/handler/searchField/PractitionerSearchFieldGetHandler.java#L30-L33` |
| 5 | 仅在 subjectType 命中证书分类 handler 时触发 | certMapper.selectByExample(certExample) 读 zp_cert（shId、classificationId、deleted=0）取分类下证书模板；为空时抛 ValidateException | zp_cert, certMapper.selectByExample(certExample) | 得到分类下证书；为空返回 HTTP 200、业务码 447（该分类下没有证书） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L922-L932` |
| 6 | 仅在 subjectType 命中证书分类 handler 时触发 | CertServiceImpl.getIntersectionFieldMap 经 formService.getFieldsByFormIds 执行 fieldMapper.selectByExample(example) 读 xhy_form_field（formId 集合、deleted=0、onShow=1，按 page_id,sort_order） | xhy_form_field, getFieldsByFormIds, getIntersectionFieldMap | 得到各证书模板的表单字段 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L168-L171` |
| 7 | 仅在 subjectType 命中证书分类 handler 时触发 | 按 formId 分组求字段属性交集，用 StaticFieldPool 映射字段属性并回填 fieldName、paramType，过滤无交集字段后返回条件列表 | CertTemplateServiceImpl#getIntersectionFieldMap, CertClassificationSearchFieldGetHandler | 返回补齐证书字段名与类型的搜索条件列表（HTTP 200 JSON） | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L421-L436`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/handler/searchField/CertClassificationSearchFieldGetHandler.java#L35-L48` |

### 5.3 边界条件与异常分支

- subjectType 未在 handlerMap 注册（不支持的列表类型） → 抛 BizException("不支持该列表类型")，由 GlobeExceptionHandler 返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L62-L63`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- 证书分类 handler 分支下该分类没有证书 → AssertUtils.error 抛 ValidateException("该分类下没有证书,请先前往模板编辑中设置！")，返回 HTTP 200、业务码 447（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929`）
- 缺少必填查询参数 shId、subjectId 或 subjectType → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 统一包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- 参数类型转换失败（shId/subjectType 非整数或 subjectId 非数字） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 统一包装）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- handlerMap 的具体注册枚举与 key 映射由各模块实现类注入，切片未展开
- 字段交集结果依赖证书模板配置（certs.formId），不同协会配置不同
- subjectId 在非证书类 handler 中的语义（人员/分类 ID）未在切片中展开

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_field_search_condition` | 无条件 | `searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(certExample)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L928` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L62 if (!handlerMap.containsKey(subjectEnum)) | `new BizException("不支持该列表类型")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(certs.isEmpty(),"该分类下没有证书,请先前往模板编辑中设置！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.FormServer#getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/server/FormServer.java#L258-L261`
- `[L1 service]` `com.shy.db.service.impl.FieldSearchServiceImpl#getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48`
- `[L2 component]` `com.shy.db.context.SearchFieldGetHandlerContext#getConditions(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67`
- `[L3 component]` `com.shy.db.handler.searchField.PractitionerSearchFieldGetHandler#getConditions(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/handler/searchField/PractitionerSearchFieldGetHandler.java#L30-L33`
- `[L3 component]` `com.shy.db.handler.searchField.CertClassificationSearchFieldGetHandler#getConditions(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/handler/searchField/CertClassificationSearchFieldGetHandler.java#L35-L48`
- `[L4 service]` `com.shy.db.service.impl.CertServiceImpl#getIntersectionFieldMap(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L168-L171`
- `[L5 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getIntersectionFieldMap(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L421-L436`
- `[L6 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getClassificationFields(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L922-L932`
- `[L7 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`
