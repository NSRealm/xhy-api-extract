# `console-main` + `xhy-main` 联合知识库本地检索与 Skill 实现文档

- **文档版本**：`v1.0`
- **对应设计文档**：[08-kb-query-skill-design.md](08-kb-query-skill-design.md)
- **目标运行环境**：Windows PowerShell 5.1 / Linux / macOS，Python 3.10+（仅使用标准库 `sqlite3`，已实测本机 SQLite `3.50.4` 原生支持 FTS5）

---

## 一、新增文件清单与隔离边界

所有新增文件严格避开已冻结的 `fe-v1.0.0` 校验范围（[freeze_fe_v1.py](../scripts/freeze_fe_v1.py) 校验的 26 个文件与 5 个目录）以及只读仓库 `console-main/`、`contract-analyzer/`、`xhy-main/`：

| 文件路径 | 职责 | 是否受 `freeze_fe_v1 --check` 影响 |
| --- | --- | --- |
| `frontend-analyzer/scripts/build_kb_index.py` | 离线读取冻结产物，原子构建 `out/kb-index/kb-v1.sqlite` | 否 |
| `frontend-analyzer/scripts/query_kb.py` | 毫秒级本地混合检索与图谱 CLI（供 Skill 与开发者调用） | 否 |
| `frontend-analyzer/out/kb-index/kb-v1.sqlite` | 预构建持久化 SQLite 索引库（FTS5 + 图谱 + 元数据） | 否（独立子目录） |
| `.agents/skills/xhy-fullstack-kb/SKILL.md` | Antigravity Workspace Skill 主指令（渐进式披露） | 否 |
| `.agents/skills/xhy-fullstack-kb/references/query-recipes.md` | 进阶组合查询示例与排查手册（按需读取） | 否 |
| `frontend-analyzer/benchmark/tests/test_kb_index.py` | 功能单测 + 44 题准确率对齐 + 延迟基准 + 快照告警测试 | 否 |

---

## 二、SQLite 数据库 Schema（完整 DDL）

