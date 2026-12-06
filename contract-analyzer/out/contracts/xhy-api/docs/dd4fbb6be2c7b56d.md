# `GET /mms/skillExam/paper/pages` — 考卷试题（大题页+字段）

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `dd4fbb6be2c7b56d` |
| 声明路径模板 | `/mms/skillExam/paper/pages` |
| 解析后路径 | `/mms/skillExam/paper/pages` |
| 访问边界 | 普通 Bearer 令牌（Redis 会话） |
| 处理方法 | `com.shy.mms.controller.MmsSkillExamController#paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L73-L83` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：32） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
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
| `query` | `paperId` | `java.lang.Long` | 是 | - |  |
| `query` | `signUserId` | `java.lang.Long` | 是 | - |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `403` | `application/json` | `json` |  |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（5 处） |

**主返回体线格式（JSON Schema）**：
```json
{
  "type": "object",
  "properties": {
    "errno": {
      "const": 403
    },
    "errmsg": {
      "const": "无考评权限"
    }
  },
  "required": [
    "errmsg",
    "errno"
  ],
  "additionalProperties": false
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：GET /mms/skillExam/paper/pages 返回某考生考卷的全部大题页及其打分字段（已评字段只读）。需 Bearer 令牌（开发环境内网直连可免登）并通过请求签名校验；控制器先校验 isPaperExaminer，非本卷考评员返回业务码 403。服务层再校验考评员、考卷与打分表单，考生拓展记录缺失时在事务内写入 xhy_skill_exam_user；随后逐页读取表单字段与答案，读取 xhy_skill_exam_score 标记已评字段不可编辑，返回 ok(0)。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器权限门：isPaperExaminer 读 xhy_skill_exam_paper 与 xhy_skill_examiner 判定考评员，不通过直接 403。 | xhy_skill_exam_paper, xhy_skill_examiner | 非考卷考评员返回 HTTP 200、业务码 403「无考评权限」。 | `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L79-L82`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L759-L766` |
| 2 | 无条件（前置校验通过后执行） | getPaperPagesForScore 先调 isExaminer，以 shId+userId+deleted=false+examId 非空条件读 xhy_skill_examiner（selectCountByExample）。 | xhy_skill_examiner | 无考评权限时抛 HTTP 200、业务码 447「无考评权限！」。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1391-L1392`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L736-L745` |
| 3 | 无条件（前置校验通过后执行） | getPaperDetail 按 id+shId+deleted=false 读 xhy_skill_exam_paper，随后校验 paper.getFormId() 非空。 | xhy_skill_exam_paper | 考卷缺失抛 447「未找到考卷！」；未配置打分表单抛 447「考卷未配置打分表单！」。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1393-L1394`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L386-L392` |
| 4 | 无条件（前置校验通过后执行） | getOrCreateExamUser 事务内重读考卷 xhy_skill_exam_paper，并 signUpUserMapper.selectByPrimaryKey 读 xhy_sign_up_user 校验报名记录归属。 | xhy_sign_up_user, xhy_skill_exam_paper | 报名记录为空或 shId 不符抛 HTTP 200、业务码 447「考生报名记录不存在！」。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1353-L1355`, `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L84` |
| 5 | 无条件（前置校验通过后执行） | createExamUserIfAbsent：读 xhy_skill_exam_user 判存在；缺失则 SequenceUtils 生成 ID、resolveAdmissionNo 读 xhy_sign_up_info，再 insertSelective 写入 xhy_skill_exam_user。 | xhy_skill_exam_user, xhy_sign_up_info | 已存在则复用；不存在则落库 scoreStatus=0 的考生拓展记录。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2529`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545` |
| 6 | 无条件（前置校验通过后执行） | formService.getPageList 以 shId+formId+deleted=0 调 pageMapper.selectByExample 读 xhy_form_page，按 sort_order 排序得到大题页列表。 | xhy_form_page | 得到按 sort_order 有序的页列表；为空时 pages 为空数组（业务异常在弃考接口触发，本接口仅判空跳过）。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1397`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L995` |
| 7 | 仅在 L1399 if (CollUtil.isNotEmpty(pages)) 成立时触发 | 逐页调 loadPageFieldsWithLock→getFieldsWithAnswer：fieldMapper.selectByExample 读 xhy_form_field、formConfigMapper.selectByPrimaryKey 读 xhy_global_form_config、answerMapper.selectByExample 读 xhy_form_answer。 | xhy_form_field, xhy_global_form_config, xhy_form_answer | 按页汇总含答案的字段集合，供前端渲染打分页。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1399-L1408`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| 8 | 仅在 L1399 if (CollUtil.isNotEmpty(pages)) 成立时触发 | 每页 skillExamScoreMapper.selectByExample 读 xhy_skill_exam_score（examUserId+paperId+pageId），命中 fieldId 的字段 setEditable(false)。 | xhy_skill_exam_score, xhy_form_field | 已评字段回显但标记只读，无评分字段保持可编辑。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1495-L1507` |
| 9 | 无条件（前置校验通过后执行） | ResponseUtil.ok 返回 formId、paperId、paperTitle、passScore、fullScore、scoreStatus 与 pages 列表。 | 响应体 | 返回 HTTP 200、业务码 0 的考卷页与字段结构 JSON。 | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1413-L1421` |

### 5.2 副作用汇总

