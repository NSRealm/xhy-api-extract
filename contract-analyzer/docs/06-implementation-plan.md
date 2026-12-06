# xhy 接口契约与行为说明实施方案

**版本 0.2.1，里程碑 1 已跑通。** 从当前七服务快照生成了逐服务 MVC 清单、原始映射证据及 SQLite 事实库。后续按 2A 交付调用方可用的请求与响应，按 2B 交付带条件的行为和策略说明。组长契约和专家统计投影是独立的人工验收样本。[当前清单入口](../reports/route-inventory/latest.json) · [内部事实格式](08-source-fact.schema.json) · [对外契约格式](07-http-contract.schema.json)

## 一、先确定要交付哪些入口

以 Maven reactor 中七个服务的 `src/main` 为入口范围，纳入各自可见的公共及业务模块。盘点控制器、方法和路由声明时使用原始源码。这个快照有 473 个 Controller 和 4,173 个直接映射方法。将类与方法的路径别名展开后，得到下列 4,186 条 MVC 路径条目。[源码复核](05-implementation-plan-review.md#L5)

| 源码模块 | 本地声明的服务名 | 映射方法 | 路径条目 |
| --- | --- | ---: | ---: |
| xhy-api | xhy-api | 3,381 | 3,383 |
| xhy-declare-service | xhy-declare | 244 | 255 |
| xhy-info-service | xhy-info-service | 253 | 253 |
| xhy-super-admin | xhy-super-admin | 229 | 229 |
| xhy-open-api | xhy-open-api | 54 | 54 |
| xhy-resource-service | xhy-resource | 9 | 9 |
| xhy-es | xhy-es | 3 | 3 |
| **合计** | | **4,173** | **4,186** |

- **处理方法与路由分开建索引。** 方法以模块、声明类和完整擦除形参签名标识。路由键由服务模块、HTTP 方法集合、规范化路径模板及 `params/headers/consumes/produces` 组成。区分大小写有语义的路径，保留路径变量及其正则。按本项目 Spring MVC 的 `RequestMappingInfo.combine` 语义合并类与方法条件，逐项展开路径别名。动词未限定的 22 个方法记为 `ANY`。框架隐式处理的 HEAD/OPTIONS 可在使用说明中标注。多声明竞争同一个键时记录全部候选和来源。
- **声明路径与环境值同时保留。** 988 条条目含配置占位符。本地可证的值记录配置文件、profile 和优先级，外部配置缺失时保留原模板与原因。外部网关地址、转发前缀和实际部署状态使用独立字段或部署清单。按环境解析出的相同地址触发冲突诊断，原声明仍可追溯。
- **覆盖范围以快照为单位。** 单列直接 MVC、继承或组合注解、程序注册、其他协议、明确排除及发现失败。每次产出包括新增、消失、冲突、未判定入口和来源。WebSocket 声明与已注释的 exporter 配置进入协议清单，注册可达性待确认。服务端 Feign 提供方作为入站路由，客户端声明作为出站边。[WebSocket 声明](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/dao/WebsocketDao.java#L21) · [注册配置](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/config/WebSocketConfig.java#L10)

## 二、从服务源码到可追溯事实

| 模块 | 输入与处理 | 交给下一步的结果 |
| --- | --- | --- |
| 服务上下文 | 读取该服务的有效 Maven 依赖、实际可见源码根、有序 JAR、启动类扫描与排除条件、Spring profile、配置来源、项目规则。公共语法索引可复用，符号绑定与 Bean 候选按服务计算。 | 服务名及别名、配置候选值、资源根、classpath 指纹、Bean 候选与装配证据。 |
| Java 语义提取 | JDT 以 Java 8 语言级别解析原始目标文件，可见依赖从对应 Delombok 镜像解析。导出完整调用签名、递归泛型、注解属性及默认值、分支条件、返回与抛出、字段读写、注册点、调用点位置和编译诊断。 | 每个事实有服务、所属方法、原始文件和行列、绑定状态。对变换源码中的方法体做证据定位时回到原始目标重新解析。 |
| 框架和持久层分析 | 把 Spring MVC 绑定、Jackson、校验、Advice/AOP、Feign 与 MyBatis 事实关联到调用点。XML 用 namespace 和 statement id 关联 Mapper，解析 include、动态条件、表与操作。MyBatis-Plus / tk.mybatis 的包装条件、租户与逻辑删除由实际配置和绑定补充。 | 入口、输入、分支响应、读写与外调事实。动态 SQL、反射、多 Bean 候选及深度截断保留部分事实和缺口。 |
| 契约归集与渲染 | Python 以每条路由为根遍历带条件的依赖闭包，合并公共事实，生成规范化契约并校验。Markdown 模板读取同一份 JSON。 | 服务索引、逐路由 JSON 和中文说明、证据索引及覆盖报告。 |

证据以原始快照的相对路径和从 1 开始的位置计量。调用点匹配使用“声明类＋完整方法签名＋方法内调用点的 AST 结构位置”，必要时比较实参、上下文和候选。保留源码范围供人工打开。恢复绑定、同名同参数数目、仅行号邻近均需进一步证据。解析诊断分别统计发现文件、AST 回调、语法或绑定错误、漏配调用点和受影响路由。[原型评分逻辑](../scripts/evaluate_spike.py#L83)

### 双源绑定的批次边界

JDT 3.30.0 的回归用例使用真实 Lombok 1.18.30 对带 `@Data` 的 DTO 生成镜像。两种顺序将原始 DTO 和调用者同时传给 `createASTs`，getter 都无法绑定。只传原始调用者，两种源码中的类型名相同，getter 从镜像正确绑定为该 DTO 的成员。已测的 79/82 个调用点与 18/18 个原始位置只代表先前样本。[可执行复现](../benchmark/JdtBatchProbe.java) · [引擎样本](04-engine-selection-report.md)

1. 路由发现可共享仅语法的 Raw AST。2A 的绑定遍历以**编译单元**分组，检查整个文件的顶层、内部类型、字段和方法上的成员生成注解与 Lombok 配置。带 `@Slf4j` 的 Controller/Service 同样进入生成组。无法判断的注解或组合进入隔离组。
2. 每个服务先构建完整、版本匹配的 Delombok 镜像，并按本服务 classpath 设置 JDT。只有确定不生成成员的 Raw 单元可一起提交。每个可能生成成员的 Raw 单元单独提交，依赖 sourcepath 仅含该服务可见的镜像根。仅将所有 Lombok 文件并成第二批仍会重现遮蔽。
3. 单个 Raw 文件自身及同文件嵌套类型仍会遮蔽镜像。本类 getter、builder、链式访问器用镜像的声明签名和 Lombok 来源定向配对。原始注解/调用点保留 Raw 行列。日志字段只在注解、字段名及 lombok.config 一致时作合成绑定，并标注推导来源。重载或位置无法唯一匹配时导出候选和诊断。2A 需加上同文件、自调用、缺依赖与跨服务不可见场景再验收完整绑定器。

## 三、调用方看到的契约

路由冲突保留每个声明候选。对外 JSON 包含 `service/handler/route/request/security/responses/behavior/outbound/status/diagnostics/evidence`。用户读取单路由文件时能看到策略、证据与缺口。内部证据库和对外 Schema 分别独立版本化。[逐路由 Schema](07-http-contract.schema.json)

### Java 与 Python 的内部交换格式

Java 的 UTF-8 NDJSON 每行一个 v0.2.1 事实，公共列为 `irVersion/module/serviceContext/kind/owner/span/payload`。模块表示源码归属，共享语法事实的服务上下文为 null，同一公共类在不同服务的绑定各自有上下文。span 采用源码根相对路径、从 1 起算且含两端的行与 UTF-16 列。Python 导入时以整条事实的规范 JSON（键排序、无空白、UTF-8 原文）的 SHA-256 为 fact.id，在一个事务中写入 SQLite 的 `fact(id,module,kind,owner,span_json,payload_json,service_context)`。metadata 保存 IR 版本和快照指纹。导入时检查 IR 版本，相同事实由主键去重。独立验收脚本对库内事实逐条执行 Schema 校验，并核查公布的映射引用和源码范围。[可执行 IR Schema](08-source-fact.schema.json) · [导入与归集](../scripts/discover_routes.py)

| 阶段 | 写入事实 | Python 消费方式 |
| --- | --- | --- |
| 1 已实现 | JDT 产出单元摘要、控制器、类/方法的原始映射属性及各自范围、其他注册候选和语法诊断。Python 将本地服务名及路由引用的 bootstrap 属性作为 config 事实入库。 | 从 SQLite 读取两级映射，展开别名、合并条件，再匹配服务与本地配置，生成稳定路由 ID 和双端证据。未知表达式、归属或模式进入诊断。 |
| 2A 设计契约 | 服务上下文中的 parameter、wireMember、bean、response、policy 和 diagnostic 记录声明类型、注解值、可见注册点、返回/抛出与绑定证据。 | 归集 MVC、Resolver、Advice、Jackson 和工厂，渲染请求、响应和能确认的策略，未确认的策略显式标出。 |
| 2B 设计契约 | guard、call、effect、sql、edge 记录原始表达式及分支方向、候选重载、语句与表、带守卫的事实间关联。 | 以入口为根查表和事实 ID，跨方法关联提前退出、事务、持久化、权限及 Feign。消费方不重新推断 Java 重载。 |

结构校验覆盖每种 kind 的必填 payload。引用检查按快照和服务上下文解析 fact ID。跨服务边需有明确的提供方路由。缺绑定或恢复绑定保留原因与候选，禁止用同名方法填补。2A/2B 复用这条边界。[逐条验证命令](../benchmark/README.md)

里程碑 1 的 reports/route-inventory/latest.json 指向不可变快照。其中 manifest.json 汇总七服务，`services/<module>.json` 保存行列证据和本地路径，facts.sqlite 可查询原始事实，candidates.json 与 diagnostics.json 用于复核。同一输入重复执行会复用同一快照。换快照时 latest 记录新增与消失的路由 ID。2A/2B 在完整契约发布目录增加 `routes/<routeId>.json` 及同名 Markdown。路由 ID 取规范 JSON 数组 `[module, methods, pathTemplate, params, headers, consumes, produces]` 的 SHA-256。集合按字典序去重排序。当前清单的方法签名保留 Raw 声明类型拼写，2A 加入 JDT 绑定的完整签名。

| 内容 | 抽取与表示规则 |
| --- | --- |
| 请求 | 对 path、query、header、cookie、form、multipart part、body 及服务端 context 分别记录绑定名、Java 类型、线上的值结构、客户端必填性、默认值、条件及证据。普通 POST `@RequestParam` 若同时接受 query 与 form，使用 `queryOrForm`。query 中的整数和布尔值表示经绑定转换后的值。 |
| 上下文与覆盖 | 从实际注册的 Resolver 及 `supportsParameter` 验证注解和形参类型。`@RequestShId.required` 控制上下文是否必须。`context.shId` 的 `clientRequired` 为 false。DTO 字段若在反序列化后、校验前被 Advice 替换，记录字段路径、适用包、类型、注解例外和有效值来源。鉴权、幂等、限流和权限分支按该服务注册的规则与匹配顺序归入相应路由。[项目规则](03-v0-yaml-profile.yaml) · [实际注册](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/WebConfig.java#L18) |
| 接口策略 | `security` 必含 authentication、allowlist、signature、rateLimit、permissions、idempotency、audit、desensitization 八项。每项标记 applies、conditional、not_applicable 或 unknown，并指向注册、匹配、注解、切面的证据。规则可记录签名输入、权限表达式、限流维度和窗口、审计事件及脱敏字段。条件取自源码守卫。认证白名单命中只解释对应过滤链，各独立拦截器分别判定。 |
| 响应 | `responses[]` 保存触发类别、原始守卫、HTTP 状态、业务码、媒体类型、响应头及正文。追踪 ResponseUtil/ApiResult 完整重载、ResponseEntity、直接写 response 与异常处理。空正文、JSON null、缺失字段和可空字段各有对应表示。wireSchema 限于本地对象子集，递归类型通过该字段内部的 $defs 与本地引用表示。 |
| DTO 与 Map | 递归泛型按实际调用点代入，结合 getter、继承、注解、注册的序列化器确定 JSON 字段。对 Map 跟踪常量键、put/putAll/remove、别名和分支合并，区分必有键、条件键与未知键。查询投影可从静态 SQL 补足。不可穷举的 Map 保留可扩展属性和诊断，递归 DTO 使用本地 Schema 引用。 |

规则按框架默认、项目、服务覆盖的顺序合并。工厂以全限定类名和完整擦除形参签名为规则键，保留实际泛型返回类型。加载时验证注册点、支持参数类型和 Bean 可见性，记录缺失、歧义和未应用的规则。标准 `Long` 序列化按生效的 Jackson 配置处理，`total` 使用数值序列化器，其他上下文使用字符串表示。[工厂重载](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L44) · [字段特例](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/config/CustomLongSerializer.java#L17)

## 四、首版行为说明

针对每条路由，模板按**触发条件 → 操作对象与读写 → 结果或异常**呈现。JDT 提供分支、早退和抛出的位置，调用图把调用方条件传给 Service、DAO 和外部调用。归集层保留可达分支与执行次序。条件写入、远程请求成功、事件发布、事务提交及监听器完成是可以分别观测的事实。无事务时的监听器回退按其配置另列。LLM 润色属于后续可选展示功能。

- `behavior[]` 的守卫由原始表达式、分支结果及证据组成，包括可直接证明的早退后续条件。保留 Objects.equals、取反、短路和调用拼写，跨调用只传可证的局部守卫。必经前驱写 mustFollow，条件前驱写 conditionalFollow 并附守卫。设置组长的写入必经成员查询。查询现有组长只在 isLeader 为真时发生。写入的冲突守卫带 appliesWhen，因此仅在设置组长时要求该冲突表达式为假。取消组长直接沿跳过查询的分支写入。对不能直接证明的偏序留空并报告覆盖情况。responseRef 关联退出点与对应响应，execution 与 transaction 分列。
- Feign 先解析服务注册名或配置 URL，再组合客户端前缀、方法、路径与匹配条件，核对参数位置和提供方响应。唯一匹配记录路由 ID，歧义保留候选，仓外目标保留声明侧请求与响应。只沿可证的调用边继承行为。把事务内发起远程请求记作发起操作，远端写入与完成状态另需提供方证据。[客户端](../../xhy-5.11/xhy/xhy-common/src/main/java/com/shy/common/client/ApiClient.java#L39) · [提供方](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/server/ActivityServer.java#L25)
- 契约内的 evidence、behavior、responses 均为数组。证据、前驱及响应引用使用本文件的零基下标。重排时同步重编号。调用点可保留精确列，省略列时按整行范围解释。导出时检查引用、范围、原文守卫和前驱环。诊断分 error、warning、info，RESOLVED 可携带提示，其他状态至少有一条 error 指向受影响事实。ANY 与已废弃本身可以是提示，未知且影响调用的事实需要阻断诊断。

## 五、先用真实入口验收

先跑全量入口发现，再对下列样例做从源码到 JSON 到 Markdown 的贯通。每行都包含一种应当被验收拒绝的错误。

| 首批样例 | 需要证实的事实 | 故意改错的结果 |
| --- | --- | --- |
| 设置或取消组长 | GET，两个必填查询参数，协会由上下文注入。成功前会检查成员，设置时还检查已有组长，然后按 ID 更新。成功包只有 errno 与 errmsg。 | 改成 POST、把 shId 列为调用方必填、删掉条件写入、补上 data，或把写入证据改到相邻方法。 |
| 积分列表别名 | 同一处理方法公开两条模板路径，参数绑定名为 wx_user_openid。 | 漏掉 userScoreList，或将请求参数写成 Java 变量名 openId。[入口](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/wx/controller/WxUserPointController.java#L36) |
| 导入预览 | 文件为名为 file 的 part，startRow 默认 2，实际租户来自上下文。 | 把文件写成 JSON 字段，或报告 startRow 必填。[入口](../../xhy-5.11/xhy/xhy-api/src/main/java/com/shy/admin/controller/AdminImportController.java#L48) |
| 订单导出 | ResponseEntity 写入 XLSX 字节、媒体类型、下载头和长度。 | 将正文类型写成 JSON 数组，或丢失 Content-Disposition。[返回实现](../../xhy-5.11/xhy/xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperAdminOrderController.java#L207) |
| 事件回调 | 读取 header 和原始文本 body，返回 text/plain 的 true 或 false 文本。 | 把结果写成 JSON 布尔值。[入口](../../xhy-5.11/xhy/xhy-super-admin/src/main/java/com/shy/superAdmin/controller/SuperXinChaChaEventController.java#L28) |
| 资讯调用活动服务 | 资讯入口只在活动分类分支调用 ApiClient，配到 xhy-api 的 ActivityServer。 | 将远调写成无条件，或配到同名的本地资讯方法。[调用点](../../xhy-5.11/xhy/xhy-info-service/src/main/java/com/info/controller/admin/AdminHomeSlideController.java#L90) |
| EP-11 泛型回归 | 完整返回类型为 `ApiResult<XhyPage<DeclareExpertStatDto>>`。分页 getter 将集合暴露为 data.list，getRecords 带 JsonIgnore。响应中的 userId 为 Long 的字符串表示，total 保持数值。 | 替换内层 DTO、把 list 写成 records、把 userId 写成 JSON 整数。[入口](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/controller/AdminExpertGroupController.java#L218) · [分页 getter](../../xhy-5.11/xhy/xhy-declare-service/src/main/java/com/declare/entity/common/XhyPage.java#L51) |

**验收分两层。** 通用 Schema 约束格式，黄金断言通过 contains 按业务码、操作类型、目标、守卫和证据位置匹配。跨引用关系解引用后再比较。交换证据、响应和行为的顺序仍须通过。反例包括把可选查询设成必经、删守卫、移动写入证据和替换嵌套泛型。首批人工样例通过后，2A/2B 用同一套独立断言对真实抽取结果评分。[组长业务断言](../benchmark/contracts/mark-leader.expected.schema.json) · [EP-11 业务断言](../benchmark/contracts/expert-stat.expected.schema.json) · [执行方法](../benchmark/README.md)

## 六、实施里程碑

| 顺序 | 待实施工作 | 通过条件 |
| --- | --- | --- |
| 1　路由清单（已实现） | 按活动 Maven 模块跑原始源码 JDT 发现，写事实库、逐服务声明清单、候选与诊断。 | 现快照 4,462 个 Java 单元，逐服务合计 473 / 4,173 / 4,186，ANY 方法 22 个，含占位符路径 988 条。本地能展开 182 条，806 条保留模板。单列 1 个 WebSocket 声明。 |
| 2A　调用格式闭环 | 实现隔离批次的语义 IR、服务可见性及绑定，贯通路由 → 请求绑定/DTO/Advice → 响应线格式 → 契约与中文调用说明。 | 七个首批样例与其已标注请求/响应投影匹配。EP-11 的内层泛型、list/total/userId、导入、下载、文本响应、错误分支分别有原始证据。校验 IR 入库、未知策略降级及 Lombok 隔离。 |
| 2B　行为闭环 | 在 2A 的同一事实库中加入调用图、局部守卫、必经/条件前驱、SQL、事务、Feign 和按服务注册的策略，渲染条件化中文行为。 | 组长的取消路径和设置路径、权限/幂等/限流、异常处理及条件远调均能按结构匹配。反例须被拒绝。未确定 Bean、远端及动态 SQL 暴露诊断。 |
| 3　100 个黄金接口 | 对七服务分层选样，覆盖 Map/SQL、DTO/校验、权限、异常、AOP、事务、异步、Feign 及依赖降级。用一部分独立样本验证规则变更。 | 每服务列出样本数。按路由、输入、响应、条件/副作用和证据位置分别报告精确率、召回率、未解析数及分母。预先标注的关键断言均通过，错报和漏报可追踪，再冻结 v1。 |
| 4　七服务全量 | 写出统一快照的服务索引、逐路由 JSON、中文 Markdown 和诊断。 | 逐服务核对“产出条目数 / 已认定路由数”，标明部分解析、冲突与排除。另报“已解析绑定数 / 发现的绑定数”等静态指标，语义精确率与召回率仅在人工标注范围计算，未知行为单列。每个条目都能从索引访问且能打开原始证据。 |

里程碑 1 采用 SQLite。启用基线对账时，只有重建与计数核对均成功才原子切换最新索引。启用增量时，内容键还需包含引擎/IR/契约/规则版本、有效配置和有序 classpath 指纹。按反向依赖传播方法体、DTO、Bean 候选、Mapper XML/include 和序列化器变更。用业务码、SQL 条件、DTO 序列化、配置前缀和删除别名分别测试，要求增量与全量的路由、契约、行为及诊断一致。
