# `GET /admin/examination/detail` — 考试详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `34eeeeb6268cece3` |
| 声明路径模板 | `/admin/examination/detail` |
| 解析后路径 | `/admin/examination/detail` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminExaminationController#detail(java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L67-L72` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：11） |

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
| `query` | `id` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `shId` | `tenant.shId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换或校验失败（TypeMismatch/BindException -> GlobeExceptionHandler） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（1 处） |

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
        "type": {
          "type": [
            "integer",
            "null"
          ],
          "description": "考试类型 1 正常考试  2 知识竞赛的考试 3每日答题 4 培训的考试 5 继续教育考试"
        },
        "title": {
          "type": [
            "string",
            "null"
          ]
        },
        "thumbImg": {
          "type": [
            "string",
            "null"
          ],
          "description": "考试配图（列表展示）"
        },
        "description": {
          "type": [
            "string",
            "null"
          ]
        },
        "questionnaireId": {
          "type": [
            "string",
            "null"
          ],
          "description": "正式考试抽题的题库id，多个题库逗号分隔"
        },
        "formalBankMode": {
          "type": [
            "integer",
            "null"
          ],
          "description": "正式考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题"
        },
        "simulationQuestionnaire": {
          "type": [
            "string",
            "null"
          ],
          "description": "模拟考试抽题的题库id，多个题库逗号分隔"
        },
        "simulationBankMode": {
          "type": [
            "integer",
            "null"
          ],
          "description": "模拟考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题"
        },
        "sourceType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "题目来源：0 题库（每位考生考试时随机抽题，默认），1 试卷（固定题目，所有考生一致）"
        },
        "paperId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "正式考试关联的试卷id（source_type=1 时生效）"
        },
        "simulationPaperId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "模拟考试关联的试卷id（source_type=1 时生效）"
        },
        "simulationPaperIds": {
          "type": "array",
          "items": {
            "type": [
              "string",
              "null"
            ],
            "x-javaType": "java.lang.Long",
            "x-jacksonRule": "CustomLongSerializer"
          },
          "description": "模拟考试可选试卷，按配置顺序保存；旧数据为空时沿用单卷配置。"
        },
        "rankRegion": {
          "type": [
            "integer",
            "null"
          ],
          "description": "统计排行区域，类型为每日答题时使用"
        },
        "exerciseId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "练习id"
        },
        "resitEnable": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "是否允许补考"
        },
        "fullCredit": {
          "type": [
            "integer",
            "null"
          ]
        },
        "passCredit": {
          "type": [
            "integer",
            "null"
          ]
        },
        "simulationLimit": {
          "type": [
            "integer",
            "null"
          ],
          "description": "模拟考试限制"
        },
        "formalLimit": {
          "type": [
            "integer",
            "null"
          ],
          "description": "正式考试限制"
        },
        "timeLimit": {
          "type": [
            "integer",
            "null"
          ],
          "description": "考试限时，分钟"
        },
        "preventLeave": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "防切屏，默认关闭。开启后正式考试切屏或接听电话将自动交卷"
        },
        "signConfirm": {
          "type": [
            "boolean",
            "null"
          ],
          "description": "正式考试成绩是否需要考生签名确认"
        },
        "bitSwitch": {
          "type": [
            "integer",
            "null"
          ],
          "description": "考试开关 低1位模拟考 低2位正式考"
        },
        "deployType": {
          "type": [
            "integer",
            "null"
          ],
          "description": "正式考试结果发布方式:-1: 永不发布0: 考完立即发布1: 考试时间为空 或者考试结束后发布"
        },
        "deployAnswer": {
          "type": [
            "integer",
            "null"
          ],
          "description": "是否公布答案"
        },
        "createTime": {
          "type": [
            "string",
            "null"
          ],
          "format": "date-time",
          "x-pattern": "yyyy-MM-dd HH:mm:ss"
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
        "publishStatus": {
          "type": [
            "boolean",
            "null"
          ]
        },
        "categoryId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer",
          "description": "分类id，关联classification表"
        },
        "examDelete": {
          "type": [

... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

*(当前为静态确定性行为骨架；可通过 `prepare_llm_slices.py` + `wf_narrate_behaviors.py` 补充自然语言条件行为说明)*

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectByPrimaryKeyWithTenant(id,shId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3265` |
| `read` (SELECT) | `zp_examination_setting` | 无条件 | `examinationSettingMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L274` |
| `read` (SELECT) | `xhy_exercise` | L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) | `exerciseMapper.selectByPrimaryKey(exerciseId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L100` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(examination == null,"考试不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3266` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminExaminationController#detail(java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminExaminationController.java#L67-L72`
- `[L1 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L3262-L3275`
- `[L2 service]` `com.shy.db.service.impl.ExerciseServiceImpl#setExerciseInfo(com.shy.common.itfc.ExerciseEnable)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L114-L123`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getExaminationSetting(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L270-L275`
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#getExerciseId()` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L12-L12`
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#getExercise(java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L98-L101`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setOpenExercise(java.lang.Boolean)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L24-L24`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseQuestionnaire(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L20-L20`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExerciseSourceType(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L33-L34`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 other]` `com.shy.common.itfc.ExerciseEnable#setExercisePaperIds(java.util.List)` → `xhy-common/src/main/java/com/shy/common/itfc/ExerciseEnable.java#L43-L44`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.ExerciseServiceImpl#parsePaperIds(java.lang.String)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExerciseServiceImpl.java#L321-L326`（条件：`L116 if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0)`）