```sql
PRAGMA journal_mode = OFF;
PRAGMA synchronous = OFF;
PRAGMA temp_store = MEMORY;

-- 1. 索引元数据与快照锚点
CREATE TABLE kb_meta (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL
);
-- 必写键：schema_version('kb-index/1.0'), built_at_utc, fe_release, fe_source_hash,
--         be_release, be_snapshot, total_docs, total_chunks, total_edges, total_consumer_fields

-- 2. 文档主表（458 前端页 + 7 域旅程 + 272 共享组件 + 4,186 后端路由 = 4,923 篇）
CREATE TABLE docs (
    doc_id TEXT PRIMARY KEY,          -- fe:<pageId> | journey:<domain> | comp:<componentId> | be:<service>:<rid16>
    side TEXT NOT NULL,               -- 'frontend' | 'backend'
    doc_kind TEXT NOT NULL,           -- 'fe_page' | 'fe_journey' | 'fe_component' | 'be_route'
    title TEXT NOT NULL,
    domain TEXT,                      -- 前端菜单域（如 activitySet）
    service TEXT,                     -- 后端服务名（如 xhy-api）
    route_id_16 TEXT,                 -- 后端 16 位 routeId 前缀
    route_id_full TEXT,               -- 后端 64 位完整 routeId（如有）
    http_method TEXT,                 -- GET/POST/PUT/DELETE...
    http_path TEXT,                   -- 规范化 HTTP 路径或前端路由路径
    source_rel_path TEXT NOT NULL,    -- 相对 d:\CodeToSummary 的 POSIX 路径，便于直接跳转 read_file
    char_len INTEGER NOT NULL,
    full_text TEXT NOT NULL
);
CREATE INDEX idx_docs_side_kind ON docs(side, doc_kind);
CREATE INDEX idx_docs_route16 ON docs(route_id_16);
CREATE INDEX idx_docs_domain ON docs(domain);

-- 3. 精确键 O(1) 反查表（pageId / routeId / HTTP path / 前端 route fullPath / componentId / 组件短名）
CREATE TABLE exact_keys (
    key_lower TEXT NOT NULL,
    doc_id TEXT NOT NULL,
    key_kind TEXT NOT NULL,           -- 'page_id' | 'route_id_16' | 'route_id_full' | 'http_path' | 'fe_route_path' | 'component_id' | 'short_name'
    PRIMARY KEY (key_lower, doc_id, key_kind)
);
CREATE INDEX idx_exact_keys_lookup ON exact_keys(key_lower);

-- 4. 章节分块表（零截断按 ## / ### 切分，约 44,700 块）
CREATE TABLE chunks (
    chunk_rowid INTEGER PRIMARY KEY AUTOINCREMENT,
    doc_id TEXT NOT NULL,
    chunk_idx INTEGER NOT NULL,
    heading TEXT NOT NULL,
    content TEXT NOT NULL,
    token_count INTEGER NOT NULL
);
CREATE INDEX idx_chunks_doc ON chunks(doc_id, chunk_idx);

-- 5. FTS5 预分词全文索引虚表（原生支持跨平台中文二元组 + 英文/路径分段）
CREATE VIRTUAL TABLE chunks_fts USING fts5(
    title_tokens,
    body_tokens,
    content='',
    tokenize='unicode61 remove_diacritics 0'
);
-- 约定：chunks_fts.rowid 与 chunks.chunk_rowid 严格一一对应

-- 6. 确定性前后端调用边表（源自 out/api-index/frontend-backend-links.json）
CREATE TABLE edges (
    edge_id INTEGER PRIMARY KEY AUTOINCREMENT,
    backend_route_id TEXT NOT NULL,
    route_id_16 TEXT NOT NULL,
    service TEXT,
    page_id TEXT NOT NULL,
    menu_trail_json TEXT,
    component_file TEXT,
    call_id TEXT NOT NULL,
    api_export_ref TEXT,
    via_component TEXT,               -- NULL 表示页面直接调用，非 NULL 为共享组件 ID
    invocation_chain_json TEXT,
    trigger_label TEXT,
    invocation_guard TEXT,
    guard_clauses_json TEXT,          -- 按 ' ; ' 拆分后的精确子句数组
    variant_key TEXT,
    match_certainty TEXT,
    request_fields_json TEXT,
    traceable_response_paths_json TEXT
);
CREATE INDEX idx_edges_route16 ON edges(route_id_16);
CREATE INDEX idx_edges_route_full ON edges(backend_route_id);
CREATE INDEX idx_edges_page ON edges(page_id);
CREATE INDEX idx_edges_via ON edges(via_component);

-- 7. 可溯源消费响应字段表（源自 out/consumer-fields/consumer-response-fields.json）
CREATE TABLE consumer_fields (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    backend_route_id TEXT NOT NULL,
    route_id_16 TEXT NOT NULL,
    raw_response_path TEXT NOT NULL,
    referenced_by_json TEXT NOT NULL,
    evidence_json TEXT NOT NULL
);
CREATE INDEX idx_cf_route16 ON consumer_fields(route_id_16);
CREATE INDEX idx_cf_path ON consumer_fields(raw_response_path);

-- 8. 前端页面结构化元数据表（支持按四层权限、复杂度、域聚合秒级过滤）
CREATE TABLE pages_meta (
    page_id TEXT PRIMARY KEY,
    menu_domain TEXT NOT NULL,
    route_full_path TEXT NOT NULL,
    route_kind TEXT NOT NULL,         -- 'page' | 'layout' | 'redirect'
    component_file TEXT,
    complexity TEXT NOT NULL,
    requires_login INTEGER NOT NULL,
    is_white_list INTEGER NOT NULL,
    static_hidden INTEGER NOT NULL,
    controlled_by_backend_menu INTEGER NOT NULL,
    blocks_direct_url_by_menu INTEGER NOT NULL,
    admin_perm_level INTEGER,         -- NULL 或 3 等
    has_product_level_gate INTEGER NOT NULL,
    has_branch_gate INTEGER NOT NULL,
    api_calls_count INTEGER NOT NULL,
    matched_backend_routes_count INTEGER NOT NULL
);
CREATE INDEX idx_pages_domain ON pages_meta(menu_domain);
CREATE INDEX idx_pages_perms ON pages_meta(is_white_list, admin_perm_level, static_hidden, blocks_direct_url_by_menu);
```