- **db_write** `xhy_skill_exam_user`：skillExamUserMapper.insertSelective(examUser) 幂等创建考生拓展记录（报名时通常已建，此处兜底）（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545`）
- **transaction** `getOrCreateExamUser`：@Transactional(rollbackFor=Exception.class) 包裹考生拓展记录查询与创建（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1350`）

### 5.3 边界条件与异常分支

- 当前用户不是该考卷所属批次的考评员 → 返回 HTTP 200、业务码 403「无考评权限」，不进入业务查询。（`xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L79-L81`）
- 缺少 shId/paperId/signUserId 等必填查询参数 → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 全局映射）。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`）
- 参数类型转换失败 → 返回 HTTP 200、业务码 445。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`）
- 上下文用户注入缺失（@RequestUser 解析失败） → 返回 HTTP 200、业务码 426。（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`）
- 考卷不存在、已删除或不属于当前租户 → 返回 HTTP 200、业务码 447「未找到考卷！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391`）
- 考卷未配置打分表单（formId 为空） → 返回 HTTP 200、业务码 447「考卷未配置打分表单！」。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394`）
- 当前用户无考评员资格或考生报名记录不存在/租户不符 → 返回 HTTP 200、业务码 447（「无考评权限！」/「考生报名记录不存在！」）。（`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392`, `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1355`）

### 5.4 静态不可判定 / 待核实项

- FormServiceImpl#getPageAnswers/ansToFieldList/getPageFieldStream 源码被预算截断，多份答案的合并与 idx 计算细节未完全证实。
- resolveAdmissionNo(shId, formId, userId) 与准考证号生成规则源码截断，仅在创建考生拓展记录时影响 admissionNo。
- 表单选项计数的 Redis 读取（FormFieldReadSupport#L49，开关 counterEnable 且 option 非空）是否在本路径实际命中未完全证实。
- 开发环境内网免登与租户身份绑定依赖 InnerAccessAuthFilter 运行时行为，未逐行验证。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_skill_exam_paper` | 无条件 | `skillExamPaperMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L390` |
| `read` (SELECT) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L756` |
| `read` (SELECT) | `xhy_skill_examiner` | 无条件 | `skillExaminerMapper.selectCountByExample(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L745` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_skill_exam_score` | L1399 if (CollUtil.isNotEmpty(pages)) | `skillExamScoreMapper.selectByExample(scoreExample)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1498` |
| `read` (SELECT) | `xhy_skill_exam_user` | 无条件 | `skillExamUserMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2529` |
| `write` (DML) | `xhy_skill_exam_user` | 无条件 | `skillExamUserMapper.insertSelective(examUser)` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2545` |
| `read` (SELECT) | `xhy_sign_up_user` | 无条件 | `signUpUserMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L84` |
| `read` (SELECT) | `xhy_form_answer` | L1399 if (CollUtil.isNotEmpty(pages)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `xhy_form_field` | L1399 if (CollUtil.isNotEmpty(pages)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L1399 if (CollUtil.isNotEmpty(pages)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_global_form_config` | L1399 if (CollUtil.isNotEmpty(pages)) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1392` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paper.getFormId() == null,"考卷未配置打分表单！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1394` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(paper == null,"未找到考卷！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L391` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(!isExaminer(shId,examinerUserId),"无考评权限！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1352` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpUser == null \|\| !Objects.equals(signUpUser.getShId(),shId),"考生报名记录不存在！")` | `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1355` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1350`)
- **事件 / Redis / MQ 交互**：`get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/32 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.mms.controller.MmsSkillExamController#paperPages(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-api/src/main/java/com/shy/mms/controller/MmsSkillExamController.java#L73-L83`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isPaperExaminer(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L759-L766`
- `[L1 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getPaperPagesForScore(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1390-L1422`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getPaperDetail(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L386-L393`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isExamExaminer(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L748-L757`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#isExaminer(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L736-L746`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#getOrCreateExamUser(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1349-L1358`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getPageList(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L989-L996`
- `[L2 service]` `com.shy.db.service.impl.SkillExamServiceImpl#loadPageFieldsWithLock(java.lang.Integer,com.shy.db.entity.XhySkillExamPaper,com.shy.db.entity.XhySkillExamUser,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L1483-L1509`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L3 service]` `com.shy.db.service.impl.SignUpUserServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserServiceImpl.java#L144-L147`
- `[L3 service]` `com.shy.db.service.impl.SkillExamServiceImpl#createExamUserIfAbsent(java.lang.Integer,java.lang.Long,com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2522-L2547`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsWithAnswer(java.lang.Integer,java.lang.Long,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2752-L2767`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.SignUpUserBasicServiceImpl#getById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpUserBasicServiceImpl.java#L82-L85`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L4 service]` `com.shy.db.service.impl.SkillExamServiceImpl#resolveAdmissionNo(java.lang.Integer,com.shy.db.entity.XhySignUpUser)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2446-L2452`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFields(java.lang.Integer,java.lang.Long,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L226-L230`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageFieldStream(java.util.Map,com.shy.db.entity.XhyFormField)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2788-L2802`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#ansToFieldList(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2782-L2786`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getPageAnswers(java.util.Map,java.util.Map.Entry)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2769-L2773`（条件：`L1399 if (CollUtil.isNotEmpty(pages))`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`
- `[L5 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L5 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L5 service]` `com.shy.db.service.impl.SkillExamServiceImpl#resolveAdmissionNo(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-training/src/main/java/com/shy/db/service/impl/SkillExamServiceImpl.java#L2454-L2472`
