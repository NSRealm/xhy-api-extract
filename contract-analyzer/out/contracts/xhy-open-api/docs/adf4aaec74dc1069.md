# `GET /open/ai/process/processDetail` — 待办流程详情

## 1. 接口概览

| 属性 | 值 |
| --- | --- |
| 服务模块 / 注册名 | `xhy-open-api` (`xhy-open-api`, 端口 `8092`) |
| 路由 ID | `adf4aaec74dc1069` |
| 声明路径模板 | `/open/ai/process/processDetail` |
| 解析后路径 | `/open/ai/process/processDetail` |
| 访问边界 | 白名单免认证（跳过安全链） |
| 处理方法 | `com.shy.open.ai.admin.AiProcessController#processDetail(java.lang.String,java.lang.Long)` |
| 声明返回类型 | `java.lang.Object` |
| 源码位置 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L44-L50` |
| 行为复杂度 | `COMPLEX`（调用闭包方法数：46） |

## 2. 安全与横切策略链

| 顺序 | 分类 | 规则 | 生效说明 / 实参绑定 |
| ---: | --- | --- | --- |
| 1 | `authentication` | `auth.ignore-path` | 命中白名单的请求不进入 Spring Security 过滤链，不需要 Authorization，也不做管理端主体类型校验；即使带了令牌也不会被解析到 SecurityContext。 |
| 5 | `rateLimit` | `ratelimit.global-ip-uri` | 在 Spring Security 过滤链之前（Ordered=-101）执行：对非白名单路径与非白名单 IP 的请求按 IP + 完整 URI(含 queryString) 哈希（+ 可选 Authorization 哈希）做 1 秒 20 次固定窗口限流，同时承载官网总开关 PC_OFF_KEY 与路径布隆拦截。 |
| 79 | `paramInjection` | `param.blank-non-string-null` | 允许调用方对非 String 类型的 @RequestParam 参数传空字符串或空白串：若 @RequestParam(required=false) 则自动绑定为 null 而非报类型转换错（445）；若 required=true 且无 defaultValue 则触发缺参异常（443）。 |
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
| `query` | `appKey` | `java.lang.String` | 是 | - |  |
| `query` | `processId` | `java.lang.Long` | 是 | - |  |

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
      "type": "object",
      "properties": {
        "processId": {
          "type": [
            "string",
            "null"
          ],
          "x-javaType": "java.lang.Long",
          "x-jacksonRule": "CustomLongSerializer"
        },
        "processType": {
          "type": [
            "integer",
            "null"
          ]
        },
        "processTypeShow": {
          "type": [
            "string",
            "null"
          ]
        },
        "applyDigest": {
          "type": "object",
          "properties": {
            "formAnswer": {
              "type": "object",
              "properties": {
                "pages": {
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
                      "pageName": {
                        "type": [
                          "string",
                          "null"
                        ]
                      },
                      "fields": {
                        "type": "array",
                        "items": {
                          "type": [
                            "object",
                            "null"
                          ],
                          "x-ref": "com.shy.common.dto.SimpleFormAnswer.Field"
                        }
                      }
                    },
                    "x-javaType": "com.shy.common.dto.SimpleFormAnswer.FormPage"
                  }
                }
              },
              "x-javaType": "com.shy.common.dto.SimpleFormAnswer",
              "description": "动态表单填写结果（多页多字段）；无表单时为 null"
            },
            "extra": {
              "type": "object",
              "additionalProperties": true,
              "description": "非表单类流程的结构化展示项（如文章标题、积分说明）；键为中文标签"
            }
          },
          "x-javaType": "com.shy.common.dto.ProcessApplyDigest"
        }
      },
      "x-javaType": "com.shy.open.ai.dto.AiProcessDetailVo"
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

> **行为摘要（LLM 辅助生成，已通过静态证据核验）**：公开 AI 管理端免认证待办流程详情查询接口（受全局 IP+URI 频控与官网关闭开关约束）。通过 appKey 校验管理员凭证后按 processId 查询流程实例，再依据 processType 分发至对应 ProcessMetadataProvider（如积分申请查询本地申请单及当前节点操作人、项目申报通过 DeclareClient Feign 查询申报详情）填充申请摘要，最终映射为 AiProcessDetailVo 返回。

### 5.1 执行流程与条件分支

| 步骤 | 触发条件 | 动作 | 操作对象 | 结果 / 异常 | 源码证据 |
| ---: | --- | --- | --- | --- | --- |
| 1 | 请求命中 /open/** 与 /** 拦截链 | 接收 GET 请求，经安全链白名单放行认证与主体校验、执行全局 IP+URI 频控与官网关闭开关过滤，并绑定查询参数 appKey 与 processId | appKey, processId | 参数缺失返回 HTTP 200/businessCode 443，类型转换或校验失败返回 HTTP 200/businessCode 445，绑定成功进入方法体 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L44-L46` |
| 2 | 参数绑定成功 | 调用 adminService.getByAppKey(appKey) 按 appKey 与 deleted=0 查询单条记录并校验有效性 | xhy_admin | 若 admin == null \|\| admin.getShId() == 0 则抛出 BizException("无效凭证！")；否则获取 XhyAdmin | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L47`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L340-L348` |
| 3 | 凭证校验通过 | 调用 processService.processDetail(processId, admin.getUserId()) -> processInstanceService.processDetail，按主键查询 XhyProcess 并进入 processDetailSupport.processDetail | xhy_process | 获取 XhyProcess 实例并交由支撑类组装详情 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L48`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L132-L133`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L180-L184` |
| 4 | process 非空 | 在 ProcessDetailSupport 中初始化 ProcessDetail 与空 ProcessApplyDigest，并通过 metadataRegistry.get(process.getProcessType()) 查找对应的 ProcessMetadataProvider | ProcessMetadataRegistry | 若 provider == null 则直接返回空摘要详情；若 provider != null 则调用 provider.fillApplyDigest(process, detail) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessDetailSupport.java#L28-L39`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52` |
| 5 | provider != null 且流程类型为积分申请 | 若命中 PointApplyMetadataProvider，调用 userPointService.getApplyInfo 查询 xhy_point_apply，并调用 getCurOperateUserInfo 读取流程、节点、日志及按需解析候选操作人（admin、user、任职、角色、分支机构），填充积分、事项说明、事件时间与证明材料字段 | xhy_point_apply, xhy_process, xhy_process_node, xhy_process_log, xhy_admin, xhy_user, xhy_member_offer, xhy_admin_user_role, zp_chamber_branch | 向 ProcessApplyDigest 填充积分申请详情摘要 | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L40-L54`, `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L791-L796`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L43-L102`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L44-L54`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218`, `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224`, `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85`, `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |
| 6 | provider != null 且流程类型为项目申报 | 若命中 ProjectDeclareMetadataProvider，通过 Feign 客户端 com.shy.common.client.DeclareClient 发起 GET /admin/declaration/server/recordDetail 请求获取 DeclareRecordVo，填充申报标题、项目名称与表单回答 formAnswer | com.shy.common.client.DeclareClient (/admin/declaration/server/recordDetail) | 若返回 record 非空则向 ProcessApplyDigest 填充项目申报摘要与表单答案 | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L42-L53` |
| 7 | ProcessDetail 组装完成 | 调用 AiProcessDetailVo.from(raw) 转换结果并通过 ResponseUtil.ok(...) 返回 | AiProcessDetailVo | 返回 HTTP 200、businessCode 0 的 JSON 响应 | `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L49` |

### 5.2 副作用汇总

- **outboundFeign** `com.shy.common.client.DeclareClient (/admin/declaration/server/recordDetail)`：当 ProcessDetailSupport.processDetail 中 metadataRegistry.get(process.getProcessType()) 返回非空（provider != null）且命中 ProjectDeclareMetadataProvider 时，调用 com.shy.common.client.DeclareClient#recordDetail(process.getSubjectId())，向 xhy-declare 服务发起 GET /admin/declaration/server/recordDetail 请求查询申报详情。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessDetailSupport.java#L34-L37`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L43`）
- **dbRead** `9 张只读业务表（无写表）`：仅执行只读查询（涉及 xhy_admin、xhy_process、xhy_point_apply、xhy_process_log、xhy_process_node、xhy_user、xhy_member_offer、xhy_admin_user_role、zp_chamber_branch），无任何数据库写操作。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L344`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L181`）

### 5.3 边界条件与异常分支

- 缺少必填查询参数 appKey 或 processId → 触发 MissingServletRequestParameterException，由 GlobeExceptionHandler 返回 HTTP 200、businessCode 443。（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L46`）
- processId 类型转换或参数校验失败 → 触发 MethodArgumentTypeMismatchException，由 GlobeExceptionHandler 返回 HTTP 200、businessCode 445。（`xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L46`）
- admin == null || admin.getShId() == 0 → 抛出 BizException("无效凭证！")，HTTP 状态码 200（静态事实中 businessCode 为 null）。（`xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L345-L347`）
- processMapper.selectByPrimaryKey(processId) 返回 null → ProcessDetailSupport.processDetail 未对 process 做判空（注释写明由调用方保证非空），直接调用 process.getProcessType() 将引发 NullPointerException。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L181-L183`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessDetailSupport.java#L26-L31`）
- UserPointServiceImpl#getApplyInfo 中 pointApply == null → 未对 pointApply 判空即调用 pointApply.getShId()，若主表记录不存在将引发 NullPointerException。（`xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L792-L794`）
- metadataRegistry.get(processType) 返回 null 或下游申报记录 record == null → 跳过摘要填充，返回仅包含 processType、processId 与空 applyDigest 的 ProcessDetail。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessDetailSupport.java#L34-L38`, `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L44-L46`）
- process.getOperateUser() == null || process.getProcessStatus() == 1 → 跳过 OperateUserResolverRegistry 候选人解析与已处理人过滤逻辑。（`xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L86-L100`）

