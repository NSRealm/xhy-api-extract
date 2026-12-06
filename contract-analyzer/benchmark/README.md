# 15 复杂接口 + 3 深度 Service 方法基准事实集（Ground Truth）

引擎基准从七个服务选取 15 个端点和 3 个 Service 方法，共 **82 个手工标注调用点**。契约验收另外检查调用方收到的字段、条件及写入行为。两个基准各自报告结果。[引擎标注](ground-truth-15.json) · [实施方案](../docs/06-implementation-plan.md)

## 维度覆盖矩阵

| 复杂维度 | 覆盖样本 |
|----------|----------|
| **Lombok（`@Data` / `@Slf4j` / 合成 getter/setter / 方法引用）** | EP-01, EP-05, EP-06, EP-09, EP-12, EP-14, EP-15, SVC-01, SVC-02 |
| **多层泛型（`ApiResult<ApiPageInfo<T>>` / `ApiResult<XhyPage<T>>` / `List<T>`）** | EP-03, EP-08, EP-10, EP-11, EP-15, SVC-01 |
| **方法重载（Service 重载 / 私有方法重载 / `ResponseUtil` / `ApiResult` 重载）** | EP-01, EP-03, EP-05, EP-10, EP-12, EP-13, EP-14, SVC-01 |
| **`ResponseUtil` 包装与 `Object`/`Map<String, Object>` 响应** | EP-01, EP-02, EP-04, EP-05, EP-07, EP-13, EP-14, SVC-03 |
| **跨方法返回值传播（Controller → 私有方法 / Service）** | EP-01, EP-14, SVC-01, SVC-03 |
| **MyBatis-Plus `LambdaQueryWrapper` & `tk.mybatis` `ZPExample`** | SVC-02, SVC-03 |
| **FeignClient 跨服务调用（调用方 + `/server/**` 服务端配对）** | EP-08 (`ActivityServer`), EP-09 (`InfoAuditClient`), EP-13 (`MemberClient` + `ApiClient`), EP-15 (`ServerController`) |
| **自定义参数注入（`@RequestShId` / `@RequestUser` / `@LoginInfo`）** | EP-01~06, EP-10~14 |
| **权限与横切切面（`@AdminPerm` / `@RoleLimit` / `@Idempotent` / `@AdminOperateLog` / `@DesensitizationData`）** | EP-05, EP-06, EP-07, EP-12 |
| **`shId` 多租户传递与隔离（`setShId` / `getByIdAndShId` / `TenantContext` / `Example`）** | EP-01, EP-04, EP-09, EP-12, EP-15, SVC-03 |
| **路径占位符（`${minaCp.name}` / `${application.prefix}`）** | EP-07, EP-13 |
| **第三方外部依赖（PageHelper / Spring Data / FastJSON / Hutool / Commons-Lang3）** | EP-10, EP-14, EP-15, SVC-01 |

## 引擎评分的范围