---

## 三、离线构建器实现规范（`scripts/build_kb_index.py`）

### 3.1 数据源精确映射

| 目标表 | 数据源文件（相对 `d:\CodeToSummary`） | 提取规则 |
| --- | --- | --- |
| `kb_meta` | `frontend-analyzer/out/RELEASE-fe-v1.json`<br/>`contract-analyzer/out/RELEASE-v1.json` | 校验两端均为 `FROZEN` 并记录 `sourceHash` 与 `publicHttpContract.snapshot` |
| `docs` (`fe_page`) + `pages_meta` | `frontend-analyzer/out/pages/docs/*/*.md`（排除 `README.md`/`CATALOG.md`）<br/>`frontend-analyzer/out/pages/contracts/<pageId>.json` | 提取标题、Markdown 全文、四层权限布尔与数值字段；`exact_keys` 写入 `pageId`、路由 `fullPath`、页面直接调用的 `normalizedPath` 及命中 `routeId[:16]` |
| `docs` (`fe_journey`) | `frontend-analyzer/out/domains/*/JOURNEYS.md` | 7 份核心域旅程全文按 `## ` 零截断分块；`exact_keys` 写入 `<domain>/JOURNEYS.md` |
| `docs` (`fe_component`) | `frontend-analyzer/out/components/*.json` | **全量 272 个共享组件均入 `docs`/`exact_keys`**（便于精确查组件卡），仅对 `behaviorSummary` 非空（59 核心组件）或有 API 的组件写入 `chunks_fts` 避免纯 UI 组件稀释词频 |
| `docs` (`be_route`) | `contract-analyzer/out/contracts/*/docs/*.md` | 4,186 篇冻结后端文档；从首行 `# \`METHOD /path\` — summary` 正则解析 `http_method` 与 `http_path` 写入 `docs` 与 `exact_keys`（同时建立 `route_id_16` -> `doc_id` 映射） |
| `edges` | `frontend-analyzer/out/api-index/frontend-backend-links.json` | 合并 `backendToFrontend`（含 `menuTrail`、`requestFieldsPassed`、`traceableResponsePaths`、`invocationGuard`）与 `pageToBackend`（补齐 `service`、`apiExportRef`）；`guard_clauses_json` 按 `' ; '` 拆分去空保存 |
| `consumer_fields` | `frontend-analyzer/out/consumer-fields/consumer-response-fields.json` | 遍历 `byBackendRouteId[rid]["fields"]`，写入 `rawResponsePath`、`referencedBy`、`evidence` |

### 3.2 关键实现细节

1. **复用统一分词与分块函数**：直接 `import`（或抽取共享模块）`benchmark/evaluate_phase4_rag.py` 中的 `tokenize()` 与 `split_markdown_chunks(title, text, max_chunk_chars=3500)`：
   - 保证中文二元组（CJK bigram）+ 英文/路径按 `/` 与 `__` 切分策略与 Phase 4 评测完全一致；
   - 写入 `chunks_fts` 时：`title_tokens = " ".join(tokenize(title))`，`body_tokens = " ".join(tokenize(chunk_content))`。
2. **原子替换与只读优化**：
   - 先写入 `out/kb-index/kb-v1.sqlite.tmp`；
   - 数据全部插入后再统一 `CREATE INDEX`、`INSERT INTO chunks_fts(chunks_fts) VALUES('optimize')`、`ANALYZE`、`PRAGMA journal_mode = DELETE`；
   - 关闭连接后用 `os.replace(tmp_path, final_path)` 原子落盘，确保异常中断不会留下损坏索引。
