# `POST /admin/memberFollow/createByMember` — 根据会员创建跟进记录

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `c895f5fd0faceb00` |
| 声明路径模板 | `/admin/memberFollow/createByMember` |
| 解析后路径 | `/admin/memberFollow/createByMember` |
| 访问边界 | 管理员主体（ADMIN 令牌或 isAdmin ≥ 1） |
| 处理方法 | `com.shy.admin.controller.AdminMemberFollowController#create(com.shy.db.vo.MemberFollowReqVo,java.lang.Long)` |
| 声明返回类型 | `com.shy.common.entity.ApiResult<java.lang.Object>` |
| 源码位置 | `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L79-L84` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：53） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 4 | `other` | `filter.console-version-auto-refresh` | 位于 RateLimitFilter(-101) 与 Spring Security(-100) 之前（Ordered=-102），拦截 xhy-api 中 /admin 前缀且 X-CONSOLE-VERSION 低于服务端 ${console.version} 的请求，直接返回 errno=496 触发管理端前端刷新。 |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 25 | `authorization` | `auth.principal-type-admin` | 已登录主体必须是管理员：令牌主体类型为 ADMIN（console 令牌），或登录令牌里 isAdmin ≥ 1（小程序管理员）。会员/单位令牌会被拒绝。匿名请求不在这里处理，交给认证规则返回 401。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 80 | `paramInjection` | `param.request-user` | 服务端从登录会话自动向标注 @RequestUser 的 Long 形参注入当前用户 userId（调用方无需也不能通过请求参数伪造）；value=true 时要求已登录且已绑定用户，value=false 时游客默认注入 0L。 |
| 80 | `bodyRewrite` | `tenant.body-sh-id-rewrite` | 在 com.shy.admin.controller 与 com.shy.minaAdmin.controller 下，对实现 TenantShIdBody 的非空 @RequestBody 对象（未标 @KeepBodyShId），于参数校验前强制调用 setShId(AuthContext.current().requireShId()) 用当前登录租户覆盖请求体中的 shId；调用方传入的 shId 将被忽略，无租户登录态（含平台/超管身份 shId<=0/null）直接返回 426。 改写字段: `shId` |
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
| `body` | `req` | `com.shy.db.vo.MemberFollowReqVo` | 是 | - |  |

#### 请求对象展开：`req` (`com.shy.db.vo.MemberFollowReqVo`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - | 协会id |
| `memberIds` | `java.util.List<java.lang.Long>` | 是 | NotEmpty | 会员id列表 |
| `typeId` | `java.lang.Long` | 是 | NotNull | 跟进记录表单类型id |
| `publishTime` | `java.util.Date` | 是 | NotNull | 发布时间 |
| `answers` | `com.shy.db.entity.XhyFormAnswer` | 是 | NotNull | 动态表单内容 |
| `answers.id` | `java.lang.Long` | 否 | - | 动态表单答案记录id |
| `answers.shId` | `java.lang.Integer` | 否 | - | 协会id |
| `answers.formId` | `java.lang.Long` | 否 | - | 动态表单id |
| `answers.pageId` | `java.lang.Long` | 否 | - | 动态表单pageId |
| `answers.idx` | `java.lang.Integer` | 否 | - | 当页允许多次提交时，页内多个答案数组下标，从1开始 |
| `answers.userId` | `java.lang.Long` | 否 | - |  |
| `answers.recordId` | `java.lang.Long` | 否 | - | 动态表单关联业务记录Id |
| `answers.score` | `java.lang.Double` | 否 | - |  |
| `answers.createTime` | `java.util.Date` | 否 | - |  |
| `answers.updateTime` | `java.util.Date` | 否 | - |  |
| `answers.deleted` | `java.lang.Boolean` | 否 | - |  |
| `answers.answer` | `java.util.Map<java.lang.String,java.util.List<com.shy.common.bo.FormAnswerItem>>` | 否 | - |  |
| `answers.answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - | 表单内容 用于接收前端传参 |
| `answers.answers[].id` | `java.lang.Long` | 否 | - |  |
| `answers.answers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `answers.answers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `answers.answers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `answers.answers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `answers.answers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `answers.answers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `answers.answers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `answers.answers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `answers.answers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `answers.answers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `answers.answers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `answers.answers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `answers.answers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `answers.answers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `answers.answers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `answers.answers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `answers.answers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `answers.answers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `answers.answers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers.answers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `answers.answers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `answers.answers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `answers.answers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `answers.answers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `answers.answers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `answers.answers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `answers.answers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `answers.answers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `answers.answers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `answers.answers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers.answers[].formParamLimit.minLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers.answers[].formParamLimit.maxLimitLength` | `java.lang.Double` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |
| `answers.answers[].formParamLimit.selectLimitMin` | `java.lang.Integer` | 否 | - | 最小选择数量 |
| `answers.answers[].formParamLimit.selectLimitMax` | `java.lang.Integer` | 否 | - | 最大选择数量 |
| `answers.answers[].formParamLimit.maxValue` | `java.lang.Integer` | 否 | - | 最大值 |
| `answers.answers[].formParamLimit.minValue` | `java.lang.Integer` | 否 | - | 最小值 |
| `answers.answers[].formParamLimit.dataSourceType` | `java.lang.Integer` | 否 | - | 自定义数据源类型 |
| `answers.answers[].formParamLimit.multiAble` | `java.lang.Boolean` | 否 | - | 是否可提交多份，仅当字段类型为子表单时使用 |
| `answers.answers[].formParamLimit.submitLimit` | `java.lang.Integer` | 否 | - | 子表单提交份数限制，1-100，替代 multiAble |
| `answers.answers[].formParamLimit.tableShow` | `java.lang.Boolean` | 否 | - | 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入 |
| `answers.answers[].formParamLimit.selectWithNum` | `java.lang.Boolean` | 否 | - | 选项是否可以选中后输入数量 |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `userId` | `auth.user` | 是 | `java.lang.Long` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（11 处） |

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
    "data": {}
  },
  "x-javaType": "com.shy.common.entity.ApiResult<java.lang.Object>"
}
```

