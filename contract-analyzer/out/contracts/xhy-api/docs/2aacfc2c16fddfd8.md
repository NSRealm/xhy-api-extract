# `POST /mina/wx/cert/updateMemberCert` — 修改会员证书

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `2aacfc2c16fddfd8` |
| 声明路径模板 | `/${minaCp.name}/wx/cert/updateMemberCert` |
| 解析后路径 | `/mina/wx/cert/updateMemberCert` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxCertController#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L133-L139` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：230） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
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
| `body` | `memberCert` | `com.shy.db.dto.MemberCertDto` | 是 | - |  |

#### 请求对象展开：`memberCert` (`com.shy.db.dto.MemberCertDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 是 | NotNull |  |
| `certId` | `java.lang.Integer` | 是 | NotNull |  |
| `companyId` | `java.lang.Long` | 否 | - |  |
| `memberCertId` | `java.lang.Long` | 是 | NotNull |  |
| `results` | `java.util.List<com.shy.db.bo.CertPermitBo>` | 否 | - |  |
| `results[].permitId` | `java.lang.Long` | 否 | - |  |
| `results[].levelId` | `java.lang.Long` | 否 | - |  |
| `results[].answer` | `java.lang.String` | 否 | - |  |
| `results[].memberCertId` | `java.lang.Long` | 否 | - |  |
| `results[].fieldName` | `java.lang.String` | 否 | - |  |
| `results[].permitName` | `java.lang.String` | 否 | - |  |
| `results[].permitLevel` | `java.lang.String` | 否 | - |  |
| `results[].defaultValue` | `java.lang.String` | 否 | - |  |
| `results[].type` | `java.lang.Integer` | 否 | - |  |
| `results[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `results[].levels` | `java.util.List<com.shy.common.vo.CertPermitLevel>` | 否 | - |  |
| `results[].levels[].id` | `java.lang.Long` | 否 | - |  |
| `results[].levels[].permitId` | `java.lang.Long` | 否 | - |  |
| `results[].levels[].level` | `java.lang.String` | 否 | - |  |
| `results[].levels[].fee` | `java.math.BigDecimal` | 否 | - |  |
| `results[].levels[].value` | `java.lang.Double` | 否 | - | 登记值 |
| `results[].levels[].pageId` | `java.lang.Integer` | 否 | - | 证书等级对应的底板，多个底板用“,”隔开 |
| `results[].levels[].sortOrder` | `java.lang.Integer` | 否 | - |  |
| `results[].levels[].createTime` | `java.util.Date` | 否 | - |  |
| `results[].levels[].updateTime` | `java.util.Date` | 否 | - |  |
| `results[].levels[].deleted` | `java.lang.Boolean` | 否 | - |  |
| `results[].levels[].pageName` | `java.lang.String` | 否 | - |  |
| `results[].hidden` | `java.lang.Boolean` | 否 | - |  |
| `results[].must` | `java.lang.Boolean` | 否 | - |  |
| `results[].publicShow` | `java.lang.Boolean` | 否 | - |  |
| `results[].certOwn` | `java.lang.String` | 否 | - |  |
| `answers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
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
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（53 处） |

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
      "type": [
        "string",
        "null"
      ],
      "x-javaType": "java.lang.Long",
      "x-jacksonRule": "CustomLongSerializer"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：小程序端会员证书修改接口，@Idempotent 幂等与 @Validated(Update.class) 请求体校验，/mina/** 匿名准入/Bearer 认证并由 @RequestUser 注入 userId。核心 @Transactional：先读 zp_cert、zp_member_cert、xhy_cert_audit 校验，再更新 zp_member_cert；已颁发证书走审核流程写 xhy_member_cert_change、xhy_cert_change_result、xhy_form_answer、xhy_process、xhy_process_log 等，并发证书通知事件。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | certMapper.selectByPrimaryKeyWithTenant(certId,shId) 读 zp_cert，memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId,shId) 读 zp_member_cert；缺失或归属不符抛 447 | zp_cert, zp_member_cert | 校验失败 HTTP 200、业务码 447；通过则继续 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L264-L271`, `xhy-common/src/main/java/com/shy/common/config/SecurityConfig.java#L66-L95` |
| 2 | 仅在 L275 if (certDto.getChangeId() != null) 成立时触发 | memberCertChangeMapper.selectByPrimaryKeyWithTenant(changeId,shId) 读 xhy_member_cert_change；certAuditMapper.selectByExampleLimitOne(example) 读 xhy_cert_audit 审核配置 | xhy_member_cert_change, xhy_cert_audit | 申请不存在或不属于该证书返回业务码 447；无审核配置抛“证书暂不支持修改！” | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L276-L288`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| 3 | 仅在 L295 if (!operateByAdmin) 成立时触发 | 置 auditStatus=0 后 memberCertMapper.updateByPrimaryKeySelective(memberCert) 更新 zp_member_cert；awardStatus=1 时调用 startProcess 进入审核流程 | zp_member_cert | 更新成功；awardStatus=1 继续流程，否则 HTTP 200、业务码 0 返回证书 id | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L295-L306` |
| 4 | 仅在 L463 if (changeId == null) 成立时触发 | addMemberCertChangeRecord 内 certChangeResultMapper.insertSelective(certChangeResult) 插 xhy_cert_change_result、memberCertChangeMapper.insertSelective(change) 插 xhy_member_cert_change，operateType=2 时补插审核结果 | xhy_cert_change_result, xhy_member_cert_change | 生成新 changeId 并回写 certDto | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90` |
| 5 | 仅在 L463 else !(changeId == null) 成立时触发 | updateMemberCertChangeAuditResult 内 memberCertChangeMapper.selectByPrimaryKey(changeId) 校验后，updateByPrimaryKeySelective 更新 xhy_cert_change_result 与 xhy_member_cert_change 待审核快照 | xhy_cert_change_result, xhy_member_cert_change | 驳回重提快照覆盖成功；记录缺失抛 447 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112` |
| 6 | 仅在 L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) 成立时触发，写库受 L3254 if (exist.containsKey(entry.getKey())) 控制 | formService.saveAnswers 保存答案：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(L3456)、updateByExampleSelective(L3564)、batchUpdateSelective(L3572) 写 xhy_form_answer | xhy_form_answer | 答案按字段存在与否分别插入或更新；recordId/shId/formId/answers 为空抛 447 | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| 7 | 仅在 L477 if (change.getProcessId() == null) 成立时触发 | processApplicationService.start 启动审核流程：processMapper.insertSelective(process) 写 xhy_process、processLogMapper.insertSelective(processLog) 写 xhy_process_log，并回写 change.processId | xhy_process, xhy_process_log, xhy_member_cert_change | 流程实例与日志落库、change.processId 回填；已存在流程则改走 audit 重提 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| 8 | 仅在 L674 if (exist != null) 成立时触发（否则走 L674 else !(exist != null) 插入） | memberCertAttachMapper.selectByPrimaryKey(memberCert.getId()) 读 zp_member_cert_attach，存在则 updateByPrimaryKeySelective(exist)，否则 insertSelective(exist) | zp_member_cert_attach | 证书附件记录更新或新增 | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| 9 | 仅在 L53 if (CollUtil.isNotEmpty(nodes)) 成立时触发 | 流程回调 ProjectDeclareProcessCallback 调用 DeclareClient.getRecordById 远程读取申报记录，路径 /admin/declaration/server/getRecordById | DeclareClient.getRecordById, /admin/declaration/server/getRecordById | 远程返回申报记录供流程回调使用，失败处理未在闭包内展开 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

### 5.2 副作用汇总

- **db_write** `zp_member_cert`：memberCertMapper.updateByPrimaryKeySelective(memberCert)(L298) 与 memberCertMapper.updateByPrimaryKey(memberCert)(L346)（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L298`）
- **db_write** `xhy_member_cert_change`：memberCertChangeMapper.insertSelective(change)(L90)、updateByPrimaryKeySelective(change)(L112/L484)（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90`）
- **db_write** `xhy_cert_change_result`：certChangeResultMapper.insertSelective(L76/L87) 与 updateByPrimaryKeySelective(L109)（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76`）
- **db_write** `xhy_form_answer`：answerMapper.batchInsertSelectiveWithoutGeneratedKeys(L3456)、updateByExampleSelective(L3564)、batchUpdateSelective(L3572)（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`）
- **db_write** `xhy_process`：processMapper.insertSelective(L45)、updateByPrimaryKeySelective(L75)、updateByExampleSelective(L93)（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45`）
- **db_write** `xhy_process_log`：processLogMapper.insertSelective(processLog)(L40)（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40`）
- **db_write** `xhy_no_rule`：certNoMapper.batchUpdateSelective(L447)、noRuleMapper.incrCurrentValue(L57)，仅管理端编号生成路径（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L57`）
- **db_write** `xhy_no_job_level_config`：incrJobLevelCurrentValue(L118)、incrTagCurrentValue(L135)、insertSelective(config)(L97)、incrBranchCurrentValue(L100)（`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L118`）
- **db_write** `zp_member_cert_attach`：memberCertAttachMapper.updateByPrimaryKeySelective(exist)(L679)/insertSelective(exist)(L690)（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679`）
- **outbound_feign** `DeclareClient.getRecordById (/admin/declaration/server/getRecordById)`：流程回调 ProjectDeclareProcessCallback 远程调用 xhy-declare 申报记录接口（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54`）
- **transaction** `CertServiceImpl/MemberCertLifecycleSupport 等 @Transactional 边界`：@Transactional(rollbackFor=Exception.class) 覆盖更新、快照、表单与流程写入；编号分配为 REQUIRES_NEW（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L361`）
- **event** `MemberCertWxNotifyEvent / MemberCertOfferBindEvent / 流程事件`：更新后按条件发布证书通知(L352)与 offer 绑定事件(L512)，流程引擎发布节点与审批结果事件（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L352`）
- **redis** `表单选项计数键 FIELD_OPTION_COUNT`：RedisUtil.get/incr 读写表单选项计数，仅计数选项场景触发（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`）

### 5.3 边界条件与异常分支

- certId 对应证书不存在 → HTTP 200、业务码 447，文案“未找到证书信息！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L265-L266`）
- memberCert 为空、已删除或 certId 与入参不一致 → HTTP 200、业务码 447，文案“未找到可修改的证书记录！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L269-L271`）
- 携带 changeId 但申请记录不存在、已删除或不属于该证书记录 → HTTP 200、业务码 447，文案“未找到可修改的申请记录！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L277-L279`）
- 小程序端（operateByAdmin=false）未查到审核配置 certAudit → HTTP 200、业务码 447，文案“证书暂不支持修改！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L287-L288`）
- 证书编号已存在且该证书未开启唯一性校验 → HTTP 200、业务码 447，文案“保存失败，证书编号已存在！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L329-L330`）
- 解析出的证书表单字段列表为空 → HTTP 200、业务码 447，文案“证书字段信息不能为空！”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L366-L367`）
- @RequestUser 上下文用户注入缺失（NoAuthorityException） → HTTP 200、业务码 426，上下文注入缺失（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/config/RequestUserResolver.java#L31-L70`）
- 驳回重提时待审核快照或审核记录缺失 → HTTP 200、业务码 447，文案“未找到审核记录”或“未找到待审核快照”（`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L97`, `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L104`）

### 5.4 静态不可判定 / 待核实项

- 闭包含 227 个方法仅保留 24 个切片，startProcess、saveAnswers 与流程引擎内部细节未展开，步骤顺序依据调用链推断。
- 控制器固定传 operateByAdmin=false，xhy_no_rule、xhy_no_job_level_config 编号写入仅在管理端路径可达，本接口不可达。
- zp_member_cert_attach 附件更新/插入的调用点上下文未展开，触发时机无法静态确认。
- DeclareClient.getRecordById 由流程回调触发，具体节点类型与失败重试策略未展开。
- @Idempotent 幂等键生成与锁释放细节未展开，仅确认注解存在。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `zp_member_cert` | 无条件 | `memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L268` |
| `read` (SELECT) | `xhy_member_cert_change` | L275 if (certDto.getChangeId() != null) | `memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(),certDto.getShId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L276` |
| `write` (DML) | `zp_member_cert` | L295 if (!operateByAdmin) | `memberCertMapper.updateByPrimaryKeySelective(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L298` |
| `write` (DML) | `zp_member_cert` | 无条件 | `memberCertMapper.updateByPrimaryKey(memberCert)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L346` |
| `read` (SELECT) | `zp_cert` | 无条件 | `certMapper.selectByPrimaryKeyWithTenant(certId,shId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L800` |
| `read` (SELECT) | `xhy_cert_audit` | L275 if (certDto.getChangeId() != null) | `certAuditMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L77` |
| `read` (SELECT) | `xhy_member_cert_change` | L461 if (certAudit != null) | `memberCertChangeMapper.selectByPrimaryKey(changeId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L476` |
| `write` (DML) | `xhy_member_cert_change` | L477 if (change.getProcessId() == null) | `memberCertChangeMapper.updateByPrimaryKeySelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L484` |
| `read` (SELECT) | `zp_member_cert` | L324 if (StringUtils.isNotBlank(memberCert.getCertNo())) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L787` |
| `write` (DML) | `xhy_cert_change_result` | L463 if (changeId == null) | `certChangeResultMapper.insertSelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L76` |
| `write` (DML) | `xhy_cert_change_result` | L78 if (operateType == 2) | `certChangeResultMapper.insertSelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L87` |
| `write` (DML) | `xhy_member_cert_change` | L463 if (changeId == null) | `memberCertChangeMapper.insertSelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L90` |
| `read` (SELECT) | `xhy_member_cert_change` | L463 else !(changeId == null) | `memberCertChangeMapper.selectByPrimaryKey(changeId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L96` |
| `write` (DML) | `xhy_cert_change_result` | L463 else !(changeId == null) | `certChangeResultMapper.updateByPrimaryKeySelective(certChangeResult)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L109` |
| `write` (DML) | `xhy_member_cert_change` | L463 else !(changeId == null) | `memberCertChangeMapper.updateByPrimaryKeySelective(change)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L112` |
| `read` (SELECT) | `zp_member_cert` | L699 if (cert.getType() == 1) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L761` |
| `read` (SELECT) | `zp_member_cert` | L699 else !(cert.getType() == 1) | `memberCertMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L750` |
| `read` (SELECT) | `zp_member_cert` | L78 if (operateType == 2) | `memberCertMapper.selectByPrimaryKey(mcId)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L136` |
| `read` (SELECT) | `zp_cert` | L78 if (operateType == 2) | `certMapper.selectByPrimaryKey(memberCert.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L138` |
| `read` (SELECT) | `xhy_cert_change_result` | L463 else !(changeId == null) | `certChangeResultMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L121` |
| `read` (SELECT) | `xhy_form_answer` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `write` (DML) | `xhy_process` | L477 if (change.getProcessId() == null) | `processMapper.insertSelective(process)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L45` |
| `read` (SELECT) | `zp_member_cert_attach` | 无条件 | `memberCertAttachMapper.selectByPrimaryKey(memberCert.getId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L672` |
| `write` (DML) | `zp_member_cert_attach` | L674 if (exist != null) | `memberCertAttachMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L679` |
| `write` (DML) | `zp_member_cert_attach` | L674 else !(exist != null) | `memberCertAttachMapper.insertSelective(exist)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L690` |
| `read` (SELECT) | `zp_cert` | L642 if (memberCert.getExpireTime() == null) | `certMapper.selectByPrimaryKey(memberCert.getCertId())` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L651` |
| `read` (SELECT) | `xhy_form_field` | L382 if (certNoField == null) | `fieldMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L106` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_process_node` | L477 if (change.getProcessId() == null) | `processNodeMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1418` |
| `write` (DML) | `xhy_process_log` | L477 if (change.getProcessId() == null) | `processLogMapper.insertSelective(processLog)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessLogSupport.java#L40` |
| `read` (SELECT) | `xhy_process` | L477 else !(change.getProcessId() == null) | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | L477 else !(change.getProcessId() == null) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_no_rule` | L373 if (StringUtils.isBlank(memberCert.getCertNo())) | `certNoMapper.selectByExample(example)` | `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoServiceImpl.java#L470` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/getRecordById` | `MATCHED` | L53 if (CollUtil.isNotEmpty(nodes)) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/callback/ProjectDeclareProcessCallback.java#L54` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L265 if (cert == null) | `new ValidateException("未找到证书信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L266` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L269 if (memberCert == null \|\| Boolean.TRUE.equals(memberCert.getDeleted()) \|\| !memberCert.getCertId().equals...) | `new ValidateException("未找到可修改的证书记录！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L271` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L277 if (certChange == null \|\| Boolean.TRUE.equals(certChange.getDeleted()) \|\| !memberCert.getId().equals(cer...) | `new ValidateException("未找到可修改的申请记录！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L279` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L287 if (!operateByAdmin && certAudit == null) | `new ValidateException("证书暂不支持修改！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L288` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L329 if (!cert.getIsOnlyOne()) | `new ValidateException("保存失败，证书编号已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L330` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L366 if (results.isEmpty()) | `new ValidateException("证书字段信息不能为空！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L367` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L701 if (StringUtils.isBlank(companyName)) | `new ValidateException("单位名称必填！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L702` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L705 if (exist != null) | `new ValidateException("证书单位名称已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L707` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L711 if (StringUtils.isBlank(idCard)) | `new ValidateException("身份证号码必填！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L712` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L715 if (exist != null) | `new ValidateException("证书身份证号码已存在！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L717` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L463 else !(changeId == null) | `AssertUtils.error(change == null \|\| Boolean.TRUE.equals(change.getDeleted()),"未找到审核记录")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L97` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L463 else !(changeId == null) | `AssertUtils.error(change.getAuditResultId() == null,"未找到待审核快照")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L98` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L463 else !(changeId == null) | `AssertUtils.error(certChangeResult == null,"未找到待审核快照")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L104` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L78 if (operateType == 2) | `AssertUtils.error(memberCert == null,"未找到证书信息！")` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L137` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 if (change.getProcessId() == null) | `AssertUtils.error(startNode == null,"没有找到开始节点，请联系秘书处检查流程配置！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L621` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L53 if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) | `new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L54` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 if (change.getProcessId() == null) | `AssertUtils.error(nextNodeId == null,"下一个节点未找到，请联系秘书处检查流程设置！nodeId={}",node.getId())` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L70` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(process == null,"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L523` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(),process.getShId()),"流程不存在！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L524` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(curNode == null,"未找到当前节点！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L531` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()),"流程已结束，不能再审批！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L533` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(auditDto.getUserId() == null \|\| auditDto.getUserId() <= 0,"请输入操作人信息")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L542` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()),"与流程所处节点不匹配，请检查是否重复提交！")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L543` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L477 else !(change.getProcessId() == null) | `AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()),"节点类型错误")` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L545` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L361`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1474`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L262`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55`), `@Transactional` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L386`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L111`), `@Transactional` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessPipelineEngine.java#L44`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3042`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L52`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L113`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L130`), `@Transactional` (`xhy-biz/xhy-biz-no/src/main/java/com/shy/db/service/impl/XhyNoRuleAllocator.java#L75`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L352`); `publishEvent` (`xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L512`); `publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessTerminationService.java#L47`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L171`); `publishEvent` (`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessNodeTransition.java#L167`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/230 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxCertController#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Long)` → `xhy-api/src/main/java/com/shy/wx/controller/WxCertController.java#L133-L139`
- `[L1 service]` `com.shy.db.service.impl.CertServiceImpl#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertServiceImpl.java#L355-L364`
- `[L2 service]` `com.shy.db.service.impl.MemberCertServiceImpl#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertServiceImpl.java#L1473-L1477`
- `[L3 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#updateMemberCert(com.shy.db.dto.MemberCertDto,java.lang.Boolean,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L262-L358`
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#getCertByIdAndShId(java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L796-L801`
- `[L4 service]` `com.shy.db.service.impl.CertAuditServiceImpl#getByCertId(java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/CertAuditServiceImpl.java#L73-L78`（条件：`L275 if (certDto.getChangeId() != null)`）
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#startProcess(com.shy.db.dto.MemberCertDto,com.shy.db.entity.XhyCertAudit)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L460-L489`（条件：`L301 if (memberCert.getAwardStatus() == 1)`）
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#resolveFormFields(com.shy.db.dto.MemberCertDto)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L360-L363`
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#applyMemberCertFormFields(java.util.List,com.shy.db.entity.ZpMemberCert,java.util.Date)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L365-L423`
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#checkMemberCertOnlyOne(com.shy.db.entity.ZpMemberCert,com.shy.db.entity.ZpCert)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L694-L720`
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#getMemberCertByCertNo(java.lang.Integer,java.lang.String,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L778-L788`（条件：`L324 if (StringUtils.isNotBlank(memberCert.getCertNo()))`）
- `[L4 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#publishOfferBindIfPresent(com.shy.db.dto.MemberCertDto,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L510-L514`
- `[L5 component]` `com.shy.db.service.support.MemberCertChangeWriteSupport#addMemberCertChangeRecord(java.lang.Integer,java.lang.Integer,com.shy.db.dto.MemberCertDto)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L55-L92`（条件：`L463 if (changeId == null)`）
- `[L5 component]` `com.shy.db.service.support.MemberCertChangeWriteSupport#updateMemberCertChangeAuditResult(java.lang.Long,com.shy.db.dto.MemberCertDto)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertChangeWriteSupport.java#L94-L113`（条件：`L463 else !(changeId == null)`）
- `[L5 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#getFormAnswers(com.shy.db.dto.MemberCertDto,com.shy.db.entity.XhyCertAudit)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L491-L502`（条件：`L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`（条件：`L471 if (CollUtil.isNotEmpty(certDto.getFormAnswers()))`）
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#start(com.shy.common.process.dto.StartProcessRequest)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L383-L417`（条件：`L477 if (change.getProcessId() == null)`）
- `[L5 service]` `com.shy.db.process.pipeline.ProcessApplicationService#audit(com.shy.common.process.dto.ProcessAuditDto)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L105-L128`（条件：`L477 else !(change.getProcessId() == null)`）
- `[L5 component]` `com.shy.db.service.support.MemberCertFormFieldSupport#resolveFormFields(com.shy.db.dto.MemberCertDto)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/support/MemberCertFormFieldSupport.java#L34-L39`
- `[L5 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#fieldMapping(com.shy.db.entity.ZpMemberCert,java.util.List)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L622-L648`
- `[L5 service]` `com.shy.db.cert.spi.CertNoGenerateSpiImpl#genCertNo(java.lang.Integer,java.util.List,java.lang.Integer)` → `xhy-biz/xhy-biz-no/src/main/java/com/shy/db/cert/spi/CertNoGenerateSpiImpl.java#L28-L31`（条件：`L373 if (StringUtils.isBlank(memberCert.getCertNo()))`）
- `[L5 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByProperty(java.lang.Integer,java.lang.Long,java.lang.String)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1586-L1590`（条件：`L382 if (certNoField == null)`）
- `[L5 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`
- `[L5 component]` `com.shy.db.service.impl.MemberCertLifecycleSupport#getMemberCertByCompanyName(java.lang.Integer,java.lang.String,java.lang.Long)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/impl/MemberCertLifecycleSupport.java#L753-L762`（条件：`L699 if (cert.getType() == 1)`）
