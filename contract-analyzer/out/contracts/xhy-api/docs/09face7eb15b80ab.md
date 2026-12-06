# `GET /pcWeb/memberOffer/branchShowList` — 公开分支任职风采

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-api` (`xhy-api`, 端口 `8090`) |
| 路由 ID | `09face7eb15b80ab` |
| 声明路径模板 | `/pcWeb/memberOffer/branchShowList` |
| 解析后路径 | `/pcWeb/memberOffer/branchShowList` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.pcWeb.controller.PcMemberOfferController#branchShowList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L47-L53` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：19） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 55 | `signature` | `sign.request-signature` | 对命中路径的外部非 multipart/OPTIONS 请求校验时间戳新鲜度、参数 MD5 签名，并对非 GET/HEAD 请求做 Redis 签名去重防重放。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
| 80 | `paramInjection` | `param.domain-mapping-api` | 为 xhy-api 官网接口标注 @DomainMapping 的形参自动解析所属租户 shId（Integer）或站点配置（WebDomainSiteBo）：生产环境依据请求来源域名经 Redis/InfoClient 映射，非生产或预览白名单域名依据请求参数 siteId 或 xhId 定位。 |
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
| `query` | `branchId` | `java.lang.Integer` | 是 | - |  |
| `query` | `page` | `java.lang.Integer` | 否 | `1` |  |
| `query` | `size` | `java.lang.Integer` | 否 | `20` |  |

### 3.2 服务端上下文注入（调用方无需传参）

| 参数名 | 注入来源 | 上下文必填 | Java 类型 |
| --- | --- | --- | --- |
| `mappingShId` | `pcWeb.domainShId` | 是 | `java.lang.Integer` |

## 4. 响应契约

