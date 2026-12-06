# `GET /admin/questionnaire/questionsWithOptions` — 获取投票题目以及投票项得票数

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ba0534f66fedbbe7` |
| 声明路径模板 | `/admin/questionnaire/questionsWithOptions` |
| 解析后路径 | `/admin/questionnaire/questionsWithOptions` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminQuestionnaireController#getQuestionsWithOptions(java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L465-L481` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：6） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-sh-id` | 服务端从登录令牌主体向标注 @RequestShId 的 Integer 形参注入当前租户 shId，彻底忽略前端传入的 shId 参数；默认 required=true，无租户归属（未登录或平台身份 shId<=0/null）直接返回 426 拒绝。 |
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
| `query` | `questionnaireId` | `java.lang.Integer` | 是 | - | 问卷ID |
| `query` | `sortType` | `java.lang.Integer` | 否 | `1` | 选项排序方式：1按序号 2按投票数 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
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
            ],
            "description": "主键"
          },
          "shId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "商会id"
          },
          "sortOrder": {
            "type": [
              "integer",
              "null"
            ]
          },
          "questionnaireId": {
            "type": [
              "integer",
              "null"
            ],
            "description": "问卷调查id"
          },
          "questionTitle": {
            "type": [
              "string",
              "null"
            ],
            "description": "问题名"
          },
          "questionContent": {
            "type": [
              "string",
              "null"
            ],
            "description": "题目详细内容"
          },
          "thumbImg": {
            "type": [
              "string",
              "null"
            ],
            "description": "题干图片"
          },
          "parentTitle": {
            "type": [
              "string",
              "null"
            ],
            "description": "父级标题"
          },
          "correctOptions": {
            "type": [
              "string",
              "null"
            ],
            "description": "正确答案。指向option表，多个id逗号拼接"
          },
          "analysis": {
            "type": [
              "string",
              "null"
            ]
          },
          "keywords": {
            "type": [
              "string",
              "null"
            ]
          },
          "questionType": {
            "type": [
              "integer",
              "null"
            ],
            "description": "0表示可全选，n表示可以选n个,-2表示输入题"
          },
          "answerNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "答案数量 填空题的空数"
          },
          "minSelectNum": {
            "type": [
              "integer",
              "null"
            ],
            "description": "多选最少选择几个选项"
          },
          "sampleFileUrl": {
            "type": [
              "string",
              "null"
            ]
          },
          "isRequired": {
            "type": [
              "integer",
              "null"
            ],
            "description": "是否必填 0-非必填 1-必填"
          },
          "deleted": {
            "type": [
              "integer",
              "null"
            ],
            "description": "是否软删除1表示删除"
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
          "isProblem": {
            "type": [
              "boolean",
              "null"
            ],
            "description": "题目出的是否有问题 由用户反馈"
          },
          "answerCount": {
            "type": [
              "integer",
              "null"
            ],
            "description": "答题数量"
          },
          "rightCount": {
            "type": [
              "integer",
              "null"
            ],
            "description": "正确数量"
          },
          "questionId": {
            "type": [
              "integer",
              "null"
            ]
          },
          "selectOption": {
            "type": [
              "string",
              "null"
            ]
          },
          "otherOption": {
            "type": [
              "string",
              "null"
            ]
          },
          "score": {
            "type": [
              "number",
              "null"
            ]
          },
          "fullScore": {
            "type": [
              "number",
              "null"
            ]
          },
          "examinationSort": {
            "type": [
              "integer",
              "null"
            ]
          },
          "list": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "id": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "主键"
                },
                "shId": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "商会id"
                },
                "questionId": {
                  "type": [
                    "integer",
                    "null"
                  ],
                  "description": "题目id"
                },
                "jumpQuestion": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "选项跳转题目id"
                },
                "option": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "description": "选项"
                },
                "thumbImg": {
                  "type": [
                    "string",
                    "null"
                  ]
                },
                "contentId": {
                  "type": [
                    "string",
                    "null"
                  ],
                  "x-javaType": "java.lang.Long",
                  "x-jacksonRule": "CustomLongSerializer"
                },
                "contentUrl": {
                  "type": [
        
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端获取投票题目及选项得票数（GET /admin/questionnaire/questionsWithOptions），需管理员 Bearer 令牌、签名校验与租户注入。先校验问卷归属读取 zp_questionnaire，再按 shId/questionnaireId 读取 zp_questionnaire_questions；needOptions 为 true 时读取 zp_questionnaire_options，sortType=1 按序号、否则按得票数倒序；只读，无写库与跨服务调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器注入 shId，调用 assertQuestionnaireTenant(questionnaireId, shId) 校验问卷租户归属。 | AdminQuestionnaireController.getQuestionsWithOptions, QuestionnaireService.assertQuestionnaireTenant | 归属校验通过后继续查询题目与选项。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L473-L477` |
| 2 | 无条件（前置校验通过后执行） | assertQuestionnaireTenant 委托 getQuestionnaireDetail：shId 为空抛 ValidateException，执行 questionnaireMapper.selectByPrimaryKeyWithTenant(id, shId) 读取 zp_questionnaire，查不到抛 ValidateException。 | zp_questionnaire | 命中则通过租户校验；否则返回业务码 447。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L253-L258` |
| 3 | 无条件（前置校验通过后执行） | getQuestionList 构造 shId、questionnaireId、deleted=0 的 Example 并按 sort_order 排序，执行 questionsMapper.selectByExample(example) 查询 zp_questionnaire_questions。 | zp_questionnaire_questions | 得到题目列表 questionsList。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1204-L1207` |
| 4 | 仅在题目列表 questionsList.isEmpty() 成立时触发 | 直接返回空题目列表，不再进入选项装配逻辑。 | zp_questionnaire_questions | 接口返回空列表，业务码 0。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1208-L1210` |
| 5 | 仅在 L1211 if (needOptions) 成立时触发 | 调用 setOptions -> getOptionsByQuestionIds，执行 optionsMapper.selectByExample(example) 读取 zp_questionnaire_options，并按 sortType==1 用 sortOrder、否则按 selectCount 倒序装配到题目。 | zp_questionnaire_options | 题目对象填充排序后的选项及得票数列表。 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1131`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1755-L1758` |
| 6 | 无条件（前置校验通过后执行） | 控制器调用 ResponseUtil.ok(questionList) 返回题目及选项集合。 | ResponseUtil.ok | HTTP 200，业务码 0，body 为题目列表。 | `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L478-L480` |

### 5.3 边界条件与异常分支

- shId 为空（如租户上下文缺失） → 返回 HTTP 200、业务码 447，异常信息“shId不能为空”。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L254`）
- 问卷不存在或不属于当前租户 → 返回 HTTP 200、业务码 447，异常信息“未找到问卷信息！”。（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L258`）
- 缺少必填参数 questionnaireId → 返回 HTTP 200、业务码 443（缺少必填请求参数）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66`）
- 参数类型转换失败（如 sortType 非整数） → 返回 HTTP 200、业务码 445（参数类型转换或绑定失败）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- @RequestShId 上下文注入缺失 → 返回 HTTP 200、业务码 426（上下文注入缺失）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）

### 5.4 静态不可判定 / 待核实项

- sortType 仅 1 有特殊含义，其它取值均按 selectCount 倒序，其他枚举含义 digest 未定义。
- 得票数取自 zp_questionnaire_options 的 selectCount 字段，统计口径未展开。
- 选项按 questionIds IN 批量查询，无缓存或二次过滤逻辑。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_questionnaire_questions` | 无条件 | `questionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1207` |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L256` |
| `read` (SELECT) | `zp_questionnaire_options` | L1211 if (needOptions) | `optionsMapper.selectByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1131` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L253 if (shId == null) | `new ValidateException("shId不能为空")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L254` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L257 if (questionnaire == null) | `new ValidateException("未找到问卷信息！")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L258` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminQuestionnaireController#getQuestionsWithOptions(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminQuestionnaireController.java#L465-L481`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#assertQuestionnaireTenant(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L263-L266`
- `[L1 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getQuestionList(java.lang.Integer,java.lang.Integer,boolean,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1201-L1215`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getQuestionnaireDetail(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L251-L261`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#setOptions(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1746-L1760`（条件：`L1211 if (needOptions)`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getOptionsByQuestionIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1125-L1132`（条件：`L1211 if (needOptions)`）