## 5. 接口行为说明

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：管理端根据会员批量创建跟进记录接口（POST /admin/memberFollow/createByMember），请求体经 @Validated(Create) 校验，需管理端登录令牌并注入 @RequestUser，租户由请求体提供并受 TenantShIdBody 登录租户覆盖约束。流程：校验租户与跟进类型、解析动态表单字段，按 memberIds 查会员并过滤其他租户，组装个人/单位跟进对象后批量写 zp_member_follow_up，再逐个 saveAnswers 写 xhy_form_answer；事务 rollbackFor=Exception，无 Feign。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（进入服务方法即执行） | createByMember 内 AssertUtils.error 断言 req.shId 非空，为空抛 ValidateException（协会ID不能为空） | MemberFollowReqVo.shId | 返回 HTTP 200、业务码 447；校验通过则继续 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396` |
| 2 | 无条件（前置校验通过后执行） | requireType 断言 shId/typeId 非空后，memberFollowTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId) 查询 xhy_member_follow_type 校验类型归属 | xhy_member_follow_type | 返回 followType（含 formId）；类型不存在或已删除抛 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L652-L657` |
| 3 | 无条件（前置校验通过后执行） | formService.getFieldPropertyAnswer 经 getFieldByIds 执行 fieldMapper.selectByExample 查询 xhy_form_field 构建表单答案属性映射 | xhy_form_field, propertyAnswerMap | 得到字段属性到答案内容的映射，用于填充 followUpNote | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| 4 | 无条件（前置校验通过后执行） | memberQueryService.getByIds(memberIds) 查询 xhy_member（deleted=0）后按 req.shId 过滤掉其他租户会员 | xhy_member, memberList | 得到当前租户会员列表，供拆分个人/单位会员 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L402-L405` |
| 5 | 仅在 L408 if (!CollectionUtils.isEmpty(personalMemberIds)) 成立时触发 | 个人会员分支：memberUserService.getByMemberIds 经 getContactUsersByMemberIds/getDelegateUserByMemberIds 查 xhy_member_user、xhy_user，逐用户 buildFollowByReq | xhy_member_user, xhy_user, followUpList | 为每个联系人/受托人构造 ZpMemberFollowUp | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L407-L417`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L869-L873` |
| 6 | 无条件（个人会员分支之后执行） | 单位会员分支：遍历 companyIds 逐个 buildFollowByReq(req, COMPANY, companyId, adminId, note) | companyIds, followUpList | 为单位会员追加跟进对象 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L419-L425` |
| 7 | 仅在 L427 if (!CollectionUtils.isEmpty(followUpList)) 成立时触发 | memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList) 批量写入 zp_member_follow_up | zp_member_follow_up | 批量新增跟进记录（id 由 SequenceUtils 生成） | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L427-L429` |
| 8 | 仅在 L449 if (CommonUtil.collectionIsNotNull(answerList)) 成立时触发 | 遍历 answerList 逐个调用 formService.saveAnswers(answer,false)，其内断言 recordId/shId/formId/answers 非空并做唯一性校验 | answerList, XhyFormAnswer | 为每条跟进记录保存动态表单答案 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L449-L453` |
| 9 | 仅在 L3254 if (exist.containsKey(entry.getKey())) 成立时触发 | saveAnswers 按页命中已有答案走 doUpdatePageAns：answerMapper.updateByExampleSelective 或 answerMapper.batchUpdateSelective 更新 xhy_form_answer | xhy_form_answer | 更新已有页答案行；前置断言或唯一性校验不通过抛 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| 10 | 仅在 L3254 else !(exist.containsKey(entry.getKey())) 成立时触发 | saveAnswers 按页未命中已有答案走 doAddPageAns：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers) 新增 xhy_form_answer | xhy_form_answer | 新增该页的表单答案行 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |

