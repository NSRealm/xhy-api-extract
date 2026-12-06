# Java 静态语义分析引擎选型与可行性验证报告（Phase 0 Spike）

> 评估日期：2026-12-05 | 业务源码：`e:\CodeToSummary\xhy-5.11\xhy`（严格只读，零修改）
> 候选引擎：**JavaParser + SymbolSolver 3.26.2** vs **Spoon 10.1.1 (JDT 3.29.0)** vs **Eclipse JDT 3.30.0**

---

## 1. 结论先行：唯一主分析引擎推荐

**推荐选定：`Eclipse JDT (org.eclipse.jdt.core)` 作为唯一 Java 原生语义分析主引擎**（淘汰 JavaParser + SymbolSolver 与 Spoon，不长期维护三套引擎）。

### 核心决策依据（实测压倒性优势）
1. **准确性与缺失依赖容错断层领先**：
   - 在**缺失第三方依赖（Degraded, 0 JARs）**环境下，Eclipse JDT 精确率 **100.0%**、召回率 **67.07%（55/82）**，全部本地调用（18/18）与重载方法（19/19）均正确解析；而 **JavaParser + SymbolSolver 发生严重级联崩塌**（召回仅 **59.76%**，因单个参数或父接口缺失导致外层本地 Service/DAO 调用整体变为 `UNRESOLVED`）。
   - 在**完整 Classpath + 原始源码（Full-Raw）**环境下，Eclipse JDT 精确率 **100.0%**，全部非 Lombok 调用 **100% 全解（68/68）**；JavaParser 仍因 Lombok 参数级联崩塌丢失 3 个非 Lombok 业务调用（含 `MemberService#searchMembers` 重载与 `COSClientUtils#uploadContent`）。
2. **目标仓库的扫描开销**
   - 在 Full-Delombok 模式下仅分析 **13 个基准文件**，JavaParser 峰值堆内存已飙升至 **2,137.2 MB**（13.4s），几乎无法在常规 4GB JVM 内完成 4,462 文件的全量符号解析；
   - **Eclipse JDT** 在同样 13 文件上仅耗时 **3.3s**、峰值内存 **295.7 MB**（内存 **7.2x 更低**、速度 **4x 更快**）；
   - 启用绑定的全库扫描在 Full 模式耗时 **28.7s / 550.0 MB**，Degraded 为 **15.9s / 603.7 MB**。JDT 收到 **4,462/4,462** 个文件的 AST 回调，计到 **473 个 Controller、4,173 个直接映射方法**。逐符号绑定、编译诊断与路由产出另行验收。
3. **Spoon 的结构性短板**：
   - 必须一次性构建全库 `CtModel`（4,456 类型），即便只查 13 个文件也要耗费 **37.3s / 1,062–1,660 MB**，无法优雅支持按文件/按方法的轻量增量解析；
   - Degraded 模式下暴露了 **JVM Classpath 泄漏问题**（误将自身依赖的 `commons-lang3` 注入目标项目符号解析）；
   - 与 `-javaagent:lombok.jar` 冲突直接抛出 `SpoonException: SourcePosition values must be ascending or equal [888, 887]` 崩溃。
