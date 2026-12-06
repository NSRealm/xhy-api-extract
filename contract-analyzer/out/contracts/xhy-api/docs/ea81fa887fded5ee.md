# `POST /mina/wx/signUp/submitActivityExpertForm` — 活动专家提交表单

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `ea81fa887fded5ee` |
| 声明路径模板 | `/${minaCp.name}/wx/signUp/submitActivityExpertForm` |
| 解析后路径 | `/mina/wx/signUp/submitActivityExpertForm` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxSignUpController#submitActivityExpertForm(com.shy.db.dto.ActivityExpertFormSubmitDto,java.lang.Integer,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L155-L164` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：79） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

> Javadoc: 活动专家：提交与控制台「专家设置 - 专家提交表单」配置一致的表单，并标记专家记录为已确认

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 100 | `idempotent` | `aop.idempotent` | 执行期间通过 Redis SETNX 实现并发互斥；抢锁失败立即拒绝，方法执行完毕（无论正常返回还是抛出异常）在 finally 中立即删除 Redis 锁键，不做完成后冷却窗口。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `dto` | `com.shy.db.dto.ActivityExpertFormSubmitDto` | 是 | - |  |
| `queryOrForm` | `xh_id` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`dto` (`com.shy.db.dto.ActivityExpertFormSubmitDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `id` | `java.lang.Long` | 是 | NotNull |  |
| `suId` | `java.lang.Long` | 是 | NotNull | 报名配置 id，与 xhy_sign_up_info.id 一致；与 scene=suId 的入口配套 |
| `formId` | `java.lang.Long` | 是 | NotNull |  |
| `answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 是 | NotEmpty |  |
| `answers[].id` | `java.lang.Long` | 否 | - |  |
| `answers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `answers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `answers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `answers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `answers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `answers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `answers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `answers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `answers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `answers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `answers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `answers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `answers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `answers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `answers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `answers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `answers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `answers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `answers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `answers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `answers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `answers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `answers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `answers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `answers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `answers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `answers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `answers[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `answers[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `answers[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `answers[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `answers[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `answers[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `answers[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `answers[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `answers[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `answers[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `answers[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `answers[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `answers[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `answers[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |
| `answers[].formParamLimit.statFormula` | `java.lang.String` | 否 | - | 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod |
| `answers[].formParamLimit.autoCalcFormula` | `java.lang.String` | 否 | - | 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。 |
| `answers[].formParamLimit.weightPercent` | `java.lang.Integer` | 否 | - | 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null |
| `answers[].formParamLimit.selectMoreShowType` | `java.lang.String` | 否 | - | 复选框展示方式 |
| `answers[].formParamLimit.weekLimit` | `java.lang.String` | 否 | - | 日期星期限制 表示可选择星期几 |
| `answers[].formParamLimit.allowPresent` | `java.lang.Boolean` | 否 | - | 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」 |
| `answers[].formParamLimit.signTemplateUrl` | `java.lang.String` | 否 | - | 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入 |
| `answers[].formParamLimit.scoreMin` | `java.lang.Double` | 否 | - | 打分字段：最终得分下限 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76）或参数绑定/@Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（18 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：活动专家在会员端提交专家表单接口（POST /mina/wx/signUp/submitActivityExpertForm），body 为 ActivityExpertFormSubmitDto、xh_id 必填、userId 由 @RequestUser 注入，并受 @Idempotent 幂等锁保护。鉴权为 mina_bearer_or_legacy：/mina/** 匿名准入、Bearer 令牌认证、开发环境内网直连按 shId 注入租户身份，并受请求体缓存与请求签名防重放横切。核心数据流为校验答案与专家归属后写 xhy_form_answer、把 xhy_sign_up_expert 标记为已确认、按专家字段表单更新 zp_expert_info，全程 @Transactional；xhy_user 同步分支因 updateUserInfo=false 不执行。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（请求进入控制器即执行） | 校验 @Validated dto 与 @RequestParam xh_id，@RequestUser 注入 userId，@Idempotent 幂等锁后调用 signUpExpertService.submitActivityExpertForm(shId,userId,dto) | ActivityExpertFormSubmitDto, xh_id, signUpExpertService.submitActivityExpertForm | 参数缺失返回 HTTP 200、业务码 443；@RequestUser 上下文缺失返回 426；幂等冲突由 @Idempotent 切面处理 | `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L158-L164` |
| 2 | 无条件（前置校验通过后执行） | Assert 答案非空后 signUpExpertMapper.selectByPrimaryKey(dto.getId()) 读 xhy_sign_up_expert；再读 zp_expert_info 并校验 expert.userId 归属 | xhy_sign_up_expert, zp_expert_info | 答案为空 447“表单答案不能为空”，专家记录不存在 447“未找到专家记录”，归属不符 447“专家信息有误！” | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102-L106`, `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| 3 | 无条件（前置校验通过后执行） | signUpInfoMapper.selectByPrimaryKey(id) 读取 xhy_sign_up_info，取其 expertForm 作为专家表单 formId | xhy_sign_up_info | 得到报名配置与表单 ID；signUpInfo 为空未显式校验，后续取值存在空指针风险 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| 4 | 仅在 L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) 成立时触发 | checkUniqueField → getCheckUniqueFields 调 fieldMapper.selectByExample(example) 读取 xhy_form_field 唯一性字段定义 | xhy_form_field | 返回需做唯一性校验的字段列表，为空则直接判定通过 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243` |
| 5 | 仅在 L4436 if (CollUtil.isNotEmpty(conditions)) 成立时触发 | getByConditions 调 answerMapper.getByConditions(formId,userId,conditions,result) 查询 xhy_form_answer 判断是否存在冲突记录 | xhy_form_answer | 存在同字段值记录（排除当前 recordId）时抛 HTTP 200、业务码 447“您已提交，请勿重复提交” | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| 6 | 无条件（前置校验通过后执行） | getAnsByRecordId 读 xhy_form_answer 与 xhy_form_field，getGlobalFormConfig 读 xhy_global_form_config，fillAnswerFields 补全字段定义 | xhy_form_answer, xhy_form_field, xhy_global_form_config | 得到按页分组的已有答案与字段映射，未匹配到字段定义的答案项被移除 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 7 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | doUpdatePageAns 内 answerMapper.batchUpdateSelective/updateByExampleSelective/batchInsertSelectiveWithoutGeneratedKeys 更新或补写 xhy_form_answer | xhy_form_answer | 已有页答案按页批量更新，缺失行补写；子表单答案经 dealSubFormAnswer 递归 saveAnswers | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 8 | 仅在 L3738 if (exist == null) 成立时触发 | answerMapper.insertSelective(formAnswer) 新增 xhy_form_answer 答案行 | xhy_form_answer | 新增一行表单答案（含 shId、formId、recordId、userId、answers） | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| 9 | 仅在 L3738 else !(exist == null) 成立时触发 | answerMapper.updateByPrimaryKeySelective(exist) 更新已存在的 xhy_form_answer 答案行 | xhy_form_answer | 按主键更新已有答案行 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| 10 | 无条件（前置校验通过后执行） | signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert) 将 xhy_sign_up_expert 的 signStatus 置 true | xhy_sign_up_expert | 专家报名记录被标记为已确认提交 | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L120` |
| 11 | 仅在 L422 if (Objects.equals(flag,SubjectEnum.EXPERT_FIELD_FORM.getSubjectType())) 成立时触发 | ExpertFormServiceImpl 内 expertInfoMapper.updateByPrimaryKeySelective(expert) 更新 zp_expert_info 专家信息 | zp_expert_info | 按提交的专家字段表单回写专家信息，具体字段映射取决于被截断实现 | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L429` |
| 12 | 仅在 L3260 if (updateUserInfo) 成立时触发 | updateUserInfoByAnswers 经 UserWriteServiceImpl 用 userMapper.insertSelective/updateByPrimaryKeySelective 同步 xhy_user（本接口传 false） | xhy_user | saveAnswers(formAnswer,false) 使 updateUserInfo 为 false，xhy_user 同步分支实际不执行 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3260-L3263`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |

### 5.2 副作用汇总

- **db_write** `xhy_form_answer`：answerMapper.insertSelective/batchInsertSelectiveWithoutGeneratedKeys/batchUpdateSelective/updateByExampleSelective/updateByPrimaryKeySelective 新增或更新表单答案（含子表单递归写入）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742`）
- **db_write** `xhy_sign_up_expert`：signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert) 将专家记录 signStatus 置 true（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L120`）
- **db_write** `xhy_user`：userMapper.insertSelective/updateByPrimaryKeySelective 同步用户字段答案（受 L297、L413、L81 分支控制），本接口 updateUserInfo=false 时不触发（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80`）
- **db_write** `zp_expert_info`：expertInfoMapper.updateByPrimaryKeySelective(expert) 按专家字段表单更新专家信息（`xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L429`）
- **transaction** `SignUpExpertServiceImpl.submitActivityExpertForm / FormServiceImpl.saveAnswers 等 5 处`：@Transactional(rollbackFor=Exception.class) 事务边界：表单答案写入、专家记录确认与专家信息更新在同一事务内提交或回滚（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L99`）
- **event** `UserPersonInfoSyncEvent（Spring 事件）`：SpringUtil.publishEvent(new UserPersonInfoSyncEvent(...)) 触发用户信息同步事件，仅在 L3260 if (updateUserInfo) 成立时触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）
- **redis** `RedisUtil 字段选项计数缓存`：redisUtil.get/incr 读写 FIELD_OPTION_COUNT 选项计数缓存，受 L47 与 L1304 分支控制（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）

### 5.3 边界条件与异常分支

- dto.answers 为空集合 → 返回 HTTP 200、业务码 447“表单答案不能为空”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102`）
- dto.getId() 对应专家记录不存在 → 返回 HTTP 200、业务码 447“未找到专家记录”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L104`）
- 专家信息不存在或 expert.userId 与当前登录 userId 不一致 → 返回 HTTP 200、业务码 447“专家信息有误！”（`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L106`）
- saveAnswers 入参 recordId/shId/formId/answers 任一为空 → 返回 HTTP 200、业务码 447（recordId/shId/formId/表单答案不能为空）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3235`）
- L3238 分支下唯一性字段已存在其他记录的值 → 返回 HTTP 200、业务码 447“您已提交，请勿重复提交”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240`）
- 请求缺少必填参数 xh_id → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- @RequestUser 上下文注入缺失（无法解析登录用户） → 返回 HTTP 200、业务码 426（NoAuthorityException → GlobeExceptionHandler）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）
- L1294 if (diff < 0) 成立且选项剩余数量不足 → 返回 HTTP 200、业务码 447“选项：...，数量已满！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296`）

### 5.4 静态不可判定 / 待核实项

- doUpdatePageAns、updateExpertInfoByForm 等源码切片被截断，具体字段映射与写入顺序依据静态 dbOps 推断。
- saveAnswers 传 updateUserInfo=false，xhy_user 同步分支不执行，但 digest 仍将 xhy_user 计入闭包写表。
- signUpInfo 为空时未显式校验，后续取 expertForm 可能空指针，digest 未给出异常映射。
- @Idempotent 幂等键组成、锁超时与冲突返回体未在 digest 展开。
- SpringUtil.publishEvent 发布后的监听器副作用（用户信息同步）未在 digest 展开。
- 子表单递归 saveAnswers（dealSubFormAnswer）的写入量取决于提交内容，属动态数据。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.selectByPrimaryKey(dto.getId())` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L103` |
| `write` (DML) | `xhy_sign_up_expert` | 无条件 | `signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L120` |
| `read` (SELECT) | `xhy_sign_up_info` | 无条件 | `signUpInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L61` |
| `read` (SELECT) | `zp_expert_info` | 无条件 | `expertInfoMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L111` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `zp_expert_info` | L422 if (Objects.equals(flag,SubjectEnum.EXPERT_FIELD_FORM.getSubjectType())) | `expertInfoMapper.updateByPrimaryKeySelective(expert)` | `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L429` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_form_page` | 无条件 | `pageMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L995` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `write` (DML) | `xhy_user` | L297 if (exist == null) | `userMapper.insertSelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L80` |
| `write` (DML) | `xhy_user` | L297 else !(exist == null) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L71` |
| `write` (DML) | `xhy_user` | L413 if (Objects.equals(flag,SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L599` |
| `read` (SELECT) | `xhy_user` | L647 if (StringUtils.isNotBlank(user.getMobile())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L118` |
| `write` (DML) | `xhy_user` | L81 if (StringUtils.isBlank(user.getPassword())) | `userMapper.updateByPrimaryKeySelective(user)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/UserPoolFormSupport.java#L348` |
| `read` (SELECT) | `xhy_company` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L611` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `xhy_user` | L656 if (StringUtils.isNotBlank(user.getIdCard())) | `userMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L150` |
| `read` (SELECT) | `xhy_company` | L589 else !(requestCompanyId != null && requestCompanyId > 0) | `companyPoolMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L801` |
| `read` (SELECT) | `xhy_global_config` | L81 if (StringUtils.isBlank(user.getPassword())) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_form_answer` | L93 else !(CollUtil.isNotEmpty(user.getFormAnswers())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(CollUtil.isEmpty(answers),"表单答案不能为空")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L102` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(signUpExpert == null,"未找到专家记录")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L104` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(expert == null \|\| !Objects.equals(expert.getUserId(),userId),"专家信息有误！")` | `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L106` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L293 if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCa...) | `new ValidateException("手机号/身份证不能为空")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L294` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L297 else !(exist == null) | `AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()),"提交失败，姓名与系统已存在用户不一致！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L305` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L637 if (exist == null \|\| exist.getId() == null) | `new ValidateException("参数错误，未找到用户信息！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L638` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L649 if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(),exist.getId())) | `new ValidateException("保存失败，用户手机号已存在")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L650` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L661 if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.g...) | `new ValidateException("请输入手机号码！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L662` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L674 if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !exis...) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L676` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L681 if (!Objects.equals(existIdCard.getId(),exist.getId())) | `new ValidateException(msg)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L682` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L589 if (requestCompanyId != null && requestCompanyId > 0) | `AssertUtils.error(company == null,"单位不存在或已删除，请刷新后重试！")` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L591` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L99`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserServiceImpl.java#L507`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L283`), `@Transactional` (`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserWriteServiceImpl.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/79 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxSignUpController#submitActivityExpertForm(com.shy.db.dto.ActivityExpertFormSubmitDto,java.lang.Integer,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxSignUpController.java#L155-L164`
- `[L1 service]` `com.shy.db.service.impl.SignUpExpertServiceImpl#submitActivityExpertForm(java.lang.Integer,java.lang.Long,com.shy.db.dto.ActivityExpertFormSubmitDto)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpExpertServiceImpl.java#L98-L123`
- `[L2 service]` `com.shy.db.service.impl.ExpertServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L291-L294`
- `[L2 service]` `com.shy.db.service.impl.SignUpInfoServiceImpl#getSignUpInfoById(java.lang.Long)` → `xhy-biz/xhy-biz-signup/src/main/java/com/shy/db/service/impl/SignUpInfoServiceImpl.java#L59-L62`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`
- `[L2 service]` `com.shy.db.service.impl.ExpertServiceImpl#updateExpertInfoByForm(com.shy.db.entity.ZpExpertInfo,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertServiceImpl.java#L426-L429`
- `[L3 service]` `com.shy.db.service.impl.ExpertCoreServiceImpl#getExpertById(java.lang.Long)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertCoreServiceImpl.java#L109-L112`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#fillAnswerFields(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealSubFormAnswer(java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3287-L3299`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doUpdatePageAns(java.util.List,java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3498-L3552`（条件：`L3254 if (exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doAddPageAns(java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3301-L3310`（条件：`L3254 else !(exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateUserInfoByAnswers(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5186-L5222`（条件：`L3260 if (updateUserInfo)`）
- `[L3 service]` `com.shy.db.service.impl.ExpertFormServiceImpl#updateExpertInfoByForm(com.shy.db.entity.ZpExpertInfo,java.util.List)` → `xhy-biz/xhy-biz-expert/src/main/java/com/shy/db/service/impl/ExpertFormServiceImpl.java#L391-L439`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getCheckUniqueFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352`（条件：`L4436 if (CollUtil.isNotEmpty(conditions))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 component]` `com.shy.db.service.support.FormFieldReadSupport#getFormAllFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L30-L39`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1490-L1498`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealOptionCounter(java.util.Map,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4307-L4321`（条件：`L3254 if (exist.containsKey(entry.getKey()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealAns(com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.lang.Integer,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3312-L3352`（条件：`L3526 if (existIdx.containsKey(entry.getKey()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#dealAns(com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.lang.Integer,java.util.List,com.shy.db.entity.XhyFormAnswer,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3312-L3352`（条件：`L3526 else !(existIdx.containsKey(entry.getKey()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#batchInsertAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3451-L3457`（条件：`L3254 if (exist.containsKey(entry.getKey()))`）