### 5.4 静态不可判定 / 待核实项

- 切片截断（保留 24/46 个核心方法）：ApplyUserResolver、BranchOfferResolver 及底层表查询方法（如 AdminServiceImpl L198/L218、AdminUserRoleServiceImpl、ChamberBranchServiceImpl、MemberOfferReadSpiImpl）未展开完整源码，部分读表路径由静态全闭包确认。
- ProcessMetadataRegistry 中除 PointApplyMetadataProvider、ProjectDeclareMetadataProvider 外是否还注册有其他 ProcessMetadataProvider 实现未在切片中展示。
- XhyProcessLogMapper.xml#L51-65 含 <foreach> 动态 SQL 标签，运行时生成的 SQL 随参数变化。
- ProcessDetailSupport.processDetail 接收了 userId（admin.getUserId()），但在切片 L28-L39 中未使用该参数；AiProcessDetailVo.from 的字段映射细节未在切片中展开。
- BizException("无效凭证！") 经全局异常处理转换后的具体 businessCode 未在静态事实中确定（businessCode 为 null）。

### 5.5 静态确定性行为证据表

**数据库读写**：

| 读写 | 表名 | 触发分支 | 调用表达式 | 源码证据 |
| --- | --- | --- | --- | --- |
| `read` (SELECT) | `xhy_admin` | 无条件 | `adminMapper.selectByExampleLimitOne(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L344` |
| `read` (SELECT) | `xhy_process` | 无条件 | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L181` |
| `read` (SELECT) | `xhy_point_apply` | L35 if (provider != null) | `pointApplyMapper.selectByPrimaryKey(applyId)` | `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L792` |
| `read` (SELECT) | `xhy_process_log` | L35 if (provider != null) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L35 if (provider != null) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process_node` | L35 if (provider != null) | `processLogMapper.findNodeLogs(shId,Collections.singletonList(processId))` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L51` / XML `xhy-biz/xhy-biz-process/src/main/resources/com/shy/db/dao/XhyProcessLogMapper.xml#L51-65` |
| `read` (SELECT) | `xhy_process` | L35 if (provider != null) | `processMapper.selectByPrimaryKey(processId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L52` |
| `read` (SELECT) | `xhy_process_node` | L35 if (provider != null) | `processNodeMapper.selectByPrimaryKey(nodeId)` | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L834` |
| `read` (SELECT) | `xhy_admin` | L194 if (!userIds.isEmpty()) | `adminMapper.selectByExample(roleExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L198` |
| `read` (SELECT) | `xhy_admin` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `adminMapper.selectByExample(branchExample)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L218` |
| `read` (SELECT) | `xhy_user` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `userMapper.selectByPrimaryKey(userId)` | `xhy-biz/xhy-biz-actor/src/main/java/com/shy/db/service/impl/UserQueryServiceImpl.java#L46` |
| `read` (SELECT) | `xhy_member_offer` | L160 if (isOffer) | `xhyMemberOfferMapper.selectByExample(example)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/member/spi/MemberOfferReadSpiImpl.java#L224` |
| `read` (SELECT) | `xhy_admin_user_role` | L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1) | `adminUserRoleMapper.selectByExample(example)` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminUserRoleServiceImpl.java#L85` |
| `read` (SELECT) | `zp_chamber_branch` | L209 else !(isCouncilOffer(operateUserType)) | `chamberBranchMapper.selectByPrimaryKey(id)` | `xhy-biz/xhy-biz-member/src/main/java/com/shy/db/service/impl/ChamberBranchServiceImpl.java#L276` |

