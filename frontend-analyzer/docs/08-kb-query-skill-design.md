# `console-main` + `xhy-main` 前后端联合知识库极速检索与 Skill 架构设计文档

- **文档版本**：`v1.0`
- **关联冻结基线**：前端 `fe-v1.0.0`（[07-release-fe-v1-freeze.md](07-release-fe-v1-freeze.md)） + 后端 `v1.0.0`（`contract-analyzer/out/RELEASE-v1.json`，快照 `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`）
- **配套实现文档**：[09-kb-query-skill-implementation.md](09-kb-query-skill-implementation.md)

---

## 一、背景与性能瓶颈诊断

当前已冻结的前后端联合知识库包含：
- **前端资产（`fe-v1.0.0`）**：458 篇逐页文档与契约（2,442 处页面级 API 调用）、272 个共享业务组件（59 个核心组件含经证据校验的 `behaviorSummary`）、22 份域导航图、7 份核心业务域跨页旅程（`JOURNEYS.md`）；
- **后端资产（`v1.0.0`）**：7 个微服务的 4,186 条冻结 HTTP 路由文档与契约；
- **确定性关联图谱**：1,735 条静态命中后端路由、1,734 条可反向回查至页面的双向边（`frontend-backend-links.json`）、383 条后端路由的可溯源消费响应字段（`consumer-response-fields.json`）。

当前问答慢的根因有两类，**本质均在于“缺少预构建的持久化本地索引 + 一次返回证据包的入口”**：

1. **Agent 直接翻文件模式（无索引）**：Agent 需经 5–15 轮 `list_dir` / `grep` / `read_file` 试错才能凑齐前后端证据，每轮伴随一次 LLM 往返，端到端耗时 **30–90 秒**，且消耗大量上下文 Token。
2. **内存现场建索引模式（如 `evaluate_phase4_rag.py`）**：每次调用均需从磁盘冷读 4,710 篇文档、切分 44,679 个章节分块并重建内存 BM25 倒排表，单次冷启动约 **12 秒**，而真正查询耗时不足 50 毫秒。

---

## 二、设计目标与严格红线

### 2.1 核心目标
1. **毫秒级本地检索**：离线一次性将冻结产物编译为单个持久化 SQLite（FTS5 + 关系图谱）索引文件 `out/kb-index/kb-v1.sqlite`；后续任意查询在 **< 50ms** 内完成（精确/图谱查表 **< 10ms**）。
2. **压缩 Agent 交互轮次**：通过 Workspace Skill 约束 Agent 第一轮直接调用统一查询 CLI，**1 次工具调用取回紧凑证据包**，端到端问答从 30–90 秒降至 **3–6 秒**（1–2 轮 LLM）。
3. **准确率不低于且结构化场景优于纯 RAG**：
   - 精确标识查找（路径/`routeId`/`pageId`/`componentId`）：**100%**；
   - 后端→前端影响面、精确分支守卫与消费响应字段：**100% 全量无遗漏**（彻底杜绝纯向量 RAG 的 Top-K 截断漏页问题）；
   - 产品流程、四层权限（含长文档后半段）与纯中文全链路业务问答：通过「FTS5 `## ` 零截断分块 + `pageToBackend` 图谱桥接」达到与 Phase 4 评测持平或更优水平。
4. **零外部服务与零第三方依赖**：仅依赖 Python 3 标准库 `sqlite3`（当前环境已验证 SQLite `3.50.4`，原生开启 FTS5），无需部署向量数据库、Embedding 服务或常驻守护进程。

### 2.2 严格边界（非目标）
- **只读基线零改动**：绝不修改 `console-main/`、`contract-analyzer/`、`xhy-main/` 下任何文件。
- **冻结产物零破坏**：绝不修改 `out/RELEASE-fe-v1.json`、`docs/07-release-fe-v1-freeze.md` 或任何被 `freeze_fe_v1.py --check` 覆盖的 26 个文件与 5 个目录；新增索引文件放置于独立目录 `frontend-analyzer/out/kb-index/`，Skill 放置于工作区 `.agents/skills/xhy-fullstack-kb/`。
- **本阶段不引入重型 Embedding/向量库**：保持架构极简、确定性可复现，仅在 Schema 与检索接口中预留可插拔向量扩展位。