3. **CLI 参数**：
   - `--output`（默认 `out/kb-index/kb-v1.sqlite`）
   - `--verify`（构建后立即执行完整性自检：核对 458 页 / 7 旅程 / 272 组件 / 4,186 后端路由 / 1,734 反向路由数，不符则以非零退出）。

---

## 四、毫秒级本地检索引擎实现规范（`scripts/query_kb.py`）

### 4.1 子命令矩阵

| 子命令 | 用途 | 典型调用示例（PowerShell 5.1） |
| --- | --- | --- |
| `ask "<query>"` | **默认智能入口**：自动识别精确标识 / 影响面 / 自然语言，自动完成前端→后端图谱桥接 | `python frontend-analyzer/scripts/query_kb.py ask "登录页面 微信扫码登录 签发二维码票据"` |
| `search "<query>"` | 纯 FTS5 章节检索（支持 `--side frontend\|backend\|all`、`--kind`、`--domain`、`--top-k`） | `python frontend-analyzer/scripts/query_kb.py search "议事表决 人工调票 监票手写签名" --side frontend` |
| `impact <target>` | **后端→前端全量影响面**（接受 16/64 位 `routeId` 或 HTTP 路径；可选 `--guard "<clause>"` 精确子句过滤） | `python frontend-analyzer/scripts/query_kb.py impact /admin/noRule/updateNoRule` |
| `page <pageId_or_path>` | 单页全貌：四层权限 + 页面概览 + 调用的全部后端路由 + 关联 `JOURNEYS.md` | `python frontend-analyzer/scripts/query_kb.py page expert__expertNoRule` |
| `route <rid_or_path>` | 单后端路由全貌：接口契约概览 + 全部调用方页面/组件 + 消费响应字段 | `python frontend-analyzer/scripts/query_kb.py route /admin/home/search` |
| `component <id_or_name>` | 共享组件详情：`behaviorSummary` + props/emits/ref 方法 + 引用页面 + 内部 API | `python frontend-analyzer/scripts/query_kb.py component xhy__address` |
| `perms [filters]` | 按四层权限结构化筛选页面列表（`--whitelist` / `--admin-perm 3` / `--domain` / `--unmatched-backend`） | `python frontend-analyzer/scripts/query_kb.py perms --admin-perm 3` |
| `stats` | 输出索引统计并校验快照是否与当前冻结基线一致 | `python frontend-analyzer/scripts/query_kb.py stats` |

公共参数：`--format md|json`（默认 `md`）、`--top-k 5`、`--max-chars 8000`（控制单次输出 Token 预算）、`--db <path>`。

### 4.2 核心查询与打分算法实现要点

#### 1) SQLite 只读连接与快照毫秒级检查
```python
con = sqlite3.connect(f"file:{db_path}?mode=ro", uri=True)
con.row_factory = sqlite3.Row
```
读取 `kb_meta` 与两份 `RELEASE*.json`（仅 ~25KB JSON）比对 `fe_source_hash` 与 `be_snapshot`；若漂移则在输出顶部打印 `[WARNING] STALE_INDEX` 而不阻塞只读查询。