### 5.2 副作用汇总

- **db_write** `zp_member_follow_up`：memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList) 批量新增跟进记录（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L428`）
- **db_write** `xhy_form_answer`：saveAnswers 经 doAddPageAns/doUpdatePageAns 用 answerMapper.batchInsertSelectiveWithoutGeneratedKeys、batchUpdateSelective、updateByExampleSelective 写动态表单答案（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572`）
- **transaction** `zp_member_follow_up / xhy_form_answer`：MemberFollowServiceImpl.createByMember 与 FormServiceImpl.saveAnswers 均标注 @Transactional(rollbackFor=Exception.class)，写库失败整体回滚（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L393`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`）
- **redis** `FIELD_OPTION_COUNT:{fieldId}:{optionId}`：选项计数缓存：FormFieldReadSupport.fillOptionCounter 读取回填，dealOptionCounter 通过 redisUtil.incr 回补（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）
- **event** `UserPersonInfoSyncEvent`：仅在 updateUserInfo=true 时 SpringUtil.publishEvent 发布用户资料同步事件；本接口 saveAnswers 传 false，通常不触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）

### 5.3 边界条件与异常分支

- req.shId 为空 → 返回 HTTP 200、业务码 447（协会ID不能为空）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396`）
- req.typeId 为空 → 返回 HTTP 200、业务码 447（跟进类型不能为空！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L654`）
- 跟进类型不存在或已逻辑删除 → 返回 HTTP 200、业务码 447（跟进类型不存在！）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L656`）
- saveAnswers 的 recordId/shId/formId/answers 为空 → 返回 HTTP 200、业务码 447（recordId不能为空！/shId不能为空！/formId不能为空！/表单答案不能为空！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3235`）
- 表单字段唯一性校验不通过（重复提交同一表单） → 返回 HTTP 200、业务码 447（您已提交，请勿重复提交）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3238-L3240`）
- 选项计数已满（diff < 0 且 Redis 计数不足） → 返回 HTTP 200、业务码 447（选项：X，数量已满！）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`）
- memberIds 为空或全部会员均属于其他租户 → followUpList 与 answerList 为空，不写任何数据，仍返回 HTTP 200、业务码 0（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L402-L405`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L427-L429`）
- @RequestUser 上下文注入缺失（无法解析当前管理员 userId） → 返回 HTTP 200、业务码 426（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- memberQueryService.getByIds 对 xhy_member 的查询未出现在 dbOps 静态事实，过滤细节依据源码切片推断。
- checkUniqueField/doAddPageAns/doUpdatePageAns 源码已截断，按页写入细节依据静态 dbOps 推断。
- 成员联系人/受托人查询为动态 XML（foreach/if），实际 SQL 条件未完全展开。
- updateUserInfoByAnswers 的用户资料同步事件仅在 updateUserInfo=true 时发布，本接口传 false。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `write` (DML) | `zp_member_follow_up` | L427 if (!CollectionUtils.isEmpty(followUpList)) | `memberFollowUpMapper.batchInsertSelectiveWithoutGeneratedKeys(followUpList)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L428` |
| `read` (SELECT) | `xhy_member_follow_type` | 无条件 | `memberFollowTypeMapper.selectByPrimaryKeyWithTenant(typeId,shId)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L655` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_member_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L870` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_member` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L869 if (userType == null) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L871` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_user` | L875 if (userType == 1) | `memberUserMapper.getDelegateUserByMemberIds(memberIds,null,1,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L876` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L376-387` |
| `read` (SELECT) | `xhy_member_user` | L408 if (!CollectionUtils.isEmpty(personalMemberIds)) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_user` | L408 if (!CollectionUtils.isEmpty(personalMemberIds)) | `memberUserMapper.getContactUsersByMemberIds(memberIds,null,null,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L878` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberUserMapper.xml#L363-375` |
| `read` (SELECT) | `xhy_form_answer` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_global_form_config` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(req.getShId() == null,"协会ID不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L396` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(shId == null,"协会ID不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L653` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(typeId == null,"跟进类型不能为空！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L654` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | - | `AssertUtils.error(followType == null \|\| Boolean.TRUE.equals(followType.getDeleted()),"跟进类型不存在！")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L656` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L449 if (CommonUtil.collectionIsNotNull(answerList)) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L393`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/53 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.admin.controller.AdminMemberFollowController#create(com.shy.db.vo.MemberFollowReqVo,java.lang.Long)` → `xhy-api/src/main/java/com/shy/admin/controller/AdminMemberFollowController.java#L79-L84`
- `[L1 service]` `com.shy.db.service.impl.MemberFollowServiceImpl#createByMember(com.shy.db.vo.MemberFollowReqVo,java.lang.Long)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L387-L455`
- `[L2 service]` `com.shy.db.service.impl.MemberFollowServiceImpl#requireType(java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L649-L658`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldPropertyAnswer(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1436-L1442`
- `[L2 service]` `com.shy.db.service.impl.MemberQueryServiceImpl#getByIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberQueryServiceImpl.java#L49-L58`
- `[L2 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIds(java.util.List)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L881-L884`（条件：`L408 if (!CollectionUtils.isEmpty(personalMemberIds))`）
- `[L2 service]` `com.shy.db.service.impl.MemberFollowServiceImpl#buildFollowByReq(com.shy.db.vo.MemberFollowReqVo,com.shy.common.enums.MemberFollowTypeEnum,java.lang.Long,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberFollowServiceImpl.java#L457-L478`（条件：`L408 if (!CollectionUtils.isEmpty(personalMemberIds))`）
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`（条件：`L449 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldPropertyAnswer(java.util.List,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1444-L1447`
- `[L3 service]` `com.shy.db.service.impl.MemberUserServiceImpl#getByMemberIds(java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberUserServiceImpl.java#L863-L879`（条件：`L408 if (!CollectionUtils.isEmpty(personalMemberIds))`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L408 if (!CollectionUtils.isEmpty(personalMemberIds))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#checkUniqueField(java.lang.Integer,java.lang.Long,java.lang.Long,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4411-L4445`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getAnsByRecordId(java.lang.Integer,java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1213-L1231`（条件：`L449 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#fillAnswerFields(java.lang.Integer,java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3266-L3285`（条件：`L449 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#dealSubFormAnswer(java.util.List,java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3287-L3299`（条件：`L449 if (CommonUtil.collectionIsNotNull(answerList))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doUpdatePageAns(java.util.List,java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3498-L3552`（条件：`L3254 if (exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#doAddPageAns(java.util.List,com.shy.db.entity.XhyFormAnswer,java.lang.Long,java.util.Map)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3301-L3310`（条件：`L3254 else !(exist.containsKey(entry.getKey()))`）
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#updateUserInfoByAnswers(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5186-L5222`（条件：`L3260 if (updateUserInfo)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#propertyKey(java.util.Map,com.shy.common.bo.FormFieldBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1457-L1460`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#propertyValue(java.util.Map,com.shy.common.bo.FormFieldBo)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1449-L1455`
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L408 if (!CollectionUtils.isEmpty(personalMemberIds))`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getCheckUniqueFields(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L238-L243`（条件：`L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0)`）