---

## 三、方案对比与选型结论

| 方案 | 单次检索耗时 | 端到端回答耗时 | 精确标识查找 | 影响面 / 消费字段 | 纯中文模糊问法 | 维护成本 |
| --- | --- | --- | --- | --- | --- | --- |
| 纯向量 RAG（Embedding + 向量库） | 50–200ms | 3–8s | 偏弱（相似路径易混） | **差**（Top-K 必然漏页） | **最强**（同义词强） | 高（向量库 + Embedding） |
| 纯导航型 Skill（目录规则 + 读文件） | 多次 IO | 10–30s（3–5 轮） | 高（100%） | 中高（手写脚本读 JSON 慢） | 偏弱（依赖猜文件名） | 极低 |
| **本方案：Skill + SQLite FTS5 + 确定性图谱 CLI** | **< 50ms** | **3–6s（1–2 轮）** | **100%** | **100% 全量精确** | **高（87.5%+，含图谱桥接）** | **极低（单 `.sqlite` 文件）** |
| 演进态：Hybrid RAG（FTS5 + 图谱 + 向量） | 50–150ms | 3–8s | 100% | 100% | **最强（90%+）** | 中（增补 Embedding） |

**核心架构原则**：**Skill 管“问法分流 + 证据规范 + 追读策略”，SQLite 引擎管“毫秒级索引 + 确定性图谱”**——二者互补而非互斥。

---

## 四、总体架构设计

```mermaid
flowchart LR
    subgraph Offline["离线构建阶段（仅基线变更时运行一次，约 10–15s）"]
        FE["fe-v1.0.0 冻结产物<br/>458页文档/契约 + 272组件 + 7旅程<br/>frontend-backend-links + consumer-fields"]
        BE["后端 v1.0.0 冻结产物（只读）<br/>4,186 路由文档 + RELEASE-v1.json"]
        B["build_kb_index.py<br/>章节分块 + 中文二元组预分词 + 图谱入库"]
        DB[("out/kb-index/kb-v1.sqlite<br/>kb_meta / docs / exact_keys<br/>chunks / chunks_fts / edges<br/>consumer_fields / pages_meta")]
        FE --> B
        BE --> B
        B --> DB
    end

    subgraph Online["在线问答阶段（单次查询 < 50ms，总耗时 3–6s）"]
        U["用户提问"]
        S["Workspace Skill<br/>.agents/skills/xhy-fullstack-kb/SKILL.md<br/>问法分类 + 证据与权限红线"]
        CLI["query_kb.py<br/>自动分流 / 精确直查 / 图谱遍历<br/>FTS5 + pageToBackend 桥接"]
        P["紧凑证据包（Markdown / JSON）<br/>命中章节 + 图谱边 + 消费字段 + 源码证据"]
        A["Agent 生成带证据回答<br/>（必要时精准 read_file 补读单文件）"]
        U --> S
        S --> CLI
        DB --> CLI
        CLI --> P
        P --> A
    end
```

---

## 五、四类核心问法的路由与召回机制

统一入口 `query_kb.py` 按输入特征自动分流（也可由 Skill 显式指定子命令避免误判）：

### 5.1 精确标识直查（`page` / `route` / `component`）
- **触发特征**：包含 `pageId`（如 `expert__expertNoRule`）、16/64 位十六进制 `routeId`、HTTP 路径（如 `/admin/noRule/updateNoRule`）、前端路由路径（如 `/training/trainingUpdate`）或 `componentId`。
- **执行路径**：直接查询 `exact_keys` 索引表（O(1)），命中后一次性联表返回：
  - 若为前端页：页面概览 + 四层权限摘要（`pages_meta`）+ 调用的全部后端路由清单（`edges`）+ 关联旅程提示；
  - 若为后端路由：路由契约摘要 + 全部前端调用页面/组件/触发入口/守卫分支（`edges`）+ 消费响应字段（`consumer_fields`）；
  - 若为共享组件：`behaviorSummary` + 公开接口（props/emits/exposedRefMethods）+ 引用页面清单。

