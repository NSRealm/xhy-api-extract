# 初版总体技术架构（v0 Draft — 未冻结）

> 本文存档引擎选型前的设计。当前实施以[评审修订版](06-implementation-plan.md)为准，其中给出了已选引擎、逐路由交付物、首版行为说明与验收顺序。

## 1. 设计目标与原则

1. **只读离线分析**：不修改业务源码、不启动微服务、不依赖生产/测试中间件，支持完整 Classpath 与缺失依赖降级两种模式。
2. **双层职责严格隔离**：
   - **Java 原生语义分析核心（独立 CLI）**：承担所有依赖 AST、类型系统、符号解析、泛型展开、重载决议、继承层次、调用目标解析、数据流/控制流、MyBatis/SQL 语法解析的静态分析任务。
   - **Python 编排与契约归集层**：承担全库/单服务任务编排、调用图遍历、接口级依赖闭包计算、YAML Profile 语义归集、SQLite 索引管理、增量缓存、覆盖率统计、Markdown/报告渲染以及二期 LLM 批处理。**绝不在 Python 中重写 Java 类型系统或符号解析。**
3. **零静默启发式猜测（认知完整性）**：解析失败、动态调用、多实现类歧义、动态 Map 键、不可解析动态 SQL 必须显式记录状态与不确定性来源；**准确性 > 解析率 > 扫描速度**。
4. **可扩展与可替换**：保留引擎级替换边界（Spike 选出唯一主引擎后仅实现该引擎，不提前做过度抽象的通用 AST 层）；采用「框架 Adapter + 分层 YAML Profile + SPI 兜底」支持跨 Spring 项目复用。

## 2. 分层架构图

```mermaid
flowchart TD
    SRC["业务源码仓库 (只读)\n7 微服务 + xhy-common + xhy-biz + XML"] --> JAVA_CLI
    CP["Classpath 模式\nFull JARs / Degraded 缺失依赖"] --> JAVA_CLI
    PROF["分层 YAML Profile\nbase-spring -> project -> service"] --> JAVA_CLI
    PROF --> PY_ORCH

    subgraph JAVA_CLI["Java 语义分析 CLI (唯一主引擎: 待 Spike 锁定)"]
        J1["预处理层\n源码索引 / Lombok 处理策略"]
        J2["语义解析内核\n类型 / 泛型 / 继承 / 重载 / 调用边"]
        J3["框架与专项分析器\nSpring路由 / MapShape / MyBatis+JSqlParser / AOP"]
        J4["版本化 IR 导出器\n含原始事实 + 证据 + 解析状态 + 未解析项"]
        J1 --> J2 --> J3 --> J4
    end

    J4 -->|"Versioned JSON IR\n(Schema 校验)"| SQLITE["SQLite 持久化索引\n+ 方法级/规则版本化缓存"]

    subgraph PY_ORCH["Python 编排与契约层"]
        P1["统一调用图 & 接口依赖闭包\n本地调用 / Feign远程 / SQL / AOP / 异步"]
        P2["规则归集器\n隐式参数 / 鉴权白名单 / 权限切面 / shId租户"]
        P3["多维覆盖率与质量诊断\n路由/入参/出参/Map/SQL/Feign/租户/未解析统计"]
        P4["文档与切片渲染器\nJSON契约 + Markdown文档 + 诊断报告"]
        P5["二期预留: LLM 行为语义层\n基于静态事实 + 依赖闭包 + 原始源码切片"]
    end

    SQLITE --> P1 --> P2 --> P3 --> P4
    P2 -.-> P5
```

## 3. 模块边界与关键机制（v0 草案）

### 3.1 统一源码索引 + 独立服务上下文
- 全部模块（`xhy-common` + 29 个 `xhy-biz-*` + 7 个微服务）进入统一符号与类型索引，避免重复解析公共模块。
- 同时为每个可部署微服务保留独立的**服务上下文**（可见模块集合、运行配置与安全规则覆盖、Bean 装配候选范围、路径前缀），确保 Feign 解析与多实现类装配不会跨服务串台。

### 3.2 四层扩展机制
1. **通用语言分析层**：纯 Java AST、类型系统、调用边、控制流/数据流，零框架/业务硬编码。
2. **框架适配层（Framework Adapter）**：Spring MVC/Web、Spring Security、OpenFeign、MyBatis / MyBatis-Plus / tk.mybatis、JSR-303 校验、Lombok。
3. **项目 YAML Profile 层**：三层继承（`base-spring.yaml` → `project-profile.yaml` → `service-override.yaml`），声明响应包装器、错误工厂、隐式注入注解、权限切面注解、安全白名单入口类等。
4. **自定义 SPI 插件层（兜底预留）**：第一阶段仅预留 Java SPI 与 Python Hook 接口，不建复杂插件管理系统；仅当声明式 YAML 无法表达复杂数据流/控制流时介入。

### 3.3 版本化增量缓存键设计（草案）
每个方法/文件节点的缓存键包含：
`hash(source_content, dependency_signature_hash, ir_schema_version, engine_version, profile_hash, plugin_version, classpath_mode)`
任一规则、Schema 或插件版本变更自动触发对应受影响节点失效重算，防止脏缓存。

## 4. 当前阶段与冻结门禁

| 阶段 | 目标 | 冻结项 |
|------|------|--------|
| **Phase 0（当前）** | 环境审计 + v0 草案 + 15 接口基准集 + 三引擎 Spike + 全库压测 | **锁定唯一 Java 语义分析主引擎** |
| **Phase 1** | 基于选定引擎完善正式架构、完整 IR Schema、SQLite 索引、MapShape/SQL/隐式契约算法与 YAML Profile | 冻结 v1 IR Schema 与 Profile Schema |
| **Phase 2** | 核心实现 + 100 接口黄金回归验证集 | 达到质量门槛后放行全量 |
| **Phase 3** | 全量 7 服务（4,400+ 接口）静态分析 + 覆盖率诊断报告 | 决定是否启动二期 LLM 行为层 |
