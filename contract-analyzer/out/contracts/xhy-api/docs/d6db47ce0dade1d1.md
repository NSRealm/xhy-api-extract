# `POST /mina/wx/user/updateCompanyInfoNew` — 修改单位信息

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `d6db47ce0dade1d1` |
| 声明路径模板 | `/${minaCp.name}/wx/user/updateCompanyInfoNew` |
| 解析后路径 | `/mina/wx/user/updateCompanyInfoNew` |
| 访问边界 | 会员端 Bearer 令牌（<5.8 老租户兼容匿名） |
| 处理方法 | `com.shy.wx.controller.WxUserOldApiController#updateCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L237-L244` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：67） |
| 路径占位符 | `${minaCp.name}` → `mina` (external-nacos-inferred) |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 10 | `authentication` | `tenant.dev-inner-access-auth` | dev 环境内网调试专用：无 Authorization 头时按请求参数 shId 构造内部超管主体（principalType=ADMIN(1)、isAdmin=SUPER_ADMIN(3)、userId=null/0L）写入 SecurityContext，跳过 Bearer 令牌认证，同时可穿透 /admin/**、/minaAdmin/**、/superAdmin/** 的 PrincipalTypeFilter；但不写入 Redis 会话，直接查 Redis 的组件（如 TenantShIdInterceptor）仍不识别。 |
| 20 | `authentication` | `auth.bearer-token` | 除白名单外的所有接口都要求已认证（anyRequest().authenticated()）。令牌从 Authorization 头读取，格式必须为 "Bearer <token>"，到 Redis 读取会话（XhyPrincipal：shId、用户、主体类型、isAdmin）。租户只认会话里的 shId，Z-TOKEN 头不再参与。 |
| 28 | `authentication` | `auth.mina-anonymous` | 会员端接口（${minaCp.name} 前缀，生产为 mina）原则上需要登录；仅游客只读接口和老版本租户允许匿名。 |
| 40 | `bodyRewrite` | `body.request-body-cache` | 在 Spring Security 过滤链之后、MVC 拦截器之前，使用 CachedJsonRequestWrapper 包装满足条件的 POST/PUT/PATCH 请求，使 JSON 请求体可重复读取，并将 JSON 顶层字段或数组索引合并进 request.getParameterMap() 供验签拦截器与异常日志采参使用。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 90 | `other` | `aop.log-info-init` | 在匹配控制器方法执行前将客户端 IP（IpUtil.getClientIp()）写入 SLF4J MDC 的 ip 键，方法结束（含异常）后清空整个线程 MDC；不拦截请求，不修改请求或响应。 |
| 95 | `other` | `aop.api-timing` | 对 Bean 名以 Controller 结尾的接口记录执行耗时日志（按 URI 限频每分钟 1 次），并在 /admin 前缀接口调用前自动为管理端 Bearer 令牌续期；不改变正常返回值，但若续期访问 Redis 抛未捕获异常会中断请求。 |
| 95 | `other` | `mybatis.datasource-rw-routing` | 在 xhy-api、xhy-super-admin、xhy-open-api 调用 com.shy..*.service.* 公有方法时，按 @DataSource 注解与方法名前缀自动将当前线程数据库查询路由到主库（WRITE）或只读从库（READ），调用结束或抛异常时清理 ThreadLocal；读接口若命中从库可能存在主从复制延迟。 |
| 110 | `audit` | `aop.op-log` | 在目标方法执行前对比并记录会员/用户/单位/表单字段的修改明细到 zp_user_modify_log 与 zp_user_log_detail，并为被切方法开启数据库事务；对表单单字段更新分支同步校验非管理员修改联系人权限，不满足则阻断请求。 |
| 150 | `other` | `mybatis.update-time-autofill` | 在带数据库的 5 个服务中执行 MyBatis UPDATE 语句前，反射调用参数对象的 setUpdateTime(new Date())（忽略大小写）自动刷新更新时间，异常被静默忽略；注意 SQL 层无自动租户隔离拦截器，租户条件需由业务查询显式携带。 |
| 151 | `audit` | `mybatis.slow-sql-log` | 对非 batch 前缀的 MyBatis 查询/更新统计耗时，超过 1000ms 时拼装带实参值的完整 SQL 与当前请求 URI（若存在 HTTP 上下文）输出 ERROR 日志，不改变接口返回值或业务行为。 |
| 160 | `other` | `meta.api-deprecated` | 仅作弃用版本元数据声明（@Retention(RUNTIME)），当前仓库中没有任何运行时组件消费该注解，不会拒绝调用、不会修改响应头或业务码。 |
| 195 | `other` | `serialization.jackson-global` | 全局定制 JSON 与 Query/Form 参数序列化规则：Long/long 除字段名为 total 外一律序列化为字符串；Double（包装类）四舍五入保留 2 位小数；Date 响应按 yyyy-MM-dd HH:mm:ss 输出、请求支持毫秒时间戳与 8 种日期格式且解析失败静默置 null；LocalDate 响应 yyyy-MM-dd、请求支持 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd 且失败置 null；Boolean（包装类）仅 \"1\"/\"true\" 为 true；保留 null 字段并忽略未知请求属性。 |
| 199 | `other` | `response.envelope` | 全仓 HTTP 接口主要通过 ResponseUtil（返回 HashMap<String, Object>）或 ApiResult<T>（POJO，固定含 errno/errmsg/data 三字段）输出统一 JSON 信封，errno=0 表示成功，非 0 表示失败；极少数第三方回调（如微信支付/企微/文件下载）直接返回纯文本、XML 或二进制流。 |

## 3. 请求契约

### 3.1 调用方入参

| 位置 | 线格式名 | Java 类型 | 调用方必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- | --- |
| `body` | `companyFormDto` | `com.shy.common.dto.bizForm.CompanyFormDto` | 是 | - |  |
| `queryOrForm` | `op` | `java.lang.String` | 否 | `compAdmin` |  |

#### 请求对象展开：`companyFormDto` (`com.shy.common.dto.bizForm.CompanyFormDto`)

| 字段 | 类型 | 必填 | 校验注解 | 说明 |
| --- | --- | --- | --- | --- |
| `shId` | `java.lang.Integer` | 否 | - |  |
| `companyId` | `java.lang.Long` | 否 | - |  |
| `adminId` | `java.lang.Long` | 否 | - |  |
| `password` | `java.lang.String` | 否 | - |  |
| `companyName` | `java.lang.String` | 否 | - |  |
| `companyType` | `java.lang.String` | 否 | - |  |
| `registerTime` | `java.util.Date` | 否 | - |  |
| `logoPic` | `java.lang.String` | 否 | - |  |
| `corpName` | `java.lang.String` | 否 | - |  |
| `corpMobile` | `java.lang.String` | 否 | - |  |
| `corpIdCard` | `java.lang.String` | 否 | - |  |
| `creditCode` | `java.lang.String` | 否 | - |  |
| `companyPhone` | `java.lang.String` | 否 | - |  |
| `mainProduct` | `java.lang.String` | 否 | - |  |
| `companyWebsite` | `java.lang.String` | 否 | - |  |
| `wxPublicAccount` | `java.lang.String` | 否 | - |  |
| `publicCharity` | `java.lang.String` | 否 | - |  |
| `listedCode` | `java.lang.String` | 否 | - |  |
| `workPlace` | `java.lang.String` | 否 | - |  |
| `industryIds` | `java.util.List<java.lang.Integer>` | 否 | - |  |
| `totalAssets` | `java.lang.String` | 否 | - |  |
| `yearSale` | `java.lang.String` | 否 | - |  |
| `yearTaxes` | `java.lang.String` | 否 | - |  |
| `totalStaff` | `java.lang.String` | 否 | - |  |
| `businessLicense` | `java.lang.String` | 否 | - |  |
| `registerFund` | `java.lang.String` | 否 | - |  |
| `companyProduct` | `java.lang.String` | 否 | - |  |
| `companyBrief` | `java.lang.String` | 否 | - |  |
| `formAnswers` | `java.util.List<com.shy.common.bo.FormFieldBo>` | 否 | - |  |
| `formAnswers[].id` | `java.lang.Long` | 否 | - |  |
| `formAnswers[].shId` | `java.lang.Integer` | 是 | NotNull |  |
| `formAnswers[].pageId` | `java.lang.Long` | 是 | NotNull |  |
| `formAnswers[].formId` | `java.lang.Long` | 是 | NotNull | 配置关联主体的id，可能为活动、新闻、培训 |
| `formAnswers[].refForm` | `java.lang.Long` | 否 | - | 子表单类型使用，引用的formId |
| `formAnswers[].refId` | `java.lang.Long` | 否 | - | 引用的字段id，如果没有则是0 |
| `formAnswers[].fieldName` | `java.lang.String` | 是 | NotBlank | 题目名 |
| `formAnswers[].checkUnique` | `java.lang.Boolean` | 否 | - | 校验是否唯一 |
| `formAnswers[].modifyAudit` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers[].needCover` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers[].markExpired` | `java.lang.Boolean` | 否 | - | 名录列表是否标识"已过期"（仅日期字段生效） |
| `formAnswers[].columnWidth` | `java.lang.String` | 否 | - | 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关 |
| `formAnswers[].expertShow` | `java.lang.Boolean` | 否 | - |  |
| `formAnswers[].canExport` | `java.lang.Boolean` | 否 | - | 是否导出 |
| `formAnswers[].formParamLimit` | `com.shy.common.entity.FormParamLimit` | 否 | - | 参数限制文件上传限制{fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000MfileNum:"", 文件数量 0-9allowZip:"", 是否允许上传压缩limitLength:"" 输入框限定长度 0 - 128 \|\| 或数据库标准} |
| `formAnswers[].formParamLimit.openWatermark` | `java.lang.Boolean` | 否 | - | 图片上传字段水印配置 |
| `formAnswers[].formParamLimit.watermark` | `java.lang.String` | 否 | - |  |
| `formAnswers[].formParamLimit.watermarkType` | `java.lang.String` | 否 | - |  |
| `formAnswers[].formParamLimit.alloweUploadFileType` | `java.lang.String` | 否 | - | 文件上传格式 |
| `formAnswers[].formParamLimit.fileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `formAnswers[].formParamLimit.minFileSize` | `java.lang.Double` | 否 | - | 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M |
| `formAnswers[].formParamLimit.fileNum` | `java.lang.Integer` | 否 | - | 文件数量 0-9 |
| `formAnswers[].formParamLimit.numberType` | `java.lang.String` | 否 | - | 输入数字类型 |
| `formAnswers[].formParamLimit.imgScale` | `java.lang.String` | 否 | - | 图片上传比例限制 |
| `formAnswers[].formParamLimit.imgSource` | `java.lang.String` | 否 | - | 图片上传来源 |
| `formAnswers[].formParamLimit.decimalLength` | `java.lang.Integer` | 否 | - | 小数点位数 |
| `formAnswers[].formParamLimit.stepValue` | `java.lang.Double` | 否 | - | 数字输入框步进值 |
| `formAnswers[].formParamLimit.minFileNum` | `java.lang.Integer` | 否 | - | 最小文件数量 |
| `formAnswers[].formParamLimit.allowZip` | `java.lang.Boolean` | 否 | - | 是否允许上传压缩 |
| `formAnswers[].formParamLimit.allowDownloadTemplate` | `java.lang.Boolean` | 否 | - | 是否上传模板 |
| `formAnswers[].formParamLimit.limitLength` | `java.lang.Integer` | 否 | - | 输入框限定长度 0 - 128 \|\| 或数据库标准 |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 参数绑定或 @Valid/@Validated 校验失败（BindException/MethodArgumentNotValidException -> GlobeExceptionHandler#L62-L66） |
| `exception` | 200 | `447` | `application/json` | `json` | 业务校验/异常抛出（10 处） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：修改单位信息的会员端 POST 接口，路由 /mina/wx/user/updateCompanyInfoNew，入参 CompanyFormDto（自 3.2.3 起标记废弃），命中 /mina/** 匿名准入、Bearer 令牌或内网免登、请求签名防重放与 @OpLogAnnotation 变更日志等横切。控制器把 dto 直接交给 upsertCompanyInfo 事务：按 companyId 是否存在走更新或新建分支，写 xhy_company、zp_company_content、zp_member_industry，同步 xhy_user 与 xhy_form_answer 表单答案，并读写 Redis 表单选项计数。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求通过 /mina/** 匿名准入、Bearer/内网免登、签名防重放与 @OpLogAnnotation 横切后进入控制器 | 控制器 updateCompanyInfo 直接把 CompanyFormDto 传给 companyService.upsertCompanyInfo，转发至 CompanyWriteServiceImpl.upsertCompanyInfo | CompanyFormDto, companyService.upsertCompanyInfo | 进入带 @Transactional(rollbackFor=Exception.class) 的单位写入流程 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L237-L244`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171` |
| 2 | 无条件（前置校验通过后执行） | companyName 为空时抛 ValidateException("单位名称不能为空")；随后 companyQueryService.getExistByCompanyName 查询同租户同名单位（读 xhy_company） | companyName, xhy_company | 名称非空则继续，否则 HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L254-L259` |
| 3 | 仅在 L262 if (companyFormDto.getCompanyId() != null) 成立时触发（L270 密文不一致时才加密） | password 非空时 companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId()) 读 xhy_company 原密文比对，不一致则 AESUtil.aesEncrypt 加密回填 | xhy_company, AESUtil.aesEncrypt | 得到可直接写库的密码密文 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L262-L263`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L270-L272` |
| 4 | 仅在 L275 if (exist != null && !Objects.equals(exist.getId(), companyFormDto.getCompanyId())) 成立时触发 | 同名单位已存在且不是当前操作单位时抛 ValidateException("该单位已存在") | xhy_company | HTTP 200、业务码 447 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L275-L276` |
| 5 | 仅在 L274 if (companyFormDto.getCompanyId() != null) 成立时触发 | 更新分支构造 company 并调用 update(company)；update 内 companyMapper.selectByPrimaryKey(company.getId()) 读取 xhy_company 旧记录并 applyGeo 补齐经纬度 | xhy_company, update(company) | 得到 old 旧单位记录，供后续写库与名称变更同步 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L278-L283`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103-L105` |
| 6 | 仅在 L274 if (companyFormDto.getCompanyId() != null) 成立时触发（L110 按 content 是否为空分 insert/update） | companyContentMapper.insertSelective 或 updateByPrimaryKeySelective 写 zp_company_content，随后 companyMapper.updateByPrimaryKeySelective(company) 更新 xhy_company | zp_company_content, xhy_company | 单位内容表与单位主表落库 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109-L116` |
| 7 | 仅在 L117 if (company.getIndustryIds() != null) 成立时触发（adds 非空时 L71 批量插入） | updateOrInsertUserIndustry 用 memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys 新增、updateByExampleSelective 更新并删除被移除行业，写 zp_member_industry | zp_member_industry | 单位行业关系落库 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L71-L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| 8 | 仅在 L274 if (companyFormDto.getCompanyId() != null) 成立时触发 | syncOnCompanyNameChange 在名称变化时调用 companyMapper.updateStaffCompanyName 更新 xhy_user、updateRegistrationCompanyName 更新 xhy_form_answer | xhy_user, xhy_form_answer | 单位名称同步到员工用户与注册表单答案 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L177-L185` |
| 9 | 仅在 L287 if (exist == null) 成立时触发 | 新建单位：SequenceUtils.getLongSequence 生成 id 后调 insert(company)，companyMapper.insertSelective 写 xhy_company、companyContentMapper.insertSelective 写 zp_company_content，密码为空时 initCompanyPassword | xhy_company, zp_company_content | 新单位及内容行落库，companyFormDto 回填新 companyId | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L287-L293`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79-L84` |
| 10 | 仅在 L294 else !(exist == null) 成立时触发（companyId 为空的新建分支内） | 复用 exist.getId() 调 update(company)，按 L110/L116 分支更新 zp_company_content 与 xhy_company | xhy_company, zp_company_content | 已存在的同名单位被更新 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L294-L298` |
| 11 | 仅在 L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) 成立时触发（否则走 saveUserFieldAnswer 的 L3738 分支） | saveCompanyFormAnswer 以 formConfig.companyPool 为 formId 保存答案：saveAnswers/saveUserFieldAnswer 通过 insertSelective、updateByPrimaryKeySelective、batchInsert/batchUpdate 写 xhy_form_answer | xhy_form_answer, saveAnswers | 单位池表单答案写入或更新 | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L135-L148`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| 12 | 无条件（前置校验通过后执行） | 控制器返回 ResponseUtil.ok()，由统一响应包装为业务码 0 的 JSON 响应 | ResponseUtil.ok | HTTP 200、业务码 0 | `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L243` |

### 5.2 副作用汇总

- **db_write** `xhy_company`：companyMapper.insertSelective(company)（L287 新建分支）与 companyMapper.updateByPrimaryKeySelective(company)（L274 更新分支、initCompanyPassword 重置密码）（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116`）
- **db_write** `zp_company_content`：companyContentMapper.insertSelective(companyContent) 与 companyContentMapper.updateByPrimaryKeySelective(companyContent)（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114`）
- **db_write** `zp_member_industry`：memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds) 新增、updateByExampleSelective(memberIndustry,example) 更新、并删除被移除行业（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288`）
- **db_write** `xhy_user`：companyMapper.updateStaffCompanyName 把新单位名称同步到员工用户（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181`）
- **db_write** `xhy_form_answer`：companyMapper.updateStaffCompanyName/updateRegistrationCompanyName 同步表单答案；saveAnswers 的 insertSelective/updateByPrimaryKeySelective/batchInsert/batchUpdate 写答案（`xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456`）
- **event** `UserPersonInfoSyncEvent`：SpringUtil.publishEvent 发布人员信息同步事件（L3260 updateUserInfo 成立时）（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`）
- **redis** `Constants.FIELD_OPTION_COUNT`：RedisUtil.get/incr 读写表单选项计数缓存（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`）
- **transaction** `CompanyWriteServiceImpl`：@Transactional(rollbackFor=Exception.class) 包裹 upsertCompanyInfo/update/insert 与 FormServiceImpl.saveAnswers（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252`）

### 5.3 边界条件与异常分支

- 请求体 companyName 为空（StringUtils.isBlank） → 返回 HTTP 200、业务码 447，提示「单位名称不能为空」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L254-L255`）
- 同租户已存在同名单位且其 id 与 companyId 不同 → 返回 HTTP 200、业务码 447，提示「该单位已存在」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L275-L276`）
- update 入参 company 为 null 或 id 为 null → 返回 HTTP 200、业务码 447，提示「数据异常!」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L100-L101`）
- SequenceUtils.getLongSequence 检测到时钟回拨（nowTime < lastStamp） → 抛出 RuntimeException（Clock moved backwards. Refusing to generate id），由全局异常处理器返回错误响应（`xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L102-L103`）
- formAnswers 非空但 recordId、shId、formId 或 answers 缺失 → 返回 HTTP 200、业务码 447，提示 recordId/shId/formId/表单答案不能为空（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232-L3235`）
- formAnswers.userId > 0 且该用户已提交过表单 → 返回 HTTP 200、业务码 447，提示「您已提交，请勿重复提交」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3238-L3240`）
- 表单选项计数扣减后为负（diff < 0 且库存不足） → 返回 HTTP 200、业务码 447，提示「选项：X，数量已满！」（`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1294-L1296`）
- updateUserInfo 为 true 且 FunctionUtils 校验失败 → 返回 HTTP 200、业务码 447（new ValidateException(message)）（`xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20`）

### 5.4 静态不可判定 / 待核实项

- getExistByCompanyName 的 SQL 与是否过滤已删除单位未在切片中给出。
- saveAnswers/saveUserFieldAnswer 被截断，L3254/L3738 分支的实际 SQL 与 Redis 键前缀不确定。
- applyGeo 经 TencentGeoUtil 调外部地理编码服务，未列入 outboundFeign 静态事实，失败策略不确定。
- initCompanyPassword 的默认密码来源与是否通知用户未在切片中给出。
- UserPersonInfoSyncEvent 监听方是否再写库或发消息未在闭包中展开。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_company` | L262 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L263` |
| `read` (SELECT) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.selectByPrimaryKey(company.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L103` |
| `read` (SELECT) | `zp_company_content` | L274 if (companyFormDto.getCompanyId() != null) | `companyContentMapper.selectByPrimaryKey(companyContent.getId())` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L109` |
| `write` (DML) | `zp_company_content` | L110 if (content == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L111` |
| `write` (DML) | `zp_company_content` | L110 else !(content == null) | `companyContentMapper.updateByPrimaryKeySelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L114` |
| `write` (DML) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L116` |
| `write` (DML) | `xhy_company` | L287 if (exist == null) | `companyMapper.insertSelective(company)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L79` |
| `write` (DML) | `zp_company_content` | L287 if (exist == null) | `companyContentMapper.insertSelective(companyContent)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L82` |
| `write` (DML) | `zp_member_industry` | L71 if (!adds.isEmpty()) | `memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L72` |
| `write` (UPDATE) | `xhy_user` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `read` (UPDATE_JOIN_READ) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateStaffCompanyName(old.getShId(),updated.getId(),old.getCompanyName(),formConfig.getUserPool(),StaticFieldPool.COMPANY_NAM...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L181` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L41-48` |
| `write` (UPDATE) | `xhy_form_answer` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner_registration` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_actor_type_ref` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_practitioner_type_config` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `read` (UPDATE_JOIN_READ) | `xhy_company` | L274 if (companyFormDto.getCompanyId() != null) | `companyMapper.updateRegistrationCompanyName(updated.getId(),JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getC...` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L183` / XML `xhy-biz/xhy-biz-actor/src/main/resources/com/shy/db/dao/XhyCompanyMapper.xml#L49-60` |
| `write` (DML) | `xhy_company` | L83 if (StrUtil.isBlank(company.getPassword())) | `companyMapper.updateByPrimaryKeySelective(company)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L116` |
| `write` (DML) | `xhy_form_answer` | L3738 if (exist == null) | `answerMapper.insertSelective(formAnswer)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3742` |
| `write` (DML) | `xhy_form_answer` | L3738 else !(exist == null) | `answerMapper.updateByPrimaryKeySelective(exist)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3749` |
| `read` (SELECT) | `zp_member_industry` | L117 if (company.getIndustryIds() != null) | `memberIndustryMapper.selectByExample(example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L294` |
| `write` (DML) | `zp_member_industry` | L117 if (company.getIndustryIds() != null) | `memberIndustryMapper.updateByExampleSelective(memberIndustry,example)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L288` |
| `read` (SELECT) | `xhy_global_config` | L83 if (StrUtil.isBlank(company.getPassword())) | `globalConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-chamber/src/main/java/com/shy/db/service/impl/ChamberConfigServiceImpl.java#L58` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_answer` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `answerMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1227` |
| `read` (SELECT) | `xhy_form_field` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L242` |
| `read` (SELECT) | `xhy_form_answer` | L4436 if (CollUtil.isNotEmpty(conditions)) | `answerMapper.getByConditions(formId,userId,conditions,result)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L4351` / XML `xhy-biz/xhy-biz-form/src/main/resources/com/shy/db/dao/XhyFormAnswerMapper.xml#L42-48` |
| `read` (SELECT) | `xhy_form_field` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L36` |
| `read` (SELECT) | `xhy_form_field` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1497` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3456` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.batchUpdateSelective(updateList)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3572` |
| `write` (DML) | `xhy_form_answer` | L3254 if (exist.containsKey(entry.getKey())) | `answerMapper.updateByExampleSelective(answer,example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3564` |
| `read` (SELECT) | `xhy_form_answer` | L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `answerMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L51` |
| `read` (SELECT) | `xhy_user` | L3260 if (updateUserInfo) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_form_field` | L3738 else !(exist == null) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L94` |
| `read` (SELECT) | `xhy_form_field` | L4436 if (CollUtil.isNotEmpty(conditions)) | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L254 if (StringUtils.isBlank(companyFormDto.getCompanyName())) | `new ValidateException("单位名称不能为空")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L255` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L275 if (exist != null && !Objects.equals(exist.getId(),companyFormDto.getCompanyId())) | `new ValidateException("该单位已存在")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L276` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L100 if (company == null \|\| company.getId() == null) | `new ValidateException("数据异常!")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L101` |
| `java.lang.RuntimeException` | `-` | L102 if (nowTime < lastStamp) | `new RuntimeException("Clock moved backwards. Refusing to generate id")` | `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L103` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getRecordId() == null,"recordId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3232` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getShId() == null,"shId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3233` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getFormId() == null,"formId不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3234` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) | `AssertUtils.error(formAnswers.getAnswers() == null,"表单答案不能为空！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3235` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3238 if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) | `AssertUtils.error(!pass,"您已提交，请勿重复提交")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3240` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L1294 if (diff < 0) | `AssertUtils.error(count == null \|\| Integer.parseInt(count.toString()) + diff < 0,"选项：" + formOption.getT() + "，数量已满！")` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1296` |
| `cn.hutool.core.exceptions.ValidateException` | `447` | L3260 if (updateUserInfo) | `new ValidateException(message)` | `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L20` |

- **事务/异步/数据源/缓存**：`@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L252`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L98`), `@Transactional` (`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L76`), `@Transactional` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3230`)
- **事件 / Redis / MQ 交互**：`publishEvent` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L5221`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/support/FormFieldReadSupport.java#L49`); `get` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1295`); `incr` (`xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1305`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L142`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L144`); `opsForValue` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L209`); `unbindConnection` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`); `getConnectionFactory` (`xhy-common/src/main/java/com/shy/common/util/RedisUtil.java#L211`)

**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/67 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.wx.controller.WxUserOldApiController#updateCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-api/src/main/java/com/shy/wx/controller/WxUserOldApiController.java#L237-L244`
- `[L1 service]` `com.shy.db.service.impl.CompanyServiceImpl#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/CompanyServiceImpl.java#L168-L171`
- `[L2 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#upsertCompanyInfo(com.shy.common.dto.bizForm.CompanyFormDto,java.lang.String)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L251-L302`
- `[L3 service]` `com.shy.db.service.CompanyQueryService#getExistByCompanyName(java.lang.Integer,java.lang.String)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/CompanyQueryService.java#L32-L32`
- `[L3 other]` `com.shy.common.util.AESUtil#aesEncrypt(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L89-L97`（条件：`L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))`）
- `[L3 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#update(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L97-L121`（条件：`L274 if (companyFormDto.getCompanyId() != null)`）
- `[L3 other]` `com.shy.common.util.SequenceUtils#getLongSequence()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L95-L125`（条件：`L287 if (exist == null)`）
- `[L3 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#insert(com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L75-L89`（条件：`L287 if (exist == null)`）
- `[L3 component]` `com.shy.db.service.support.CompanyPoolFormSupport#saveCompanyFormAnswer(java.lang.Integer,com.shy.common.dto.bizForm.CompanyFormDto)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L135-L148`
- `[L4 other]` `com.shy.common.util.AESUtil#base64Encode(byte[])` → `xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L47-L55`（条件：`L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))`）
- `[L4 other]` `com.shy.common.util.AESUtil#aesEncryptToBytes(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/AESUtil.java#L67-L87`（条件：`L270 if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword()))`）
- `[L4 service]` `com.shy.db.service.impl.CompanyWriteServiceImpl#applyGeo(com.shy.db.entity.XhyCompany,boolean)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/CompanyWriteServiceImpl.java#L350-L361`（条件：`L274 if (companyFormDto.getCompanyId() != null)`）
- `[L4 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#updateOrInsertUserIndustry(java.lang.Integer,java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L52-L78`（条件：`L117 if (company.getIndustryIds() != null)`）
- `[L4 component]` `com.shy.db.service.support.CompanyPoolFormSupport#syncOnCompanyNameChange(com.shy.db.entity.XhyCompany,com.shy.db.entity.XhyCompany)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L176-L186`（条件：`L274 if (companyFormDto.getCompanyId() != null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNowTime()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L169-L171`（条件：`L287 if (exist == null)`）
- `[L4 other]` `com.shy.common.util.SequenceUtils#getNextMill()` → `xhy-common/src/main/java/com/shy/common/util/SequenceUtils.java#L161-L167`（条件：`L110 if (sequence == 0L)`）
- `[L4 component]` `com.shy.db.service.support.CompanyPoolFormSupport#initCompanyPassword(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/support/CompanyPoolFormSupport.java#L108-L117`（条件：`L83 if (StrUtil.isBlank(company.getPassword()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#saveAnswers(com.shy.db.entity.XhyFormAnswer,boolean)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3229-L3264`（条件：`L141 if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))`）
- `[L4 other]` `com.shy.common.itfc.BizFormDtoToFieldAnswer#assembleAnswerMap()` → `xhy-common/src/main/java/com/shy/common/itfc/BizFormDtoToFieldAnswer.java#L48-L142`（条件：`L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))`）
- `[L4 service]` `com.shy.db.service.impl.FormServiceImpl#saveUserFieldAnswer(com.shy.db.entity.XhyFormAnswer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L3735-L3751`（条件：`L141 else !(CollUtil.isNotEmpty(companyFormDto.getFormAnswers()))`）
- `[L5 other]` `com.shy.common.util.TencentGeoUtil#getGeoCodeByAddress(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/TencentGeoUtil.java#L27-L64`（条件：`L351 if (StringUtils.isNotBlank(company.getWorkPlace()))`）
- `[L5 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#getIndustryByCompanyId(java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L291-L295`（条件：`L117 if (company.getIndustryIds() != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserIndustryServiceImpl#deleteMemberIndustryByCompanyId(java.util.List,java.lang.Long)` → `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserIndustryServiceImpl.java#L280-L289`（条件：`L117 if (company.getIndustryIds() != null)`）