### 5.2 变更影响面与消费字段查询（`impact`）
- **触发特征**：询问“改了接口 X / 字段 Y 会影响哪些前端页面、组件或分支？”
- **执行路径**：直接按 `route_id_16` 或规范化 HTTP 路径查 `edges` 与 `consumer_fields` 全量结果，**永不做 Top-K 截断**。
- **精确守卫匹配**：保留按 `' ; '` 拆分后的 `guard_clauses_json`，支持按子句过滤（保证 `if (id)` 绝不误匹配 `else of if (id)`）。
- **静态命中与反向索引差异透明提示**：若查询命中如 `field__option__editor`（动态 `<component :is>`）这类无反向页面边的路由，显式提示其来自共享组件静态命中而非漏索引。

### 5.3 产品流程与四层权限自然语言查询（`search` / `perms`）
- **零截断章节分块**：沿用 Phase 4 验证通过的 `## `（及超长节 `### `）分块策略，全量 4,710 篇文档拆分为约 44,679 个分块写入 `chunks_fts`，确保如 `activitySet/JOURNEYS.md`（26,043 字符）等长文档后半段 100% 可检索。
- **原生 SQLite FTS5 跨平台中文分词策略**：
  - SQLite 默认 `unicode61` 分词器不会切分连续中文字符串，且不想引入平台相关的 C 分词插件（如 jieba/icu 动态库）。
  - 因此采用**预分词写入策略**：构建时复用与 `evaluate_phase4_rag.py` 一致的确定性 `tokenize()`（小写英文/路径按 `/` 与 `__` 分段 + 中文连续串 CJK bigram 二元组），将空格分隔的 token 串写入 `chunks_fts(title_tokens, body_tokens)`；查询时对用户输入执行同一 `tokenize()` 构造 FTS5 查询串。
  - **优点**：100% 跨 Windows/Linux/macOS 原生可用、无需外部依赖、实测与 Phase 4 BM25 召回行为高度一致。
- **结构化权限筛选（`perms`）**：直接查 `pages_meta` 支持结构化过滤（如 `--whitelist`、`--admin-perm 3`、`--hidden-but-direct-url`、`--unmatched-backend`），解决“全系统有哪些白名单页/超管门禁页”这类列表型聚合问题（任何文本 RAG 都做不好聚合列表题）。

### 5.4 全链路纯中文业务查询（`ask` 默认智能模式）
- **核心痛点**：Phase 4 评测表明，纯中文业务描述（不含任何路径/ID）单独搜 4,186 篇后端 Java 文档时，纯词法召回仅 50%（因为后端 Controller Javadoc 往往偏英文或缺少前端业务术语），但前端侧召回达 87.5%–100%。
- **图谱桥接融合（Graph-Bridged Retrieval）**：
  1. 用 FTS5 在前端侧（`side='frontend'`）检索 Top-5 文档（逐页/旅程/核心共享组件）；
  2. 用 FTS5 在后端侧（`side='backend'`）检索 Top-100 候选路由及其 BM25 相关性分；
  3. 从前端 Top-3 命中页面查 `edges`（`pageToBackend`），获取其关联的全部后端 `route_id_16`，按前端排名施加确定性图谱桥接加权（与后端自身词法得分融合排序）；
  4. 一次输出「前端最相关页面/旅程章节 + 关联后端路由契约章节 + 关键调用边（触发按钮/守卫分支/请求参数）」。

---

## 六、Workspace Skill 设计规范

遵循 Antigravity Customization System 规范，Skill 放置于工作区根目录下：
- 主指令：`.agents/skills/xhy-fullstack-kb/SKILL.md`
- 扩展参考：`.agents/skills/xhy-fullstack-kb/references/query-recipes.md`（渐进式披露，按需加载）

### 6.1 渐进式披露与 Token 控制
- 主 `SKILL.md` 控制在 **< 120 行**，平时仅将 `name` 与 `description` 注入上下文（几十 Token）；仅当用户询问 `console-main` / `xhy-main` 业务流程、页面行为、权限边界、接口契约或变更影响面时才触发加载。
- CLI 默认输出紧凑 Markdown 证据包（默认 `--max-chars 8000`），避免一次把几万字整篇文档灌入上下文。

