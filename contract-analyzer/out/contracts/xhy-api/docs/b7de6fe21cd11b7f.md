# `GET /mina/wx/examination/list` — list

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `b7de6fe21cd11b7f` |
| 声明路径模板 | `/${minaCp.name}/wx/examination/list` |
| 解析后路径 | `/mina/wx/examination/list` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxExaminationController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L48-L52` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：7） |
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
| `query` | `page` | `java.lang.Integer` | 是 | - |  |
| `query` | `size` | `java.lang.Integer` | 是 | - |  |
| `query` | `categoryId` | `java.lang.Long` | 否 | - |  |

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
          "del
... (schema 已截断，完整结构见同名 JSON)
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：微信小程序考试列表接口，GET /mina/wx/examination/list，返回 ZpExamination 数组。会员端 /mina/** 匿名准入配合 Bearer 会话与请求签名校验，shId/page/size 为必填查询参数，categoryId 可选。服务层用 PageHelper 分页并执行 XML 动态 SQL 查询 zp_examination（关联 zp_activity_wxacode），再批量查询报名费用把会员价/非会员价回填到列表项；接口只读无写库。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求到达控制器后执行） | WxExaminationController.list 接收 shId、page、size、categoryId，调用 examinationService.getWxList(shId,page,size,categoryId)。 | WxExaminationController#list, ExaminationService.getWxList | 进入小程序考试列表查询流程。 | `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L48-L52` |
| 2 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,size) 后调用 examinationMapper.selectExaminationList(shId,title,publishStatus=1,isWxApp=true,type=1,categoryId) 读取 zp_examination。 | zp_examination, examinationMapper.selectExaminationList, zp_activity_wxacode | 返回已发布小程序考试的分页列表。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L214-L219`, `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationMapper.xml#L82-121` |
| 3 | 仅在 L220 if (!isWxApp) 成立时触发 | 补充 examDelete 标记：getResultedExam 读取 zp_examination_result，getReportedExam 经 trainingSignUpMapper.getPartakeSubjectIds 读取 xhy_sign_up_user 与 xhy_sign_up_info。 | zp_examination_result, xhy_sign_up_user, xhy_sign_up_info | 为列表项标记是否已产生成绩或已有报名（本路由 isWxApp=true，该分支不执行）。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L220-L224`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L99-L102` |
| 4 | 无条件（考试分页查询完成后执行） | getFeeBySubjectIds 调用 signUpInfoMapper.getFeeBySubjectIds(subjectIds,3)，以 foreach 动态 SQL 读取 xhy_sign_up_info 与 xhy_sign_up_fee。 | xhy_sign_up_info, xhy_sign_up_fee, signUpInfoMapper.getFeeBySubjectIds | 构建 subjectId 到 XhySignUpFee 的映射；subjectIds 为空时直接返回空 Map。 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411`, `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104` |
| 5 | 无条件（费用映射构建完成后执行） | 遍历考试列表，将费用映射中的 memberFee、noMemberFee 回填到 ZpExamination 后返回列表。 | ZpExamination.memberFee, ZpExamination.noMemberFee | 返回 HTTP 200、业务码 0 的考试列表。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1145-L1158` |

### 5.3 边界条件与异常分支

- 缺少必填查询参数 shId、page 或 size → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- shId、page、size 或 categoryId 参数类型转换失败 → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）

### 5.4 静态不可判定 / 待核实项

- selectExaminationList 为 XML 动态 SQL（choose/if/otherwise/when），关联 zp_activity_wxacode 的具体条件未完整展开。
- 本路由以 isWxApp=true 调用，因此 !isWxApp 分支的 examDelete 标记不会执行。
- page/size 未做范围校验，异常分页值的行为依赖 PageHelper 实现。
- 费用仅在报名配置记录存在时回填，缺失时保持实体默认值。
- categoryId 为空时动态 SQL 是否按分类过滤取决于 XML 条件，静态切片未完整展示。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_examination` | 无条件 | `examinationMapper.selectExaminationList(shId,title,publishStatus,isWxApp,type,categoryId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L218` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationMapper.xml#L82-121` |
| `read` (SELECT) | `zp_activity_wxacode` | 无条件 | `examinationMapper.selectExaminationList(shId,title,publishStatus,isWxApp,type,categoryId)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L218` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/ZpExaminationMapper.xml#L82-121` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.getFeeBySubjectIds(subjectIds,type)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104` |
| `read` (SELECT) | `xhy_sign_up_fee` | 无条件 | `signUpInfoMapper.getFeeBySubjectIds(subjectIds,type)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L409` / XML `xhy-biz/xhy-biz-signup/src/main/resources/com/shy/db/dao/XhySignUpInfoMapper.xml#L85-104` |
| `read` (SELECT) | `zp_examination_result` | L220 if (!isWxApp) | `examinationResultMapper.selectByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L250` |
| `read` (SELECT) | `xhy_sign_up_user` | L220 if (!isWxApp) | `trainingSignUpMapper.getPartakeSubjectIds(shId,type)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L101` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L213-220` |
| `read` (SELECT) | `xhy_sign_up_info` | L220 if (!isWxApp) | `trainingSignUpMapper.getPartakeSubjectIds(shId,type)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L101` / XML `xhy-biz/xhy-biz-training/src/main/resources/com/shy/db/dao/TrainingSignUpMapper.xml#L213-220` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxExaminationController#list(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxExaminationController.java#L48-L52`
- `[L1 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getWxList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L1145-L1158`
- `[L2 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getExaminations(java.lang.Integer,java.lang.String,java.lang.Integer,java.lang.Boolean,java.lang.Integer,java.lang.Integer,java.lang.Boolean,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L214-L227`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getFeeBySubjectIds(java.util.List,int)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L404-L411`
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getResultedExam(java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L239-L252`（条件：`L220 if (!isWxApp)`）
- `[L3 service]` `com.shy.db.service.impl.ExaminationServiceImpl#getReportedExam(java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/ExaminationServiceImpl.java#L229-L237`（条件：`L220 if (!isWxApp)`）
- `[L4 service]` `com.shy.db.service.impl.TrainingSignUserServiceImpl#getPartakeSubjectIds(java.lang.Integer,int)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/TrainingSignUserServiceImpl.java#L99-L102`（条件：`L220 if (!isWxApp)`）