**跨服务 Feign 调用**：

| 目标服务 | 方法与路径 | 匹配状态 | 触发分支 | 调用位置 |
| --- | --- | --- | --- | --- |
| `xhy-declare` | `GET /admin/declaration/server/recordDetail` | `MATCHED` | L35 if (provider != null) | `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L43` |

**业务异常 / 校验抛出**：

| 异常类型 | 业务码 | 触发分支 | 表达式 | 位置 |
| --- | ---: | --- | --- | --- |
| `com.shy.common.exception.BizException` | `-` | L345 if (admin == null \|\| admin.getShId() == 0) | `new BizException("无效凭证！")` | `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L346` |


**静态分析诊断与截断提示**：

- `[INFO] SLICE_TRUNCATED`：LLM 源码切片仅保留前 24/46 个核心方法（完整 DB/Feign/异常已按全闭包统计）。

**调用链源码切片索引**：

- `[L0 controller]` `com.shy.open.ai.admin.AiProcessController#processDetail(java.lang.String,java.lang.Long)` → `xhy-open-api/src/main/java/com/shy/open/ai/admin/AiProcessController.java#L44-L50`
- `[L1 service]` `com.shy.db.service.impl.AdminServiceImpl#getByAppKey(java.lang.String)` → `xhy-biz/xhy-biz-admin/src/main/java/com/shy/db/service/impl/AdminServiceImpl.java#L339-L349`
- `[L1 service]` `com.shy.db.service.impl.ProcessServiceImpl#processDetail(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessServiceImpl.java#L131-L134`
- `[L2 service]` `com.shy.db.service.impl.ProcessInstanceServiceImpl#processDetail(java.lang.Long,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessInstanceServiceImpl.java#L179-L184`
- `[L3 component]` `com.shy.db.service.support.ProcessDetailSupport#processDetail(com.shy.db.entity.XhyProcess,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessDetailSupport.java#L25-L39`
- `[L4 component]` `com.shy.db.process.pipeline.meta.ProcessMetadataRegistry#get(int)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/meta/ProcessMetadataRegistry.java#L50-L52`
- `[L4 component]` `com.shy.db.process.metadata.PointApplyMetadataProvider#fillApplyDigest(com.shy.db.entity.XhyProcess,com.shy.common.dto.ProcessDetail)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/process/metadata/PointApplyMetadataProvider.java#L39-L54`（条件：`L35 if (provider != null)`）
- `[L4 component]` `com.shy.db.process.metadata.ProjectDeclareMetadataProvider#fillApplyDigest(com.shy.db.entity.XhyProcess,com.shy.common.dto.ProcessDetail)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/metadata/ProjectDeclareMetadataProvider.java#L41-L53`（条件：`L35 if (provider != null)`）
- `[L5 service]` `com.shy.db.service.impl.UserPointServiceImpl#getApplyInfo(java.lang.Long)` → `xhy-biz/xhy-biz-point/src/main/java/com/shy/db/service/impl/UserPointServiceImpl.java#L790-L796`（条件：`L35 if (provider != null)`）
- `[L6 service]` `com.shy.db.process.pipeline.ProcessApplicationService#getCurOperateUserInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/pipeline/ProcessApplicationService.java#L498-L500`（条件：`L35 if (provider != null)`）
- `[L7 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#getCurOperateUserInfo(java.lang.Integer,java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L42-L102`（条件：`L35 if (provider != null)`）
- `[L8 component]` `com.shy.db.service.support.ProcessInstanceSupport#findProcessById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/support/ProcessInstanceSupport.java#L48-L53`（条件：`L35 if (provider != null)`）
- `[L8 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#getNodeById(java.lang.Long)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L832-L835`（条件：`L35 if (provider != null)`）
- `[L8 service]` `com.shy.db.service.impl.ProcessTemplateServiceImpl#transNode(com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessTemplateServiceImpl.java#L1386-L1411`（条件：`L69 if (curNode.getPassId() != null && curNode.getPassId() > 0)`）
- `[L8 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#resolve(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L43-L54`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L8 service]` `com.shy.db.service.impl.ProcessOperateUserServiceImpl#buildOperateUserContext(com.shy.db.entity.XhyProcess,com.shy.db.entity.XhyProcessNode)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/service/impl/ProcessOperateUserServiceImpl.java#L208-L223`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#findResolver(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L134-L144`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 other]` `com.shy.db.process.operator.OperateUserResolved#empty()` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolved.java#L27-L30`（条件：`L46 if (resolver == null)`）
- `[L9 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#safeUserIds(java.util.List)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L156-L169`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 component]` `com.shy.db.process.operator.resolver.ApplyUserResolver#resolveUserIds(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L33-L41`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 component]` `com.shy.db.process.operator.resolver.BranchOfferResolver#resolveUserIds(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/BranchOfferResolver.java#L36-L42`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 component]` `com.shy.db.process.operator.resolver.ApplyUserResolver#displayName(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/ApplyUserResolver.java#L43-L51`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L9 component]` `com.shy.db.process.operator.resolver.BranchOfferResolver#displayName(com.shy.db.process.operator.OperateUserContext)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/resolver/BranchOfferResolver.java#L44-L49`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
- `[L10 component]` `com.shy.db.process.operator.OperateUserResolverRegistry#normalizeType(java.lang.String)` → `xhy-biz/xhy-biz-process/src/main/java/com/shy/db/process/operator/OperateUserResolverRegistry.java#L151-L154`（条件：`L86 if (process.getOperateUser() != null && process.getProcessStatus() != 1)`）