4. **Lombok 与源码行号保真最优解**：
   - 实测发现纯 Delombok 会导致行号偏移最高达 **94 行**（8/18 基准单元偏移），破坏源码证据精确溯源；
   - 实测发现 Eclipse JDT 独有能力：搭配 `-javaagent:lombok.jar` 在基准集上可达到 **82/82（100% 精确率 + 100% 召回率 + 0 行号偏移）**，但在全库压测中暴露了独立非 OSGi JVM 下 `lombok.eclipse.EcjAugments` 的已知类加载限制；
   - **落地选择为原始目标文件加 Delombok 依赖符号源。** 评审时的临时试验匹配 **79/82** 个调用点，18/18 个方法的原始证据范围与 Raw 一致。剩余 3 项是本类日志调用。正式实现还需提供可复跑模式、逐服务绑定和同批源码互引测试。[双源实测](05-implementation-plan-review.md#L58)

---

## 2. 实测数据总表

### 2.1 15 复杂接口 + 3 深度 Service 方法基准集（共 82 个手工核验调用点）

> 表内正确与错误沿用 Phase 0 的声明类和参数个数判据。精确率的分母是已配对且已绑定的调用，召回率的分母是 82。返回类型列只核对外层类型及实参数量。线上字段形状与递归泛型由独立的契约验收判定。[评分器](../scripts/evaluate_spike.py#L69)

| 引擎 | Classpath | Lombok | 正确 | 错误 | 歧义 | 未解析 | 未配对 | 精确率 | 召回率 | 外层返回类型及实参数量 | 位置 | 耗时 ms | 堆内存采样 MB |
| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- | ---: | ---: |
| Eclipse JDT 3.30.0 | Degraded | Raw | 55 | 0 | 0 | 27 | 0 | 100% | 67.07% | 18/18 | 原始 | 2,841 | 171.7 |
| JavaParser 3.26.2 | Degraded | Raw | 49 | 0 | 0 | 33 | 0 | 100% | 59.76% | 18/18 | 原始 | 9,978 | 1,294.0 |
| Spoon 10.1.1 | Degraded | Raw | 56* | 0 | 0 | 26 | 0 | 100% | 68.29%* | 18/18 | 原始 | 35,592 | 989.2 |
| Eclipse JDT 3.30.0 | Full | Raw | 68 | 0 | 0 | 14 | 0 | 100% | 82.93% | 18/18 | 原始 | 3,543 | 197.9 |
| JavaParser 3.26.2 | Full | Raw | 65 | 0 | 0 | 17 | 0 | 100% | 79.27% | 18/18 | 原始 | 9,945 | 1,344.5 |
| Spoon 10.1.1 | Full | Raw | 68 | 0 | 0 | 14 | 0 | 100% | 82.93% | 18/18 | 原始 | 37,299 | 1,061.8 |
| Eclipse JDT 3.30.0 | Full | Delombok | **78** | 0 | 0 | 0 | **4** | 100% | **95.12%** | 18/18 | 最大偏移 94 行 | 3,319 | 295.7 |
| JavaParser 3.26.2 | Full | Delombok | **78** | 0 | 0 | 0 | **4** | 100% | **95.12%** | 18/18 | 最大偏移 94 行 | 13,361 | 2,137.2 |
| Spoon 10.1.1 | Full | Delombok | **78** | 0 | 0 | 0 | **4** | 100% | **95.12%** | 18/18 | 最大偏移 93 行 | 28,591 | 1,659.8 |
| Eclipse JDT 3.30.0 | Full | Java agent | 82 | 0 | 0 | 0 | 0 | 100% | 100% | 18/18 | 原始 | 10,080 | 461.2 |
| Eclipse JDT 3.30.0 | Degraded | Java agent | 66 | 0 | 0 | 16 | 0 | 100% | 80.49% | 18/18 | 原始 | 4,605 | 589.5 |
| Spoon 10.1.1 | Full | Java agent | — | — | — | — | — | — | — | — | SourcePosition 异常 | — | — |

> \* 注：Spoon 在 Degraded 模式多出的 1 个 `external_lib`（`EP-14` `StringUtils.isBlank`）实为 Spoon 自身 shaded JAR 内的 `commons-lang3` 泄漏所致，非真实隔离降级解析。

### 2.2 全仓库基础索引压力测试（7 微服务、473 Controller、4,173 个直接映射方法）

| 引擎 | 模式 | 绑定设置 | 收到的 AST / 文件或模型类型数 | 检出 Controller | 检出直接映射方法 | 总耗时 | 堆内存采样 | 运行情况 |
|------|------|----------------------|----------------:|----------------:|-------------:|-------:|-----------:|--------|
| **Eclipse JDT 3.30.0** | Full (460 JARs) | **是** (`resolveBindings=true`, 分批 400 文件) | **4,462 / 4,462** | **473** | **4,173** | **28.7 s** | **550.0 MB** | 稳定（0 失败） |
| **Eclipse JDT 3.30.0** | Degraded (0 JARs) | **是** (`resolveBindings=true`, 分批 400 文件) | **4,462 / 4,462** | **473** | **4,173** | **15.9 s** | **603.7 MB** | 稳定（0 失败） |
| **Eclipse JDT 3.30.0** | Full + `-javaagent:lombok` | 是 | 中断 | — | — | — | — | **失败**：独立 JVM 触发 `NoClassDefFoundError: lombok/eclipse/EcjAugments` |
| **Spoon 10.1.1** | Full (460 JARs) | 是（全量 `CtModel`） | 4,456 types | 473 | 4,173 | 30.7 s | 1,096.5 MB | 稳定，但内存 2x 且无法按文件懒解析 |
| **JavaParser 3.26.2** | Full (460 JARs) | **否**（仅语法扫描；开符号解析 13 文件即占 2.1GB） | 4,462 / 4,462 | 473 | 4,173 | 6.9 s | 326.9 MB | 仅语法快；全库开 SymbolSolver 极易 OOM |

---

## 3. 关键差异深度剖析

### 3.1 JavaParser + SymbolSolver 的致命缺陷：级联解析崩塌与堆内存膨胀
在 `xhy-5.11` 真实源码上，JavaParser 暴露出两项工程级硬伤：
1. **单点缺失导致整条调用链级联崩塌**：
   - `EP-05`：`memberService.searchMembers(memberSearchBo, principal.getUserId(), principal.getAdminBranch(), principal.getIsAdmin())` 中仅第 3 参是 Lombok getter，JavaParser 无法推导该实参类型便直接放弃解析外层 `MemberService#searchMembers`；
   - `EP-09`：`cosClientUtils.uploadContent(articleBo.getContent(), admin.getShId())` 与 `CommonUtil.isNotBlank(...)` 同样因实参为 Lombok getter 而整条崩塌；
   - `SVC-01`（Degraded）：`expertGroupUserDao` 继承 `IService<T>`（缺失 jar），导致定义在本地源码中的 `getUserIdsByPage` 也直接抛出 `UnsolvedSymbolException: IService`；
   - `EP-15`（Degraded）：`esInfoSetService.searchByCondition(..., pageable, ...)` 因参数 `Pageable` 缺失 jar 而整条本地 Service 调用崩塌。
   - 相比之下，**Eclipse JDT 的 ECJ 编译器内核在以上全部场景下均保持 100% 精确解析**。
2. **SymbolSolver 堆内存失控**：
   - 仅解析 13 个基准文件，JavaParser 的 `JavaParserTypeSolver` 在 `full-delombok` 下就消耗了 **2,137.2 MB** 堆内存（因为递归按需 parse 关联 `.java` 文件并驻留完整 AST 缓存）。扩展到 473 个 Controller（4,173 端点）与深层调用链时，需要复杂的分片重建与手工清缓存，稳定性远不如 Eclipse JDT。

### 3.2 缺失依赖、私有依赖与 Lombok 限制边界总结（对应要求 9）
| 限制因素 | 实测影响范围 | 处理对策 |
|----------|--------------|----------|
| **缺失外部三方依赖（Degraded）** | 外部库方法（PageHelper/FastJSON/Hutool/Spring Data）、MyBatis-Plus `LambdaQueryWrapper`/`IService` 及 `tk.mybatis Example` 等继承自外部 JAR 的调用退化为 `UNRESOLVED`（占基准集 16/82 ≈ 19.5%）；但 **Eclipse JDT 下 100% 本地业务调用、重载与 Feign 接口仍精确解析** | 优先通过只读 POM 镜像自动解析真实 Classpath；当目标项目存在无法拉取的私有 JAR 时，自动降级并显式标记 `MISSING_EXTERNAL_DEPENDENCY` |
| **私有依赖（`xhy-5.11`）** | 全库仅 3 个华夏银行私有 jar（`bcprov/bcpkix-jdk15on-1.59`、`kayak-envelope-1.0`），已随仓库提交，**零缺失**；其余 457 个外部依赖均可在 Maven Central 解析 | POM 镜像脚本自动识别本地 vendor jar 并安装至隔离 `.m2` |
| **Lombok 合成成员（43.5% 文件）** | JDT Full-Raw 有 14/82 个未解析调用。Full-Delombok 的 SVC-01 有 4 项超出评分器的行号窗口。独立 JVM 的 Java agent 在全库压测中出现 EcjAugments 类加载异常。 | 原始目标加 Delombok 依赖为首选。输出原始证据位置，单列本类合成成员和日志绑定缺口。 |
| **跨模块同名类与服务上下文** | 盘点中发现如 `MemberService` 同时存在于 `xhy-es` 与 `xhy-biz-member`（包名不同，但在跨服务分析时需防止 Bean 注入候选串台） | 源码统一建索引，但每个微服务保留独立 `ServiceContext`（限定可见模块与 Bean 装配集合） |

### 3.3 工程接入与二次开发成本评估
- **Eclipse JDT 接入注意点（已在 Spike 中踩坑验证并解决）**：
  - `org.eclipse.jdt.core` 的 Maven POM 使用 OSGi 版本范围（如 `[3.20.0,4.0.0)`），在 JDK 11 下会错误拉取 Java 17 编译的 `org.eclipse.core.runtime:3.35.0`。**已通过 `<dependencyManagement>` 锁定 Eclipse 2022-06（JDK 11）平台依赖集彻底解决**（若未来升级工具运行环境至 JDK 17+，可直接用最新 JDT `3.40+` 同样锁定平台版本）。
  - AST API 非常成熟：原生提供 `CompilationUnit.getLineNumber/getColumnNumber`、精确的 `ITypeBinding`/`IMethodBinding`（含泛型实参展开 `getTypeArguments()`、擦除 `getErasure()`、方法重载决议、`isRecovered()` 诚实标记）、局部数据流/控制流遍历，非常适合后续实现 **MapShape 抽象数据流**、**ResponseUtil 解包** 与 **shId 租户传播分析**。

---

## 4. 选型后的实施顺序

Eclipse JDT 作为 Java 分析引擎。先对账七服务路由，在首批真实入口上同时生成调用契约、条件行为和证据，再扩展黄金回归。全库性能试验和调用点得分独立报告。[当前实施方案](06-implementation-plan.md)

100 个黄金接口覆盖七服务。通过字段、分支、证据、错报和漏报验收后冻结 v1，再按源码路由基线发布全量产物。
