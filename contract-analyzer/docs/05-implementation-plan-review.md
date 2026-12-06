# xhy 接口调用契约与行为说明生成方案评审

**建议保留 Eclipse JDT 和 Python 的分工，进入端到端样例验证，暂缓冻结 v1 和全量发布。** 现有原型说明 JDT 能扫描这个规模的源码。调用方需要能从文档找到每个入口、正确构造请求，并知道什么条件会产生哪种结果或副作用。建议把这三项写进首版验收。[评审后的实施方案](06-implementation-plan.md) · [原架构](01-v0-architecture.md#L31) · [全库压测原始结果](../reports/spike-results/jdt-full-raw-stress.json#L16)

## 1. 路由覆盖的分母需要调整 · P1

本次对 Maven 构建中的七个服务和公共源码做了离线 AST 复核。只取直接标注 Spring MVC 映射的 Controller 方法，将类路径与方法路径的别名逐项组合，保留配置占位符。下表统计源码声明，HTTP 方法开放匹配、框架自动处理的请求及实际部署配置均未展开。[构建模块](../../xhy-5.11/xhy/pom.xml#L13) · [原压测的计数逻辑](../spike-engines/spike-jdt/src/main/java/com/codetosummary/spike/jdt/JdtSpikeMain.java#L217)

| 源码模块 | Controller | 映射方法 | 展开别名的路径条目 |
| --- | ---: | ---: | ---: |
| xhy-api | 361 | 3,381 | 3,383 |
| xhy-declare-service | 28 | 244 | 255 |
| xhy-info-service | 29 | 253 | 253 |
| xhy-super-admin | 31 | 229 | 229 |
| xhy-open-api | 20 | 54 | 54 |
| xhy-resource-service | 3 | 9 | 9 |
| xhy-es | 1 | 3 | 3 |
| **合计** | **473** | **4,173** | **4,186** |

差额来自 3 个带双前缀的 Controller 和 2 个带双路径的方法。单是终审投票 Controller 的 7 个方法便对应 14 条路径。另有 22 个方法未限定 HTTP 动词，988 条展开路径含配置占位符。本地能查到资讯服务的 `application.prefix`，各环境也会加载外部配置。生成物应同时保留声明模板、可解析值及配置来源。[终审投票双前缀](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/controller/AdminFinalCommentVoteController.java#L24) · [积分别名](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L36) · [资讯服务默认前缀](../../xhy-5.11/xhy/xhy-info-service/src/main/resources/bootstrap.properties#L2) · [外部配置引用](../../xhy-5.11/xhy/xhy-info-service/src/main/resources/bootstrap-dev.properties#L24)

建议保留“处理方法”和“路由条目”两级标识。路由标识包含服务、HTTP 方法约束、规范化路径，以及 params、headers、consumes、produces 等匹配条件。外部调用、服务间提供的 HTTP 入口和回调可以按用途检索。源码另有 WebSocket 声明，仓内的 exporter 配置已被注释，宜在协议清单中记为“有声明，部署待核实”。[WebSocket 声明](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/dao/WebsocketDao.java#L21) · [注册配置](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/config/WebSocketConfig.java#L10)

## 2. 评分器会放过错误契约 · P1

对随仓评分器做了两项独立的反例测试。在内存里把 EP-11 的期望方法及路径改错，或把嵌套泛型改成 `String`，重新评分现有 JDT Java agent 基准报告。两次均保持 **82/82 个调用点、18/18 个返回类型**。评分逻辑只比较预选调用点的声明类和参数个数，泛型只比较第一层实参数量，未比对路由。相同类、相同参数个数的重载也可能得到相同评分。[EP-11 黄金样本](../benchmark/ground-truth-15.json#L211) · [泛型判定](../scripts/evaluate_spike.py#L69) · [调用目标判定](../scripts/evaluate_spike.py#L117)

用当前脚本重新评分三个引擎已保存的 Full-Delombok 报告，均得到 **78/82，4 个调用点未匹配**。例如 SVC-01 的调用在原文件第 891 行，在 Delombok 报告第 797 行被正确绑定，超出评分器的 25 行窗口。评审时选型表记为 82/82，修订版已列出 4 个未配对项。应分别报告“引擎绑定成功”和“与原源码位置成功配对”，使用完整方法签名及方法体内的 AST 位置关联调用点。[选型表](04-engine-selection-report.md#L45) · [匹配窗口](../scripts/evaluate_spike.py#L88) · [期望调用点](../benchmark/ground-truth-15.json#L333) · [引擎输出位置](../reports/spike-results/jdt-full-delombok-benchmark.json#L2374)

建议保留这 82 个调用点用于引擎回归。另建端到端黄金契约，逐字段核对路由、参数位置和必填性、嵌套类型、响应体、业务错误、行为分支与证据。每一类至少有一个改错后会失败的反例，能检出多输出的错误事实和漏输出的事实。压测目前只在收到 AST 回调后统计文件和方法，报告的 `units` 为空，正式验收还应统计编译诊断、未解析符号和实际产出的文档条目。[压测实现](../spike-engines/spike-jdt/src/main/java/com/codetosummary/spike/jdt/JdtSpikeMain.java#L211) · [压测产物](../reports/spike-results/jdt-full-raw-stress.json#L22)

## 3. 调用方需要 HTTP 层面的契约 · P1

| 现有方案遇到的实际情况 | 正式契约需要表达的内容 |
| --- | --- |
| 评审时的 Profile 将 `@RequestShId` 指向 `RequestShIdHandlerMethodArgumentResolver`。项目实际注册 `RequestShIdResolver`，并按注解的 `required` 选择严格或可空上下文。部分管理端请求体还会由 Advice 在校验前覆盖租户字段。 | 为每个输入记录来源、对客户端是否必填、默认值、条件和覆盖顺序。按服务校验 Profile 引用、解析器注册及 Advice 的类型和包范围。[修订后的规则](03-v0-yaml-profile.yaml#L65) · [实际注册](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L18) · [注入分支](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/RequestShIdResolver.java#L31) · [请求体覆盖](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/TenantBodyShIdAdvice.java#L59) |
| `ResponseUtil.fail(int, String)` 返回 `errno/errmsg`，`fail(int, Object)` 返回 `errno/data`。项目另有泛型 `ApiResult<T>`。Jackson 的 Long 序列化器对名为 `total` 的字段输出数值，对其他上下文输出字符串。 | 按完整重载签名和返回分支建立响应结构，区分缺失字段与可空字段，记录实际序列化后的类型，并单列 HTTP 状态和业务码。[两参错误工厂](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L44) · [ApiResult](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/entity/ApiResult.java#L18) · [序列化注册](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/LongToJsonConfig.java#L35) · [Long 字段特例](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/CustomLongSerializer.java#L17) |
| 导入接口接收文件 part 和带默认值的请求参数，订单导出返回带下载头的 XLSX 字节，事件回调返回纯文本。 | 输入区分 path、query、header、cookie、表单、multipart 和 body。响应按媒体类型保存正文、关键响应头和分支。示例从同一份契约渲染。[文件上传](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L50) · [文件下载](../../xhy-5.11/xhy/xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L207) · [文本回调](../../xhy-5.11/xhy/xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperXinChaChaEventController.java#L28) |

当前草案中的参数事实主要是 Java 名称、类型和注解。建议独立定义最终契约的 Schema，使用同一条事实记录渲染机器可读 JSON 和面向调用方的 Markdown。每个动态 Map 键、环境值或不可展开的响应分支都保留原因、影响范围及原始源码位置。[参数事实 Schema](02-v0-minimal-ir-schema.json#L192) · [返回表达式 Schema](02-v0-minimal-ir-schema.json#L201)

## 4. 将行为说明纳入首版验收 · P1

草案计划在全量静态分析后决定是否启用 LLM 行为层。建议首版就生成可核验的行为说明。每条结论应关联**触发条件、读取或写入的对象、结果或异常、执行时机、源码位置**。远程请求记录目标和调用结果可知范围，事务内操作与提交后触发的异步工作分别表示。模板可以直接生成中文说明。使用 LLM 润色时，每条结论仍应直接指向相应证据。[架构分期](01-v0-architecture.md#L62) · [提交后异步监听示例](../../xhy-5.11/xhy/xhy-biz/xhy-biz-document/src/main/java/com/shy/db/listener/DocumentSealListener.java#L35)

### 设置或取消专家组长的验收样例

| 项目 | 从源码可确定的结果 |
| --- | --- |
| 调用 | 申报服务 `xhy-declare`，`GET /admin/declaration/expert/markLeader`。查询参数 `id`（Long，组内专家记录 ID）、`isLeader`（Boolean）均必填。`shId` 由当前租户上下文注入。[服务名](../../xhy-5.11/xhy/xhy-declare-service/src/main/resources/bootstrap.properties#L1) · [类路径](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L51) · [方法和参数](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L112) |
| 处理和写入 | 按 `id` 读取成员并检查协会归属。`isLeader=true` 时再检查同组是否已有其他组长。检查通过后，设置 `isLeader` 并按 ID 更新 `xhy_project_expert_group_user`。取消组长也经过这次更新。[业务实现](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L237) · [表映射](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/entity/po/XhyProjectExpertGroupUser.java#L22) |
| 成功响应 | MVC 正常返回时使用默认 HTTP 200，正文为 `{"errno":0,"errmsg":"成功"}`。该重载只写入这两个键。[控制器返回](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L115) · [返回工厂](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L7) |
| 租户上下文 | 参数解析阶段要求有效协会。若走到 `requireShId()` 且主体处于平台上下文，该分支抛出 `NoAuthorityException`，全局处理映射为业务码 426。[上下文校验](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/auth/AuthContext.java#L140) · [异常映射](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L125) · [返回工厂](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L99) |
| 主要失败分支 | 记录不存在、协会不匹配、设置时已有其他组长，都会在写入前抛出校验异常。这些异常经全局处理返回业务码 447。进到 MVC 后缺少必填查询参数对应 443，参数类型转换失败对应 445。[业务校验](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/service/impl/ExpertGroupServiceImpl.java#L239) · [业务异常映射](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L102) · [绑定异常映射](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73) · [业务码定义](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83) |

这个样例适合做反例测试。把行为改成“查询组长”、移除写入前检查，或给成功响应补上 `data`，验收都应失败。

## 5. 服务边界、Lombok 与增量更新 · P2

- **按服务解析依赖和 Feign 目标。** 现有压测使用合并后的 JAR 列表和全库 sourcepath。申报模块名是 `xhy-declare-service`，注册名是 `xhy-declare`，Feign 按注册名查找。另有通过配置 URL 访问的 Node.js 客户端。建议按 Maven 依赖和组件扫描限定可见范围，再按服务名、前缀、动词及路由条件配对。外部调用保留出站契约及目标状态。[原型 Classpath](../scripts/run_all_spikes.py#L9) · [申报服务注册](../../xhy-5.11/xhy/xhy-declare-service/src/main/resources/bootstrap.properties#L1) · [服务间调用](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/client/DeclareClient.java#L32) · [仓外目标示例](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/client/NodeJsClient.java#L13)
- **双源模式可推进，当前样本有明确边界。** 在临时副本中仅将 JDT 的依赖 sourcepath 切到已有 Delombok 镜像，13 个待分析文件保持原始源码，沿用 460 个 JAR 和相同评分器。结果为 79/82 个调用点正确、3 个未解析，18/18 个方法的文件及起止行列和 Raw 结果一致。剩余项均为 EP-14、EP-15 本类 `@Slf4j` 的日志调用。建议将双源加为可复跑模式，分别统计业务调用与日志调用，再验证同批源码互引及本类合成成员。[选型推荐](04-engine-selection-report.md#L24) · [原型目标文件与符号源目录](../spike-engines/spike-jdt/src/main/java/com/codetosummary/spike/jdt/JdtSpikeMain.java#L29)
- **先验证增量结果等价，再开启缓存。** 现有缓存键包含依赖签名，但未明确 Service 方法体、Mapper XML、序列化配置或实际服务 Classpath 变化如何使调用方文档失效。建议用“只改被调方法的业务码”和“只改 XML 查询条件”做对照，断言增量输出与从零生成的契约和行为事实一致。[缓存键草案](01-v0-architecture.md#L57)

## 6. 建议的实施顺序与完成条件

1. **建立入口清单。** 先输出七个服务的路由条目、别名、配置来源与协议范围。按服务对账，本源码快照具备 4,186 条直接 MVC 声明路径基线。每个候选入口在清单中都有处理结果和理由。
2. **打通一批完整样例。** 优先选组长设置、带别名的积分列表、文件上传、二进制下载、纯文本回调和一对 Feign 提供方与调用方。每个样例同时交付调用契约、行为说明和逐项证据，校验两种文档输出使用同一份事实。
3. **再按原方案扩到 100 个黄金接口。** 覆盖七个服务，补齐条件 Map、嵌套 DTO、校验、异常、事务、异步、Mapper XML 和依赖缺失。按“路由 / 输入输出字段 / 分支与副作用 / 证据位置”分别判分，单列错报、漏报与未解析。关键反例必须能使测试失败。[原方案回归集](04-engine-selection-report.md#L98)
4. **全量逐服务发布。** 交付服务索引、逐路由 JSON 契约、中文行为文档，以及带影响路由的未解析清单。覆盖率同时给分子和分母，分别回答“多少入口有条目”和“哪些字段、分支已由源码证实”。全量完成以清单可对账、黄金用例通过及遗留项可定位为准。