| 触发类别 | HTTP | 业务码 `errno` | 媒体类型 | 正文类型 | 说明 |
| --- | ---: | ---: | --- | --- | --- |
| `return` | 200 | `0` | `application/json` | `json` |  |
| `binding` | 200 | `443` | `application/json` | `json` | 缺少必填请求参数（MissingServletRequestParameterException -> GlobeExceptionHandler#L73-L76） |
| `binding` | 200 | `445` | `application/json` | `json` | 参数类型转换失败（MethodArgumentTypeMismatchException -> GlobeExceptionHandler#L95-L97） |
| `exception` | 200 | `426` | `application/json` | `json` | 上下文注入缺失（如 @RequestShId / @LoginInfo 抛出 NoAuthorityException -> GlobeExceptionHandler） |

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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开分支任职风采列表接口 GET /pcWeb/memberOffer/branchShowList，属公开接口：安全链白名单跳过认证与主体校验，但仍受全局 IP+URI 频控与请求签名防重放拦截。接口先校验 shId/branchId/page/size 合法性以及分支归属租户、未删除、已上线（分别抛业务码 445/426），再读取 xhy_global_form_config 与展示字段配置判断姓名是否需脱敏，随后分页查询通讯录数据（XML 关联 xhy_member_offer、xhy_user、zp_job、zp_chamber_branch），组装脱敏后的 list/total 并以业务码 0 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 无条件（前置校验通过后执行） | 控制器 branchShowList(@DomainMapping mappingShId, @RequestParam Integer branchId, page=1, size=20) 调用 memberOfferService.getBranchShowList(mappingShId, branchId, page, size) | /pcWeb/memberOffer/branchShowList, getBranchShowList | 进入公开分支任职风采查询流程，branchId 为必填参数 | `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L49-L52` |
| 2 | 无条件（前置校验通过后执行） | 校验 shId、branchId 非空且 >0，page>=1，size 在 1~100 之间；不满足时抛 new BizException(445, "参数值不正确") | shId, branchId, page/size | 参数非法时中断查询并返回业务码 445 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L298-L301` |
| 3 | 无条件（前置校验通过后执行） | chamberBranchService.getById(branchId) 执行 chamberBranchMapper.selectByPrimaryKey(id) 读取 zp_chamber_branch，校验 shId 一致、deleted==0、upline==1，不满足抛 new BizException(426, "无访问权限") | zp_chamber_branch, chamberBranchMapper.selectByPrimaryKey(id) | 分支不存在或无权访问时返回业务码 426；通过则继续查询 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L302-L307`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L274-L276` |
| 4 | 无条件（前置校验通过后执行） | formService.getGlobalFormConfig(shId) 执行 formConfigMapper.selectByPrimaryKey(shId) 读取 xhy_global_form_config，取 offerForm 表单 id | xhy_global_form_config, formConfigMapper.selectByPrimaryKey(shId) | 得到任职风采表单 formConfig.getOfferForm() | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L309`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| 5 | 无条件（前置校验通过后执行） | dynamicFieldShowService.getShowFields(shId, formConfig.getOfferForm(), 1) 读取 xhy_dynamic_field_show、xhy_form_field、xhy_static_list_column_config，判断 USERNAME 字段 needCover 是否为 true | xhy_dynamic_field_show, xhy_form_field, xhy_static_list_column_config | 得到布尔值 coverName，决定后续列表中的 username 是否脱敏 | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L310-L313`, `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L206-L208` |
| 6 | 无条件（前置校验通过后执行） | PageHelper.startPage(page, size) 后执行 memberOfferMapper.getPhoneList(shId, branchId, null, null) 分页查询通讯录，XML 关联 xhy_member_offer、xhy_user、zp_job、zp_chamber_branch，PageInfo 取 total | xhy_member_offer, xhy_user, zp_job/zp_chamber_branch | 得到当页 ZpPhoneList 记录与总条数 total | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L314-L316`, `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-L204` |
| 7 | 无条件（前置校验通过后执行） | 逐条组装 offerId/branchId/username/jobName/ownAvatar/companyName/companyJob；coverName 为 true 时 username 经 MobileCoverUtil.coverByProperty 脱敏；ResponseUtil.ok 返回 list/total | MobileCoverUtil.coverByProperty, ResponseUtil.ok | HTTP 200、业务码 0，返回脱敏后的公开任职风采列表与 total | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L318-L335`, `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L56-L58`, `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L52` |

### 5.3 边界条件与异常分支

- shId/branchId 缺失或 <=0、page<1、size<1 或 size>100 → 返回 HTTP 200、业务码 445，提示「参数值不正确」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L298-L301`）
- 分支不存在、shId 不匹配、分支已删除或 upline 不等于 1（未上线） → 返回 HTTP 200、业务码 426，提示「无访问权限」（`xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L302-L307`）
- 缺少必填请求参数 branchId → 返回 HTTP 200、业务码 443（MissingServletRequestParameterException 由 GlobeExceptionHandler 处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85`）
- branchId/page/size 参数类型转换失败（非整数） → 返回 HTTP 200、业务码 445（MethodArgumentTypeMismatchException 由 GlobeExceptionHandler 处理）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L91-L93`）
- 域名未映射到租户，@DomainMapping 上下文注入缺失 → 返回 HTTP 200、业务码 426（NoAuthorityException 由全局异常处理器映射）（`xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125-L127`, `xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99-L101`）

### 5.4 静态不可判定 / 待核实项

