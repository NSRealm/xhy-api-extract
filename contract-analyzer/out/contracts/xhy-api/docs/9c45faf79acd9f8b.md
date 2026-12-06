# `GET /server/form/findByRecordId` — findByRecordId

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `9c45faf79acd9f8b` |
| 声明路径模板 | `/server/form/findByRecordId` |
| 解析后路径 | `/server/form/findByRecordId` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.server.FormServer#findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` |
| 声明返回类型 | `java.util.List<com.shy.common.bo.FormPageBo>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/server/FormServer.java#L143-L146` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：24） |
| 内部 Feign 调用方 | `FormClient.findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` |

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
| `query` | `formId` | `java.lang.Long` | 是 | - |  |
| `query` | `recordId` | `java.lang.Long` | 否 | - |  |
| `query` | `onlyShow` | `java.lang.Boolean` | 是 | - |  |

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
            }
          },
          "x-javaType": "com.shy.common.bo.PageFieldBo"
        },
        "description": "tab页答案数据没有答案时返回字段数据"
      },
      "fixed": {
        "type": [
          "boolean",
          "null"
        ],
        "description": "是否固定，固定tab无法删除"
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
      "score": {
        "type": "number"
      },
      "multiLimit": {
        "type": [
          "integer",
          "null"
        ],
        "des
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：接口 GET /server/form/findByRecordId 由 FormServer 暴露，命中 SecurityConfig 安全链白名单（public_ignore_path），完全跳过认证与主体校验；必填 shId、formId、onlyShow 与可缺省 recordId 经查询参数绑定。业务为只读组装：先读 xhy_global_form_config 判断是否联络人表单（contactForm==formId），是则走 getBizFormAnswers 读取 xhy_form_page/xhy_form_field/xhy_form_answer 及资料池答案，否则走 getPagesWithAnswer 读取页面、答案与字段定义，逐页组装 FormPageBo 返回；无写库、无 Feign、无事务。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器后执行） | 控制器 findByRecordId 接收 @RequestParam shId、formId、@RequestParam onlyShow 与未加注解的 Long recordId（可缺省为 null），调用 formService.getPagesWithAnswer(shId, formId, recordId, onlyShow) | FormServer#findByRecordId, formService.getPagesWithAnswer | 进入页面答案组装业务，返回 List<FormPageBo> | `xhy-api/src/main/java/com/shy/server/FormServer.java#L144-L145` |
| 2 | 无条件（前置校验通过后执行） | getGlobalFormConfig(shId) 转 FormQueryService 后执行 formConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_form_config | xhy_global_form_config | 得到 contactForm、companyMemberForm、资料池 formId 等全局配置 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1606`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 3 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 成立时触发 | 构造 BizFormRecordIdComposite（formId=formConfig.getCompanyMemberForm()、contactIds=singletonList(recordId)、pageFlag=CONTACT_FIELD_FORM）并调用 getBizFormAnswers(composite) | BizFormRecordIdComposite, getBizFormAnswers | 联络人表单兼容分支接管后续组装，不再走普通 getPagesWithAnswer 5 参逻辑 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1607-L1614` |
| 4 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 成立时触发 | getBizFormAnswers 先 AssertUtils.error(composite.getFormId() == null, "表单id不能为空！") 校验，再 getPageList 经 pageMapper.selectByExample 读取 xhy_form_page（deleted=0，sort_order 排序） | xhy_form_page | formId 为 null 抛 ValidateException（447）；否则取得页面列表 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227-L5229`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| 5 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 成立时触发 | getFields 经 fieldMapper.selectByExample 读取 xhy_form_field 并按 pageId 分组；getAnsByRecordId 经 answerMapper.selectByExample 读取 xhy_form_answer（使用 formConfig.subjectPoolForm 兼容字段池）并按 pageId 分组 | xhy_form_field, xhy_form_answer | 得到 pageId→字段、pageId→答案两个映射 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5230-L5232`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| 6 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 成立时触发 | pageList 按 pageFlag 过滤后逐页 buildPageFieldAnswer：ansMap 命中则转 PageFieldBo；个人/企业/会员/联系人字段页从资料池取数；其余页面 getPageFields 仅返回字段定义 | FormPageBo, buildPageFieldAnswer | 每页构造一个 FormPageBo 并填充 pageFieldAnswers | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5233-L5236`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5313-L5317` |
| 7 | 仅在 L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) 成立时触发 | 个人字段表单页调用 getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), composite.getUserId())，经 answerMapper.selectByExampleLimitOne 读取 xhy_form_answer 后 buildPageFields 组装并回填 recordId | xhy_form_answer, xhy_global_form_config | 命中资料池答案则填充个人字段答案，未命中时仍生成单条 PageFieldBo | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5279-L5284`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| 8 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 不成立时触发（普通表单分支） | 调用 getPagesWithAnswer 5 参：getPageListWithDefault 经 pageMapper.selectByExample 读 xhy_form_page（为空则构造默认页 id=0、flag=-1、pageName=表单信息）；getAnsByRecordId 读 xhy_form_answer（recordId 为 null 直接返回空 Map）；dealPageFieldMap → getFields → fieldMapper.selectByExample 读 xhy_form_field 并按 pageId 分组 | xhy_form_page, xhy_form_answer, xhy_form_field | 得到页面列表与答案/字段映射，进入逐页组装 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1631`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1668-L1681` |
| 9 | 仅在 L1607 if (Objects.equals(formConfig.getContactForm(),formId)) 不成立时触发（普通表单分支） | pageList 逐页 BeanUtils.copyProperties 到 FormPageBo 后调用 setPageField(pageBo, ansMap, pageFieldMap) 填充页面字段答案，返回 List<FormPageBo> | FormPageBo, setPageField | HTTP 200 JSON，返回按页组织的字段与答案 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1627-L1632`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2740-L2750` |

### 5.2 副作用汇总

- **redis** `Constants.FIELD_OPTION_COUNT`：getFields/getFormAllFields 链路 fillOptionCounter 只读 redis 选项计数，按 fieldId:optionId 回填 option.c（异常静默吞掉）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L44-L53`）

