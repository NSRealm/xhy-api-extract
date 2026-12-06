# `GET /mina/wx/worksCommission/questionnaireDetail` — 投稿详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `0af6baf73aa9d1dd` |
| 声明路径模板 | `/${minaCp.name}/wx/worksCommission/questionnaireDetail` |
| 解析后路径 | `/mina/wx/worksCommission/questionnaireDetail` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxWorksCommissionController#questionnaireDetail(java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java#L43-L48` |
| 行为复杂度 | `BRANCHED`（调用闭包方法数：5） |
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
| `query` | `questionnaireId` | `java.lang.Integer` | 是 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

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
        "formId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "title": {
          "type": [
            "string",
            "null"
          ],
          "description": "问卷调查主题"
        },
        "thumbImg": {
          "type": [
            "string",
            "null"
          ]
        },
        "note": {
          "type": [
            "string",
            "null"
          ],
          "description": "此次调查的备注"
        },
        "publishTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss",
          "description": "发布时间，或上线时间"
        },
        "startTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "endTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
        },
        "partakeNum": {
          "type": [
            "integer",
            "null"
          ]
        },
        "partakeType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "partakeRole": {
          "type": [
            "integer",
            "null"
          ],
          "description": "参与人员 0授权 所有人 1 仅限会员  3 用户完善信"
        },
        "voteCount": {
          "type": [
            "integer",
            "null"
          ],
          "description": "投票次数"
        },
        "commitLimit": {
          "type": [
            "integer",
            "null"
          ],
          "description": "提交次数限制 -1不限制"
        },
        "publishStatus": {
          "type": [
            "integer",
            "null"
          ],
          "description": "发布的状态 0 下线 1上线 2 私密"
        },
        "showType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "1-每题单独展示，2-一页展示所有题目"
        },
        "type": {
          "type": [
            "integer",
            "null"
          ]
        },
        "pointQuestionnaire": {
          "type": [
            "number",
            "null"
          ],
          "description": "问卷投票获取活跃度积分"
        },
        "cover": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否覆盖之前的提交记录"
        },
        "allowModify": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否允许修改/删除已提交记录，默认允许"
        },
        "allowVoteOne": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "多个投票次数时限制投票选项 1: 不能投给同一个选项 0: 不限制"
        },
        "showVoteNum": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "投票是否显示得票数 1：显示， 2： 隐藏"
        },
        "pageShowStyle": {
          "type": [
            "integer",
            "null"
          ],
          "description": "多页显示样式1 分页显示2 分栏目显示"
        },
        "backgroundImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "背景图片"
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
          ],
          "description": "是否软删除1表示删除"
        },
        "introduction": {
          "type": [
            "string",
            "null"
          ],
          "description": "序言,用于小程序端显示"
        },
        "conclusion": {
          "type": [
            "string",
            "null"
          ],
          "description": "结语"
        },
        "announcement": {
          "type": [
            "string",
            "null"
          ],
          "description": "提交后通告，富文本内容，提交后弹窗展示"
        },
        "hideUserInfo": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否匿名"
        },
        "membersOnly": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否仅限会员参加 1:是 0:不限制"
        },
        "pointRuleId": {
          "type": [
            "integer",
            "null"
          ]
        },
        "commitCount": {
          "type": [
            "integer",
            "null"
          ]
        }
      },
      "x-javaType": "com.shy.db.entity.TkQuestionnaire"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：投稿详情接口 GET /mina/wx/worksCommission/questionnaireDetail：/mina/** 会员端匿名准入，叠加 Bearer/旧令牌会话、请求签名校验与空白参数转 null 解析。按 questionnaireId 主键读取 zp_questionnaire，逐层校验未删除、已发布、未结束（type=6 投稿放开结束时间与二次下线校验），并在 commitLimit>0 时统计 xhy_works_commission 提交数回填 commitCount 后返回；全程只读。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器前完成参数绑定） | 接收必填查询参数 questionnaireId(Integer)，调用 worksCommissionService.questionnaireDetail(questionnaireId) | HTTP GET /mina/wx/worksCommission/questionnaireDetail | 参数合法则进入业务层；缺失返回业务码 443，类型错误返回 445 | `xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java#L43-L46` |
| 2 | 无条件（前置校验通过后执行） | questionnaireService.getById 调用 questionnaireMapper.selectByPrimaryKey(id) 读取 zp_questionnaire | zp_questionnaire | 得到 TkQuestionnaire，可能为 null 并在下一步校验 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2524` |
| 3 | 无条件（前置校验通过后执行） | 校验问卷：结果为 null 或 deleted 或 publishStatus==0 时抛出 ValidateException("已下线!")，否则继续调用 checkQuestionnaire | 异常响应 | 校验失败返回 HTTP 200、业务码 447；通过则进入二次校验 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2525-L2528` |
| 4 | 无条件（前置校验通过后执行） | checkQuestionnaire 按 type 设定 typeName；null/deleted 抛 447；type!=6 时结束时间过期抛“已结束”、未发布抛“已下线”；type=6 提前返回 | 异常响应 | 非法问卷返回 HTTP 200、业务码 447；type=6 投稿问卷在此跳过结束时间校验 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1921-L1951` |
| 5 | 仅在 L457 if (questionnaire.getCommitLimit() > 0) 时触发 | getCommitCount 调用 worksCommissionMapper.selectCountByExample 统计 xhy_works_commission 中该问卷未删除投稿数，并 setCommitCount | xhy_works_commission | commitCount 被回填为已提交作品数 | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L320`, `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L457-L460` |
| 6 | 无条件（前置校验通过后执行） | ResponseUtil.ok(questionnaire) 返回问卷对象 | HTTP 200 | 返回 HTTP 200、业务码 0，data 为问卷详情（commitLimit>0 时含 commitCount） | `xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java#L46-L47`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7-L20` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 questionnaireId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- questionnaireId 类型转换失败或传入空白串 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 问卷不存在、已删除或 publishStatus==0 → 返回 HTTP 200、业务码 447，消息“已下线!”（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2525-L2526`）
- checkQuestionnaire 中 questionnaire 为 null，或 type 为 6/0/4 时 deleted 为真 → 返回 HTTP 200、业务码 447，消息“该{typeName}不存在”（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1923-L1937`）
- type 非 6（投稿）且 endTime 早于当前时间 → 返回 HTTP 200、业务码 447，消息“该{typeName}已结束”（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1945-L1946`）
- type 非 6（投稿）且 publishStatus==0 → 返回 HTTP 200、业务码 447，消息“该{typeName}已下线”（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1948-L1949`）
- 问卷 type 为 6（投稿作品） → checkQuestionnaire 提前返回，放开结束时间与二次下线校验，仅保留 deleted 校验；接口返回业务码 0（`xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1940-L1943`）

### 5.4 静态不可判定 / 待核实项

- checkQuestionnaire 对 type 非 0/4/6 的问卷直接返回，其未校验的具体业务含义未静态确认。
- commitLimit 为空或 0 时 commitCount 不回填，前端展示口径未确认。
- checkQuestionnaire 中 typeName 占位符消息的最终渲染依赖 Hutool 模板处理。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_questionnaire` | 无条件 | `questionnaireMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2524` |
| `read` (SELECT) | `xhy_works_commission` | L457 if (questionnaire.getCommitLimit() > 0) | `worksCommissionMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L320` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L2525 if (questionnaire == null \|\| questionnaire.getDeleted() \|\| questionnaire.getPublishStatus() == 0) | `new ValidateException("已下线!")` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2526` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1923 if (questionnaire == null) | `new ValidateException("该{}不存在",typeName)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1924` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1936 if (questionnaire.getDeleted()) | `new ValidateException("该{}不存在",typeName)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1937` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1945 if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) | `new ValidateException("该{}已结束",typeName)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1946` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1948 if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) | `new ValidateException("该{}已下线",typeName)` | `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1949` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxWorksCommissionController#questionnaireDetail(java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxWorksCommissionController.java#L43-L48`
- `[L1 service]` `com.shy.db.service.impl.WorksCommissionServiceImpl#questionnaireDetail(java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L454-L462`
- `[L2 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L2522-L2530`
- `[L2 service]` `com.shy.db.service.impl.WorksCommissionServiceImpl#getCommitCount(java.lang.Integer)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/WorksCommissionServiceImpl.java#L317-L321`（条件：`L457 if (questionnaire.getCommitLimit() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.QuestionnaireServiceImpl#checkQuestionnaire(com.shy.db.entity.TkQuestionnaire)` → `xhy-biz/xhy-biz-questionnaire/src/main/java/com/shy/db/service/impl/QuestionnaireServiceImpl.java#L1921-L1951`