#### 2) FTS5 安全查询构造与 BM25 聚合（避免短块失真 + 保留精确键加权）
```python
def fts_search(con, query: str, side: str | None = None, top_k: int = 5, limit_chunks: int = 400):
    q_toks = list(dict.fromkeys(tokenize(query)))  # 保序去重
    if not q_toks:
        return []
    # 严格用双引号包裹每个 token 防止 FTS5 语法符（/, :, -, *）解析报错
    fts_expr = " OR ".join('"' + t.replace('"', '""') + '"' for t in q_toks[:64])

    # 注意：SQLite FTS5 bm25(tbl, w_title, w_body) 返回负值（越小越相关），取反为正分
    # 为匹配 b≈0.4 的长度平滑效果，同时对命中去重 token 覆盖率给轻微加权
    sql = """
        SELECT c.doc_id, c.chunk_idx, c.heading, c.content,
               -bm25(chunks_fts, 2.0, 1.0) AS raw_score,
               d.side, d.doc_kind, d.title, d.source_rel_path
        FROM chunks_fts
        JOIN chunks c ON c.chunk_rowid = chunks_fts.rowid
        JOIN docs d ON d.doc_id = c.doc_id
        WHERE chunks_fts MATCH ?
          AND (? IS NULL OR d.side = ?)
        ORDER BY bm25(chunks_fts, 2.0, 1.0)
        LIMIT ?
    """
    rows = con.execute(sql, (fts_expr, side, side, limit_chunks)).fetchall()
    # 按 doc_id 聚合最高分分块，并叠加 exact_keys 精确命中加权（16-hex +35, 路径 +18, 标识符 +12）
    ...
```

> **性能保障说明**：若某查询全由极高频二元组构成，可在 `fts_expr` 中优先保留高区分度 token 或限制 `LIMIT 400`；在 44,679 分块规模下，SQLite FTS5 单次 `MATCH` 实测耗时在 **5–25ms** 之间。

#### 3) `ask` 智能模式：前端 FTS5 + `edges` 图谱桥接融合
```python
def run_ask(con, query: str, top_k: int = 5):
    # Step 1: 检测是否含精确标识（16-hex routeId / HTTP path / pageId）
    exact_hits = lookup_exact_keys(con, query)

    # Step 2: 若用户意图是影响面（命中关键词“影响/调用方/哪些页/消费字段”且含后端路由标识）-> 直接走 run_impact
    if is_impact_intent(query) and exact_hits["be_routes"]:
        return format_impact_bundle(con, exact_hits["be_routes"][0])

    # Step 3: 双侧 FTS5 召回（前端 top_k=5，后端候选 top_k=100）
    fe_hits = fts_search(con, query, side="frontend", top_k=top_k)
    be_lex = fts_search(con, query, side="backend", top_k=100)

    # Step 4: 从前端 Top-3 命中页经 edges 表桥接后端路由（与 Phase 4 评测公式一致）
    fused = {h["doc_id"]: h["score"] for h in be_lex}
    for rank, fh in enumerate(fe_hits[:3], 1):
        if fh["doc_kind"] != "fe_page":
            continue
        pid = fh["doc_id"].removeprefix("fe:")
        rids = [r[0] for r in con.execute("SELECT DISTINCT route_id_16 FROM edges WHERE page_id = ?", (pid,))]
        for r16 in rids:
            be_doc = con.execute("SELECT doc_id FROM docs WHERE route_id_16 = ? LIMIT 1", (r16,)).fetchone()
            if be_doc:
                fused[be_doc["doc_id"]] = fused.get(be_doc["doc_id"], 0.0) + (15.0 / rank)

    # Step 5: 返回紧凑 Markdown 证据包：前端最佳章节 + 桥接后 Top-3 后端路由摘要 + 关键调用边 + 原文路径
    ...
```

#### 4) 紧凑 Markdown 证据包输出模板（面向 Agent 省 Token 设计）
```markdown
## KB 检索结果（耗时 18ms | 模式: ask+graph-bridge | 快照: fe-v1.0.0 / v1.0.0）

### 1. 前端命中（Top-3）
- **[1] `fe:constant__login`** — `/login` 登录页（原文: `frontend-analyzer/out/pages/docs/constant/constant__login.md`）
  > 命中章节 `## 四、用户核心交互流`（截取 900 字）...

### 2. 关联后端路由（图谱桥接 Top-3）
- **[1] `be:xhy-api:f45992b924bc513c`** — `POST /qr/v2/ticket`（原文: `contract-analyzer/out/contracts/xhy-api/docs/f45992b924bc513c.md`）
  - 关联前端调用边：`constant__login__c002__getQrV2Ticket`（消费字段：`data.qrUrl`, `data.ticket`）
  > 命中章节 `## 1. 接口概览`（截取 600 字）...