### 5.3 边界条件与异常分支

- 缺少必填请求参数 shId、formId 或 onlyShow → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId、formId、recordId 或 onlyShow 类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException -> GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- contactForm==formId 且 formConfig.getCompanyMemberForm() 为 null（composite.formId 为 null） → 抛出 ValidateException，返回 HTTP 200、业务码 447，消息『表单id不能为空！』（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L77-L84`）
- recordId 缺省（null） → getAnsByRecordId 直接返回空 Map，页面只含字段定义，接口返回 HTTP 200（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1215-L1217`）
- 普通分支下该表单无页面配置（pageList 为空） → 构造默认页（id=0、flag=-1、pageName=表单信息、sortOrder=1）参与组装，接口返回 HTTP 200（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1670-L1680`）
- 联络人字段页 contactIds 为空导致 fieldAnswerBos 为空 → 使用 getPageFields(fields) 生成仅含字段定义的空答案，接口返回 HTTP 200（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5307-L5310`）

### 5.4 静态不可判定 / 待核实项

- 切片截断：setPageField、buildPageFields、getAnsByRecordIds、getPageFields、getFormAllFields 等实现未展示，答案与字段合并细节无法静态确认
- dealPageFieldMap 的 isApply 分支在本路由恒为 false（4 参 getPagesWithAnswer 传 false），xhy_apply_field 读取不会触发
- page.getFlag() 为 null 且该页无已存答案时，buildPageFieldAnswer 中 page.getFlag().equals(...) 可能抛 NullPointerException
- 资料池 formId 来自 xhy_global_form_config，配置缺失时 subjectPoolForm/getUserPool 等取值行为未展示

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_page` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_form_answer` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_apply_field` | L1654 if (isApply) | `applyFieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2236` |
| `read` (SELECT) | `xhy_form_field` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_answer` | L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1607 if (Objects.equals(formConfig.getContactForm(),formId)) | `AssertUtils.error(composite.getFormId() == null,"表单id不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5227` |

- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.server.FormServer#findByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` → `xhy-api/src/main/java/com/shy/server/FormServer.java#L143-L146`
- `[L1 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1603-L1617`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getBizFormAnswers(com.shy.common.bo.BizFormRecordIdComposite)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5224-L5238`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPagesWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1619-L1633`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFieldAnswer(java.lang.Integer,com.shy.common.bo.BizFormRecordIdComposite,com.shy.db.entity.XhyFormPage,java.util.Map,java.util.List,com.shy.db.entity.XhyGlobalFormConfig)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5251-L5320`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getPageListWithDefault(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1668-L1682`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealPageFieldMap(java.lang.Integer,java.lang.Long,boolean,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1652-L1665`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#setPageField(com.shy.common.bo.FormPageBo,java.util.Map,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2740-L2750`
- `[L4 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L75-L79`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1430-L1434`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#buildPageFields(com.shy.db.entity.XhyFormAnswer,java.util.List,int,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5322-L5349`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordIds(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L6203-L6226`（条件：`L5297 if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFields(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5351-L5358`（条件：`L5307 if (fieldAnswerBos.isEmpty())`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getApplyFields(java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2232-L2237`（条件：`L1654 if (isApply)`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L81-L98`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L5 component]` `com.shy.db.service.support.FormFieldReadSupport#fillOptionCounter(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L41-L56`（条件：`L1607 if (Objects.equals(formConfig.getContactForm(),formId))`）
- `[L5 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getAnsByRecordIdLimitOne(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L41-L57`（条件：`L5279 if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()))`）
- `[L6 other]` `com.shy.common.util.RedisUtil#get(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L134-L146`（条件：`L47 if (e.getCounterEnable() && e.getOption() != null)`）