### 6.2 Skill 必须强制的回答红线（领域防幻觉规则）
1. **先查索引再答，禁止盲翻源码**：第一轮必须先调用 `query_kb.py`，只有当证据包信息不足以回答代码级细节时，才按证据包返回的精确文件路径与行号执行 `read_file` 精准补读。
2. **严守四层权限口径**：绝不可将“左侧菜单隐藏（`meta.hidden` / `res.path`）”混淆为“前端拦截 URL 直达”（必须以 `routeAccessGuard.blocksDirectUrlByBackendMenu`、`adminPerm`、`whiteList`、`proRouter` 证据为准）。
3. **影响面必须全量报告**：回答“改动某后端接口影响哪些前端”时，必须使用 `query_kb.py impact`，严禁凭 `search` 的 Top-5 猜测受影响页面数。
4. **证据可溯源**：回答中必须引用具体 `pageId`、后端 `routeId`（16 位前缀）、`callId` 或源码文件行号，并如实区分“未匹配到后端契约”与“无后端接口调用”。

---

## 七、快照一致性与可选演进路线

### 7.1 快照一致性保护
`kb_meta` 记录构建时读取的：
- `fe_release` (`fe-v1.0.0`)、`fe_source_hash`（与 `out/RELEASE-fe-v1.json` 一致）
- `be_release` (`v1.0.0`)、`be_snapshot`（与 `contract-analyzer/out/RELEASE-v1.json` 一致）
- `schema_version` (`kb-index/1.0`)

`query_kb.py` 每次启动仅对比 `kb_meta` 与两份 `RELEASE*.json` 的快照字段（< 2ms）；若基线升级导致快照不一致，输出明确 `STALE_INDEX_WARNING` 提示执行 `python frontend-analyzer/scripts/build_kb_index.py` 重建。

### 7.2 面向未来的可选 Hybrid RAG 扩展（Phase B，当前不做）
若后续出现以下场景之一，再平滑扩展为 Hybrid RAG（无需重构现有表和 Skill）：
1. 高频出现**零字面重合的纯口语/同义词查询**导致 FTS5 召回率无法满足需求；
2. 需要对外提供独立 HTTP/Web 问答服务（非 Coding Agent 场景）。

扩展方式仅需在 `kb-v1.sqlite` 增加一张 `chunk_embeddings(chunk_rowid, model_id, vec_blob)` 表，在 `query_kb.py` 的 `search`/`ask` 中以 RRF（Reciprocal Rank Fusion）融合 FTS5 与向量分；**精确直查与图谱影响面路径保持 100% 确定性不变**。

---

## 八、验收标准

1. **查询性能**：单次 `query_kb.py` 进程执行含 SQLite 查询，精确/影响面查询 **P95 < 150ms**（纯 SQLite 查询 < 10ms），全文 FTS5 + 图谱桥接查询 **P95 < 250ms**（纯 SQLite 查询 < 50ms）；冷构建 `build_kb_index.py` **< 25s**。
2. **检索准确率**：使用 `benchmark/rag-joint-eval/queries.json` 全部 **44 条用例**驱动 `query_kb.py` 评测，结果不低于 Phase 4 冻结门槛：
   - 产品与权限检索（18 题，含长文档后半段）：Top-5 ≥ 90%，事实命中率 ≥ 90%，MRR ≥ 0.75；
   - 全链路纯中文业务问法（8 题，图谱桥接）：双侧 Top-5 ≥ 87.5%；
   - 全链路精确标识查找（8 题）：双侧 Top-5 ≥ 87.5%（目标 100%）；
   - 影响面与消费字段图谱（10 题）：精确通过率 **100%**。
3. **冻结基线无回归**：落地完成后执行 `python frontend-analyzer/scripts/freeze_fe_v1.py --check` 仍返回 `passed: true`（0 误差），且 `console-main` / `contract-analyzer` 保持严格只读未变更。
