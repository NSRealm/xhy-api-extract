# `POST /mina/wx/cert/searchByCondition` — 动态条件搜索证书

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `caa9aa30bfbe690e` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/searchByCondition` |
| 解析后路径 | `/mina/wx/cert/searchByCondition` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#searchByCondition(java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L198-L205` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：21） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 50 | `dataMasking` | `masking.desensitization-data` | 当处理器方法或类标注 @DesensitizationData 时，在 preHandle 开启 ThreadLocal 脱敏开关，响应 JSON 序列化阶段由 DesensitizationSerialize 对标注 @Desensitization 的 String 字段按类型脱敏，afterCompletion 清理上下文。 |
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
| `body` | `conditions` | `java.util.List<com.shy.common.vo.SearchFieldVo>` | 是 | - |  |
| `queryOrForm` | `certId` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `page` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `size` | `java.lang.Integer` | 是 | - |  |
| `queryOrForm` | `xh_id` | `java.lang.Integer` | 是 | - |  |

#### 请求对象展开：`conditions` (`java.util.List`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `[].staticFieldId` | `java.lang.Long` | 否 | - | 默认字段的常量id |
| `[].fieldId` | `java.lang.Long` | 否 | - |  |
| `[].fieldName` | `java.lang.String` | 否 | - |  |
| `[].fieldProperty` | `java.lang.String` | 否 | - |  |
| `[].canVague` | `java.lang.Boolean` | 否 | - | 是否支持模糊查询 |
| `[].select` | `boolean` | 否 | - | 是否是下拉选择 |
| `[].region` | `boolean` | 否 | - | 是否是区域选择 |
| `[].isBiz` | `boolean` | 否 | - | 是否是业务字段 |
| `[].keyword` | `java.lang.String` | 否 | - | 输入的关键字 |
| `[].optionId` | `java.lang.String` | 否 | - | 选项id |
| `[].optionIds` | `java.util.List<java.lang.String>` | 否 | - | 多选条件的选项id列表；同一字段内按任一选项命中 |
| `[].paramType` | `java.lang.String` | 否 | - | 字段类型 |
| `[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `[].idxName` | `java.lang.String` | 否 | - |  |
| `[].startTime` | `java.lang.String` | 否 | - | 日期类型的字段选择的时区间 |
| `[].endTime` | `java.lang.String` | 否 | - |  |
| `[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - |  |
| `[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |
| `[].formParamLimit.dateStartTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `[].formParamLimit.dateEndTime` | `java.lang.String` | 否 | - | 日期选择区间 |
| `[].formParamLimit.regionLimit` | `java.lang.String` | 否 | - | 省市区限制 |
| `[].formParamLimit.regionSize` | `java.lang.String` | 否 | - | 省市区级层 |
| `[].formParamLimit.dateSize` | `java.lang.String` | 否 | - | 日期级层 day month year |
| `[].formParamLimit.statMethod` | `java.lang.String` | 否 | - | 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先） |
| `[].formParamLimit.statFormula` | `java.lang.String` | 否 | - | 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod |
| `[].formParamLimit.autoCalcFormula` | `java.lang.String` | 否 | - | 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。 |
| `[].formParamLimit.weightPercent` | `java.lang.Integer` | 否 | - | 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null |
| `[].formParamLimit.selectMoreShowType` | `java.lang.String` | 否 | - | 复选框展示方式 |
| `[].formParamLimit.weekLimit` | `java.lang.String` | 否 | - | 日期星期限制 表示可选择星期几 |
| `[].formParamLimit.allowPresent` | `java.lang.Boolean` | 否 | - | 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」 |
| `[].formParamLimit.signTemplateUrl` | `java.lang.String` | 否 | - | 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入 |
| `[].formParamLimit.scoreMin` | `java.lang.Double` | 否 | - | 打分字段：最终得分下限 |
| `[].formParamLimit.scoreMax` | `java.lang.Double` | 否 | - | 打分字段：最终得分上限 |
| `[].options` | `java.util.List<com.shy.common.entity.FormOption>` | 否 | - |  |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（8 处） |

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
      "additionalProperties": true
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：会员端按动态条件搜索指定证书模板下的会员证书接口（POST /mina/wx/cert/searchByCondition），请求体传 conditions，query 传必填 certId、xh_id、page、size。鉴权为 /mina/** 匿名准入叠加 Bearer/内网认证与请求签名；@DesensitizationData 启用响应脱敏。流程先校验搜索条件、读取并校验证书模板（同协会且 searchShow=true），再按条件查询表单答案、按答案 recordId 分页查询有效会员证书并回填证书名/类型，返回 {list,total}；全流程只读，无写库与 Feign 调用。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器绑定 @RequestBody List<SearchFieldVo> conditions、@RequestParam Integer certId/page/size 与 @RequestParam(name="xh_id") Integer shId，调用 certService.searchCertByCondition。 | certService.searchCertByCondition, conditions | 必填参数缺失/类型错误由 GlobeExceptionHandler 返回 443/445，合法入参进入查询流程。 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L198-L205`, `xhy-api/src/main/java/com/shy/pcWeb/config/WebMvcConfig.java#L45` |
| 2 | 无条件（前置校验通过后执行） | fieldSearchService.checkKeyWord(shId, conditions, certId.longValue(), SubjectEnum.CERT.getSubjectType(), false) 校验条件非空、fieldId 必须在配置中、必填项必须有值、全非必填时至少一项有效，最后移除空条件。 | FieldSearchServiceImpl.checkKeyWord | 违规分别抛 ValidateException（业务码 447），通过后 conditions 仅保留有效条件。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L637`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L114-L154` |
| 3 | 无条件（前置校验通过后执行） | searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType) 查 xhy_field_search_condition（联查 xhy_form_field），再由 SearchFieldGetHandlerContext 按 SubjectEnum.CERT 分发补字段名与参数类型。 | xhy_field_search_condition, xhy_form_field | 得到证书列表可用搜索条件；subjectType 无对应处理器时抛 BizException“不支持该列表类型”。 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67` |
| 4 | 无条件（前置校验通过后执行） | certMapper.selectByPrimaryKey(certId) 读取 zp_cert 模板；校验 cert 非空且 cert.getShId() 等于请求 shId，否则抛 ValidateException。 | zp_cert | 不满足返回 447“未找到证书信息！”；通过则继续后续查询。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L638-L642` |
| 5 | 无条件（前置校验通过后执行） | 校验 Boolean.TRUE.equals(cert.getSearchShow())，关闭“开启查询”的模板对外不可查，命中时抛 ValidateException。 | zp_cert.searchShow | 不满足返回 447“该证书暂不支持查询”，防止按 certId 绕过入口直接调用。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L644-L646` |
| 6 | 无条件（前置校验通过后执行） | getHiddenMemberCert(shId, certId) 读 xhy_global_config：配置为空抛 447；oweFeeDisplay 为真或模板非默认个人/单位证书时返回 null，否则 memberCertMapper.getExpiredMemberCert(shId) 查过期会员证书。 | xhy_global_config, xhy_member | 得到需排除的 hiddenMemberCert 集合，供会员证书查询过滤。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L647`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L619-L633`, `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29` |
| 7 | 无条件（前置校验通过后执行） | formService.getByConditions(shId, formId, conditions)：setStaticFieldId 读 xhy_form_field 补静态字段 id/匹配类型/地区等，再 answerMapper.getByConditions 以动态 SQL 查 xhy_form_answer；结果为空则直接返回空 HashMap。 | xhy_form_answer, xhy_form_field | 得到符合条件的答案记录及其 recordId 列表；无命中时提前返回空响应体（不含 list/total）。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L648-L651`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352`, `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| 8 | 无条件（前置校验通过后执行） | PageHelper.startPage(page,size) 后 getMemberCertsByIds(shId,mcIds,hiddenMemberCert) 查 zp_member_cert（id in + deleted=0 + shId + awardStatus=1 + invalid=0 + online=1 + auditStatus=1，hidden 非空时 andNotIn）；随后回填 certName 与 certType。 | zp_member_cert | 得到当前页有效会员证书列表，每条带证书名与类型。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L652-L658`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L154-L171` |
| 9 | 无条件（前置校验通过后执行） | 组装 map：list 为会员证书列表，total 取 PageInfo.of(memberCerts).getTotal()；控制器 ResponseUtil.ok(result) 返回。 | PageInfo.of(memberCerts) | 返回 HTTP 200、业务码 0，响应体含 list 与 total。 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L659-L662`, `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L203-L204` |

### 5.3 边界条件与异常分支

- conditions 为空列表 → 返回 HTTP 200、业务码 447，提示“请输入查询条件！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L117`）
- 传入的 fieldId 不在证书搜索条件配置中 → 返回 HTTP 200、业务码 447，提示“不存在的搜索条件！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L125`）
- 配置为必填的搜索条件未填值 → 返回 HTTP 200、业务码 447，提示“{fieldName}为必填项！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L129`）
- 全部条件均为非必填且没有任何一项有值 → 返回 HTTP 200、业务码 447，提示“必须存在一项有效的搜索条件！”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L148`）
- 证书模板不存在或不属于请求的 shId → 返回 HTTP 200、业务码 447，提示“未找到证书信息！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L641`）
- 证书模板 searchShow 非 true（已关闭对外查询） → 返回 HTTP 200、业务码 447，提示“该证书暂不支持查询”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L645`）
- 协会全局配置 xhy_global_config 缺失 → 返回 HTTP 200、业务码 447，提示“未找到配置信息！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623`）
- subjectType 在 SearchFieldGetHandler 上下文中无对应处理器 → 返回 HTTP 200、业务码 447（BizException），提示“不支持该列表类型”（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63`, `xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102-L109`）

### 5.4 静态不可判定 / 待核实项

- 表单答案查询与会员证书查询之间共用 PageHelper 分页，total 口径依赖两次 SQL，未完全静态确认。
- formService.getByConditions 的 XML 为 foreach/if/trim 动态拼接，实际 SQL 取决于所传条件。
- getHiddenMemberCert 返回值依赖协会全局配置的欠费可见与默认证书设置。
- 条件查询无命中时直接返回空 HashMap（不含 list/total），前端兼容性未在契约中体现。
- 缺少必填参数或类型错误的 443/445 映射沿用全局异常处理，未逐条在闭包中列出。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKey(certId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L638` |
| `read` (SELECT) | `xhy_member` | 无条件 | `memberCertMapper.getExpiredMemberCert(shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L632` / XML `xhy-biz/xhy-biz-cert/src/main/resources/com/shy/db/dao/ZpMemberCertMapper.xml#L254-266` |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L170` |
| `read` (SELECT) | `xhy_field_search_condition` | 无条件 | `searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `searchConditionMapper.getConditionsWithFieldName(shId,subjectId,subjectType)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L41` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFieldSearchConditionMapper.xml#L22-38` |
| `read` (SELECT) | `xhy_global_config` | 无条件 | `xhyGlobalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L22` |
| `read` (SELECT) | `xhy_form_answer` | 无条件 | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByExample(certExample)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L928` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2936` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L640 if (cert == null \|\| !shId.equals(cert.getShId())) | `new ValidateException("未找到证书信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L641` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L644 if (!Boolean.TRUE.equals(cert.getSearchShow())) | `new ValidateException("该证书暂不支持查询")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L645` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L116 if (CollUtil.isEmpty(conditions) && !canAllEmpty) | `new ValidateException("请输入查询条件！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L117` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L124 if (searchCondition == null) | `new ValidateException("不存在的搜索条件！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L125` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L128 if (!e.hasSearchValue()) | `new ValidateException(searchCondition.getFieldName() + "为必填项！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L129` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L147 if (invalid) | `new ValidateException("必须存在一项有效的搜索条件！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L148` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L622 if (globalConfig == null) | `new ValidateException("未找到配置信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L623` |
| `com.shy.common.exception.BizException` | `-` | L62 if (!handlerMap.containsKey(subjectEnum)) | `new BizException("不支持该列表类型")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L63` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(certs.isEmpty(),"该分类下没有证书,请先前往模板编辑中设置！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L929` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#searchByCondition(java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L198-L205`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#searchCertByCondition(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L817-L820`
- `[L2 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#searchCertByCondition(java.lang.Integer,java.util.List,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L635-L663`
- `[L3 service]` `com.shy.db.service.impl.FieldSearchServiceImpl#checkKeyWord(java.lang.Integer,java.util.List,java.lang.Long,int,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L114-L154`
- `[L3 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#getHiddenMemberCert(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L619-L633`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4334-L4337`
- `[L3 service]` `com.shy.db.service.impl.MemberCertServiceImpl#getMemberCertsByIds(java.lang.Integer,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L154-L171`
- `[L4 service]` `com.shy.db.service.impl.FieldSearchServiceImpl#getConditions(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FieldSearchServiceImpl.java#L39-L48`
- `[L4 service]` `com.shy.db.chamber.spi.ChamberConfigReadSpiImpl#getGlobalConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/chamber/spi/ChamberConfigReadSpiImpl.java#L17-L29`
- `[L4 service]` `com.shy.db.service.impl.MemberCertQueryServiceImpl#oweFeeDisplay(java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertQueryServiceImpl.java#L614-L617`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getByConditions(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4344-L4352`
- `[L5 component]` `com.shy.db.context.SearchFieldGetHandlerContext#getConditions(java.lang.Integer,java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/context/SearchFieldGetHandlerContext.java#L60-L67`
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#setStaticFieldId(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4354-L4370`
- `[L6 component]` `com.shy.db.handler.searchField.PractitionerSearchFieldGetHandler#getConditions(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-practitioner/src/main/java/com/shy/db/handler/searchField/PractitionerSearchFieldGetHandler.java#L30-L33`
- `[L6 component]` `com.shy.db.handler.searchField.CertClassificationSearchFieldGetHandler#getConditions(java.lang.Integer,java.lang.Long,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/handler/searchField/CertClassificationSearchFieldGetHandler.java#L35-L48`
- `[L6 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L6 other]` `com.shy.common.util.RegionCache#getDistrictsByCodeLike(java.lang.Integer)` → `xhy-common/src/main/java/com/shy/common/util/RegionCache.java#L129-L142`（条件：`L4363 if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeywor...)`）
- `[L7 service]` `com.shy.db.service.impl.CertServiceImpl#getIntersectionFieldMap(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L168-L171`
- `[L8 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getIntersectionFieldMap(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L421-L436`
- `[L9 service]` `com.shy.db.service.impl.CertTemplateServiceImpl#getClassificationFields(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertTemplateServiceImpl.java#L922-L932`
- `[L10 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldsByFormIds(java.lang.Integer,java.util.List,java.lang.Boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L2921-L2937`