### 3. 如需深入追读
- 前端契约 JSON：`frontend-analyzer/out/pages/contracts/constant__login.json`
```

---

## 五、Antigravity Workspace Skill 完整草稿

落地路径：`d:\CodeToSummary\.agents\skills\xhy-fullstack-kb\SKILL.md`

```markdown
---
name: xhy-fullstack-kb
description: >-
  Fast local SQLite FTS5 + deterministic graph query skill for the frozen
  console-main frontend (fe-v1.0.0, 458 pages, 272 shared components, 7 journeys)
  and xhy-main backend (v1.0.0, 4,186 routes) knowledge base. Use whenever the user
  asks about business workflows, page behavior, 4-layer permissions, API contracts,
  response fields, or backend-to-frontend change impact in this workspace.
---

# `xhy-fullstack-kb` 前后端联合知识库极速查询指南

本工作区已将冻结的前后端联合知识库预编译至 `frontend-analyzer/out/kb-index/kb-v1.sqlite`。
回答任何业务、页面、权限、接口或影响面问题时，**禁止先多轮盲目 grep/遍历目录**，必须第一轮直接调用 `frontend-analyzer/scripts/query_kb.py`。

## 第一步：按题型选择 CLI 子命令（PowerShell 5.1）

| 用户问法 | 必选命令 |
| --- | --- |
| 改动后端接口/字段影响哪些前端页、组件、分支或消费字段 | `python frontend-analyzer/scripts/query_kb.py impact "<path_or_routeId16>"` |
| 查询指定前端页面行为、四层权限、调用的全部接口 | `python frontend-analyzer/scripts/query_kb.py page "<pageId_or_routePath>"` |
| 查询指定后端路由契约、入参出参及全部前端调用方 | `python frontend-analyzer/scripts/query_kb.py route "<path_or_routeId16>"` |
| 查询指定共享组件职责、props/ref 方法与引用页面 | `python frontend-analyzer/scripts/query_kb.py component "<componentId_or_name>"` |
| 汇总某类权限边界的页面清单（白名单 / 超管 / 未匹配后端等） | `python frontend-analyzer/scripts/query_kb.py perms --admin-perm 3`（或 `--whitelist` / `--unmatched-backend`） |
| 纯中文业务流程、跨页旅程或全链路前后端问答 | `python frontend-analyzer/scripts/query_kb.py ask "<中文业务关键词>"` |

> 若索引文件缺失或提示 `STALE_INDEX`，先执行：`python frontend-analyzer/scripts/build_kb_index.py --verify`。

## 第二步：按需精准补读（仅当证据包不足时）

- 证据包已给出原文路径（如 `frontend-analyzer/out/pages/docs/.../*.md`、`out/domains/<dom>/JOURNEYS.md`、`contract-analyzer/out/contracts/<svc>/docs/<rid16>.md`）；仅当需要完整表单校验、字段明细或逐行源码逻辑时，再用 `read_file` 精准读取对应文件。
- 需要更多进阶过滤组合时，阅读 [query-recipes.md](./references/query-recipes.md)。

## 第三步：回答质量红线