已有评分器按名称、实参数量和位置窗口匹配调用点。对已匹配点核对声明类及形参数量，统计 CORRECT、WRONG、AMBIGUOUS、UNRESOLVED，并将超出窗口或未访问的点单列为 CALL_SITE_MISSING。Full-Delombok 的当前复算结果是 78 个正确配对、4 个位置未配对。返回类型得分仅检查外层类型与实参数量。[评分实现](../scripts/evaluate_spike.py#L69) · [修订后的选型表](../docs/04-engine-selection-report.md#L37)

## HTTP 契约与 IR 离线验收

从 `contract-analyzer` 目录运行自检。需要 Python 3.9+。仓库附带固定版本的 jschon 和 rfc3986 通用 wheel，脚本先检查 SHA-256，再从临时目录加载校验器和本地 Draft 2020-12 元模式。运行无需 pip 安装。[自检脚本](test_contract_examples.py) · [依赖与校验值](../scripts/offline_schema.py)

```powershell
python benchmark/test_contract_examples.py
```

上面的 Python 命令同样适用于 Windows PowerShell 5.1。若 `python` 尚未加入 PATH，可使用已安装的 Windows Python 启动器。

```powershell
py -3 benchmark/test_contract_examples.py
```

允许执行本地 ps1 的环境还可使用兼容入口，或用 `-Python` 指定解释器。Python 的退出码会传回调用端。

```powershell
.\benchmark\test-contract-examples.ps1
```

| 对象 | 核验内容 |
| --- | --- |
| 设置或取消组长 | 按业务码匹配五个响应，按表和操作匹配读写，按原文和分支方向匹配提前退出。解引用并区分必经的成员查询、条件性的组长查询，按文件核对原始行列、守卫与写入位置。[样例](contracts/mark-leader.json) · [断言](contracts/mark-leader.expected.schema.json) |
| EP-11 专家统计 | 用独立字段投影检查嵌套类型、data.list 与 total、userId 与 reviewedCount 的线上类型，以及 records 缺省。[投影](contracts/expert-stat.projection.json) · [断言](contracts/expert-stat.expected.schema.json) |
| 格式和关联 | 三组数组同步重排后应通过。丢策略、错前驱、错响应、裸布尔 wireSchema、远程引用及孤立列号均须失败。RESOLVED 可带 warning 和 info，存在 error 时需降级。[对外 Schema](../docs/07-http-contract.schema.json) |
| 内部事实 | 可选 `--facts` 从 SQLite 重建每行 IR，以离线 Draft 2020-12 校验器逐条验证。[内部 Schema](../docs/08-source-fact.schema.json) |

对 2A/2B 新生成的契约，使用 `--case mark-leader --candidate <文件>` 或 `--case expert-stat --candidate <文件>` 独立指定预期接口和待验文件。断言按事实结构匹配，引用在文件内解引用。

已有申报服务 classpath 时，可在 JDK 11 下编译原始 LongToJsonConfig、序列化器和日期工具，用真实 Jackson 检查 Boolean、Date、LocalDate 及 Double 的 13 项行为。[配置探针](test_jackson_rules.py)

`classpaths/*.classpath.txt` 中的相对路径以清单所在目录为基准。需要读取业务源码的命令默认使用项目目录旁的 `../xhy-5.11/xhy`。

```powershell
python benchmark/test_jackson_rules.py
```

## 发布并校验对外 HTTP 契约

从路由快照和现有分析产物生成符合 HTTP Schema v0.2.1 的逐路由 JSON。成功后，`out/http-contracts/latest.json` 指向已校验的快照。清单提供各服务索引和解析状态汇总。缺少配置、绑定或行为证据的路由标为 `PARTIAL`，诊断指向受影响的字段。[导出器](../scripts/export_http_contracts.py) · [对外 Schema](../docs/07-http-contract.schema.json)

```powershell
python scripts/export_http_contracts.py
python scripts/export_http_contracts.py --check
python benchmark/test_contract_examples.py --export out/http-contracts
```

导出和 `--check` 都核对逐路由 Schema、源码证据、行为前驱和 Feign 路由引用。`--export` 对快照中的 `markLeader` 与 `expertStat` 运行完整格式和独立业务断言。组长接口的通用限流断言依据 `RateLimitConfig` 对 `/admin/**` 的提前放行分支。[独立验收脚本](test_contract_examples.py)

## Golden-100 L2 关键触发条件与执行顺序

从 `contract-analyzer` 目录运行以下命令。评测复用 Golden-100 的主验证集和独立留出集，对选中的接口逐条核对 1–3 个源码事实。标注以目标、调用点与关键守卫为条件证据，以关键读写或事件调用的源码位置为顺序证据。 [源码标注](golden-100/behavior-assertions.json)

```powershell
python scripts/evaluate_golden_100.py
python benchmark/test_golden_behavior.py
```

静态层按导出契约的守卫、必经前驱和分支前驱评分。说明层匹配有源码证据的步骤，核对条件文本、步骤编号及同一步骤中的明确先后表述。报告分别给出可判定断言的精确率和全部断言的覆盖率。说明召回率另列已有说明口径，缺少说明和证据不足的断言可逐项追踪。 [评测报告](../reports/golden-100/evaluation.md) · [评测明细](../reports/golden-100/evaluation.json)

## 重建七服务路由清单

需要 JDK 11 与 Python。命令使用仓库的 Maven 3.9.9 与现有离线缓存构建正式 JDT 模块。清单生成后再与人工基线对账。用 `--source` 可选择源码，`--output` 可选择目录。其他快照可省略 5.11 的固定计数检查。[Java 抽取器](../route-discovery/src/main/java/com/codetosummary/routes/RouteDiscovery.java) · [归集入口](../scripts/discover_routes.py) · [独立基线](routes-5.11.json)

```powershell
python scripts/discover_routes.py --check-baseline
python benchmark/test_route_inventory.py
$latest = Get-Content -Raw reports/route-inventory/latest.json | ConvertFrom-Json
$folder = Join-Path reports/route-inventory/snapshots $latest.snapshot
python benchmark/test_contract_examples.py --facts (Join-Path $folder facts.sqlite)
```

manifest 汇总七服务的路径、占位符、冲突与候选。services 下的索引保存声明模板、本地展开结果和源码范围。每条 mappingFactId 均可回查 facts.sqlite 的 fact.id。candidates 单列 WebSocket 等待确认的注册，diagnostics 保存语法与映射缺口。部署可达性和外部配置需要对应环境的证据。[当前清单](../reports/route-inventory/latest.json)

## 重现双源 JDT 批次问题

先构建正式 JAR，再运行探针。它创建临时 Java 源码，用 Lombok 生成镜像。原始 DTO 和调用方同批的两种传入顺序均无法绑定 getter，隔离调用方后绑定成功。[探针](JdtBatchProbe.java)

```powershell
$probe = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
java -cp route-discovery/target/route-discovery-0.2.1.jar benchmark/JdtBatchProbe.java $probe .m2/org/projectlombok/lombok/1.18.30/lombok-1.18.30.jar
```