- getPhoneList 的 XML 动态条件（if）未完全展开，具体排序列与过滤字段无法完全确认。
- formConfig.getOfferForm() 为 null 时 getShowFields 的查询行为（可能查不到记录返回空列表）摘要未给出。
- BizException(445/426) 的响应体字段细节由全局异常处理器决定，摘要仅给出 status=200 与业务码。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_member_offer` | 无条件 | `memberOfferMapper.getPhoneList(shId,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `xhy_user` | 无条件 | `memberOfferMapper.getPhoneList(shId,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `zp_job` | 无条件 | `memberOfferMapper.getPhoneList(shId,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `memberOfferMapper.getPhoneList(shId,branchId,null,null)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L315` / XML `xhy-biz/xhy-biz-member/src/main/resources/com/shy/db/dao/XhyMemberOfferMapper.xml#L162-204` |
| `read` (SELECT) | `zp_chamber_branch` | 无条件 | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| `read` (SELECT) | `xhy_global_form_config` | 无条件 | `formConfigMapper.selectByPrimaryKey(shId)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L38` |
| `read` (SELECT) | `xhy_form_field` | 无条件 | `fieldMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1487` |
| `read` (SELECT) | `xhy_dynamic_field_show` | 无条件 | `dynamicFieldShowMapper.selectByExample(example)` | `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L74` |
| `read` (SELECT) | `xhy_static_list_column_config` | 无条件 | `staticListColumnConfigMapper.selectByExample(example)` | `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L63` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L298 if (shId == null \|\| shId <= 0 \|\| branchId == null \|\| branchId <= 0 \|\| page == null \|\| page < 1 \|\| size =...) | `new BizException(445,"参数值不正确")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L300` |
| `com.shy.common.exception.BizException` | `-` | L303 if (branch == null \|\| !Objects.equals(branch.getShId(),shId) \|\| !Objects.equals(branch.getDeleted(),0) \|...) | `new BizException(426,"无访问权限")` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L306` |


**调用链源码切片索引**：

- `[L0 controller]` `com.shy.pcWeb.controller.PcMemberOfferController#branchShowList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-api/src/main/java/com/shy/pcWeb/controller/PcMemberOfferController.java#L47-L53`
- `[L1 service]` `com.shy.db.service.impl.MemberOfferServiceImpl#getBranchShowList(java.lang.Integer,java.lang.Integer,java.lang.Integer,java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/MemberOfferServiceImpl.java#L296-L336`
- `[L2 service]` `com.shy.db.service.impl.ChamberBranchServiceImpl#getById(java.lang.Integer)` → `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L274-L277`
- `[L2 service]` `com.shy.db.service.impl.FormServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1580-L1584`
- `[L2 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getShowFields(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L205-L254`
- `[L2 other]` `com.shy.common.util.MobileCoverUtil#coverByProperty(java.lang.String,java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L56-L73`
- `[L3 service]` `com.shy.db.service.impl.FormQueryServiceImpl#getGlobalFormConfig(java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormQueryServiceImpl.java#L35-L39`
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#getByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L62-L65`
- `[L3 other]` `com.shy.common.util.FunctionUtils#mapMerge()` → `xhy-common/src/main/java/com/shy/common/util/FunctionUtils.java#L14-L16`
- `[L3 service]` `com.shy.db.service.impl.FormServiceImpl#getFieldByIds(java.util.List)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/FormServiceImpl.java#L1480-L1488`
- `[L3 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#virtualTemplateMap()` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L256-L266`
- `[L3 other]` `com.shy.common.util.MobileCoverUtil#coverIdCard(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L42-L44`（条件：`L60 if (StaticFieldPool.ID_CARD.getFieldProperty().equals(property))`）
- `[L3 other]` `com.shy.common.util.MobileCoverUtil#coverEmail(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L46-L54`（条件：`L63 if (StaticFieldPool.EMAIL.getFieldProperty().equals(property))`）
- `[L3 other]` `com.shy.common.util.MobileCoverUtil#coverPhone(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L25-L39`（条件：`L67 if (StaticFieldPool.TELEPHONE.getFieldProperty().equals(property) || StaticFieldPool.COMPANY_PHONE.getFi...)`）
- `[L3 other]` `com.shy.common.util.MobileCoverUtil#coverMobile(java.lang.String)` → `xhy-common/src/main/java/com/shy/common/util/MobileCoverUtil.java#L21-L23`
- `[L4 service]` `com.shy.db.service.impl.DynamicFieldShowServiceImpl#queryByFormIdAndLocation(java.lang.Integer,java.lang.Long,java.lang.Integer)` → `xhy-biz/xhy-biz-form/src/main/java/com/shy/db/service/impl/DynamicFieldShowServiceImpl.java#L67-L75`
- `[L4 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#virtualTemplatesByFieldId()` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L33-L36`
- `[L5 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#loadFromStaticListColumnConfig()` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L54-L75`
- `[L6 component]` `com.shy.db.service.virtualfield.CertVirtualFieldCandidateProvider#rowToTemplate(com.shy.db.entity.XhyStaticListColumnConfig)` → `xhy-biz/xhy-biz-cert/src/main/java/com/shy/db/service/virtualfield/CertVirtualFieldCandidateProvider.java#L77-L88`