1. **四层权限不混淆**：绝不可把「左侧菜单隐藏（`meta.hidden` / 后端 `res.path` 控制）」写成「前端拦截 URL 直达」；路由直达拦截仅由 `whiteList`、登录态、`meta.adminPerm` 与 `proRouter` 决定。
2. **影响面不截断**：回答接口影响面必须引用 `impact` 命令返回的全量页面数、共享组件链路与精确 `invocationGuard` 子句（区分 `if (id)` 与 `else of if (id)`），严禁以 `search` 的 Top-5 冒充全量影响面。
3. **区分未匹配与无调用**：前端有 `apiCalls` 但后端契约未命中时，必须如实说明「有前端调用但未匹配到后端契约路由」，不可写成「无后端接口调用」。
4. **必须附证据锚点**：回答中给出 `pageId`、后端 `routeId`（16 位前缀）、`callId` 或源码文件行号链接。
```

---

## 六、分步实施计划与验证矩阵

### 6.1 实施顺序（4 步，预计单次连续完成）
1. **Step 1：实现 `frontend-analyzer/scripts/build_kb_index.py`**
   - 复用 `evaluate_phase4_rag.py` 的 `tokenize()` 与 `split_markdown_chunks()`；
   - 实现 8 张表构建、原子落盘与 `--verify` 完整性自检；
   - 首次构建并记录冷构建耗时与 `.sqlite` 体积。
2. **Step 2：实现 `frontend-analyzer/scripts/query_kb.py`**
   - 实现全部 8 个子命令（`ask`/`search`/`impact`/`page`/`route`/`component`/`perms`/`stats`）；
   - 实现紧凑 Markdown 与 JSON 双格式输出、快照校验与字符预算控制。
3. **Step 3：落地 Workspace Skill**
   - 创建 `.agents/skills/xhy-fullstack-kb/SKILL.md` 与 `.agents/skills/xhy-fullstack-kb/references/query-recipes.md`。
4. **Step 4：编写并跑通 `frontend-analyzer/benchmark/tests/test_kb_index.py`**
   - 执行全量验证与冻结基线回归核查。

### 6.2 自动化验证矩阵（`test_kb_index.py`）

| 测试项 | 验证内容 | 通过标准 |
| --- | --- | --- |
| `test_01_index_counts_and_snapshot_meta` | 校验 `kb_meta` 与各表行数 | `fe_page=458`、`fe_journey=7`、`fe_component=272`、`be_route=4186`、反向索引后端路由 `1734`、消费字段路由 `383`、前后端快照与 `RELEASE*.json` 精确一致 |
| `test_02_eval_44_queries_parity` | 用 `benchmark/rag-joint-eval/queries.json` 全部 44 题评测 SQLite 引擎 | 产品/权限 Top-5 ≥ 90%（含 `RAG-WF-09`/`10` 长文档后半段）；纯中文 `ask` 图谱桥接双侧 Top-5 ≥ 87.5%；精确标识 100%；10 条 `impact` 100% 精确（含 `SearchPopup`/`messageCenter` 与精确子句守卫） |
| `test_03_exact_and_perms_queries` | 测试 `page`/`route`/`component`/`perms` 与 `--guard` 负向用例 | `perms --admin-perm 3` 准确命中 `set__fieldPool`；`impact /admin/noRule/updateNoRule --guard "if (id)"` 不返回 `else of if (id)` 边；`component xhy__address` 返回 `getParams` 与 `regionList` |
| `test_04_latency_benchmark` | 连续执行 20 次混合查询（10 次 `impact`/`page` + 10 次 `ask`/`search`） | 进程内 SQLite 查询：精确/图谱 P95 **< 10ms**，FTS5+桥接 P95 **< 50ms** |
| `test_05_stale_snapshot_warning_and_freeze_intact` | 篡改临时副本 `kb_meta.be_snapshot` 触发过期告警；运行 `freeze_fe_v1.py --check` | 临时副本检出 `STALE_INDEX`；正式工作区 `freeze_fe_v1.py --check` 返回 `passed: true`（0 误差） |

### 6.3 落地后一键验证命令（PowerShell 5.1）

```powershell
python frontend-analyzer/scripts/build_kb_index.py --verify
python frontend-analyzer/scripts/query_kb.py stats
python frontend-analyzer/scripts/query_kb.py impact /admin/home/search
python frontend-analyzer/scripts/query_kb.py ask "登录页面 微信扫码登录 签发二维码票据"
python frontend-analyzer/benchmark/tests/test_kb_index.py
python frontend-analyzer/scripts/freeze_fe_v1.py --check
```
