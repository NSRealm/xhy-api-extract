# `console-main` 前端契约与行为说明 v1 冻结记录

- **发布版本**：`fe-v1.0.0`（`FROZEN`）
- **冻结时间（UTC）**：`2026-12-08T06:36:09.765484+00:00`
- **摘要规范**：`utf8-lf-posix-sort`（UTF-8 LF 规范化 + POSIX 相对路径排序）
- **目标业务仓库**：`console-main/console`（源码内容指纹 `sha256:8fb2625c92a58d72a9e22191699329ae955171ea5bb79e4f59c322fbe896130e`，Vue `2.7.16`，严格只读未改动）
- **锁定后端基线**：`xhy-5.11/xhy` `v1.0.0`（公开 HTTP 契约快照 `58a58908db71054092c56811f588a9467e19b57b5fae68db74dc34d9dffc7e02`，共 4,186 条路由，严格只读未改动）
- **冻结清单（含 SHA-256 校验和与目录摘要）**：[out/RELEASE-fe-v1.json](../out/RELEASE-fe-v1.json)

---

## 一、冻结交付物清单

| 交付物 | 路径 | 覆盖规模 |
| --- | --- | --- |
| 逐路由确定性契约（`frontend-page-contract/0.1`） | `out/pages/contracts/<pageId>.json` | **458 / 458** 路由（**2,442** 处页面级调用点） |
| 全量行为说明 JSON（`frontend-behavior-narrative/0.1`） | `out/pages/narratives/<pageId>.json` | **458 / 458** 路由（425 LLM + 33 确定性自动） |
| 逐页 Markdown 文档与 22 域目录 | [out/pages/docs/README.md](../out/pages/docs/README.md) 及 22 份 `CATALOG.md` + 458 篇逐页文档 | **458 / 458** 路由 |
| 共享业务组件契约卡与核心行为摘要 | [out/components/CATALOG.md](../out/components/CATALOG.md) 及 `out/components/*.json` | **272** 个共享组件（核心 `apiCalls ≥ 5` 共 **59 / 59** 已补充经证据校验 `behaviorSummary`） |
| 一级菜单域导航图与 Top-6 核心业务域跨页旅程 | [out/domains/README.md](../out/domains/README.md) 及 22 份 `nav-graph.json`/`INDEX.md` + 7 份 `JOURNEYS.md` | **22** 个域导航图 + **7** 份核心业务域旅程（`activitySet`, `user`, `finance`, `project`, `training`, `cert`, `set`） |
| 前后端双向影响面索引与对账审计报告 | [out/api-index/frontend-backend-links.json](../out/api-index/frontend-backend-links.json) · [out/api-index/reconciliation.md](../out/api-index/reconciliation.md) | 静态命中后端路由 **1,737** 条 · 反向索引可回查至页面 **1,736** 条（差值 1 条为动态 `<component :is>` 组件 `field__option__editor`） |
| 可溯源消费响应字段资产 | [out/consumer-fields/consumer-response-fields.json](../out/consumer-fields/consumer-response-fields.json) | **383** 条后端路由（0 误报 `data.data`） |
| 前端横切规则与 VO 映射表 | [rules/frontend-crosscutting-rules.json](../rules/frontend-crosscutting-rules.json) · [rules/response-transform-mappings.json](../rules/response-transform-mappings.json) | 8 条横切规则 + `flattenActivityDetailVo` 声明式映射 |
| 权威校验 Schema（Draft 2020-12） | [01-frontend-page-contract.schema.json](01-frontend-page-contract.schema.json) · [02-frontend-shared-component-contract.schema.json](02-frontend-shared-component-contract.schema.json) · [03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json) | 离线 `jschon` 强校验 |
| 前后端联合 RAG 检索与影响面评测报告 | [out/reports/phase4-rag-joint-eval.md](../out/reports/phase4-rag-joint-eval.md) | **4,710** 篇联合语料 / **44,679** 个章节分块（零截断）/ **44** 条评测用例 |
| 接口级检索条目与准确率评测 | [接口级检索条目](../out/api-index/endpoint-search.json) · [评测报告](../out/reports/endpoint-search-eval.json) | **1,736** 条接口 · 首位命中 **13/13** · 空结果 **1/1** |

---

## 二、分菜单域覆盖明细（22 域 / 458 路由）

| 菜单域 | 路由总数 | 实体页 | 布局 | 重定向 | 页面直接 API 调用 | 跨页旅程文档 |
| --- | ---: | ---: | ---: | ---: | ---: | :---: |
| `activitySet` | 76 | 74 | 1 | 1 | 348 | [JOURNEYS.md](../out/domains/activitySet/JOURNEYS.md) |
| `cert` | 10 | 9 | 1 | 0 | 48 | [JOURNEYS.md](../out/domains/cert/JOURNEYS.md) |
| `column` | 30 | 29 | 1 | 0 | 117 | - |
| `constant` | 30 | 21 | 4 | 5 | 94 | - |
| `database` | 3 | 2 | 1 | 0 | 10 | - |
| `exhibition` | 6 | 5 | 1 | 0 | 24 | - |
| `expert` | 16 | 15 | 1 | 0 | 95 | - |
| `finance` | 15 | 14 | 1 | 0 | 87 | [JOURNEYS.md](../out/domains/finance/JOURNEYS.md) |
| `form` | 5 | 4 | 1 | 0 | 6 | - |
| `guest` | 21 | 20 | 1 | 0 | 92 | - |
| `info` | 4 | 3 | 1 | 0 | 7 | - |
| `new` | 50 | 49 | 1 | 0 | 246 | - |
| `notice` | 11 | 10 | 1 | 0 | 56 | - |
| `org` | 20 | 19 | 1 | 0 | 149 | - |
| `pc` | 7 | 6 | 1 | 0 | 44 | - |
| `process` | 18 | 15 | 1 | 2 | 92 | - |
| `project` | 20 | 19 | 1 | 0 | 178 | [JOURNEYS.md](../out/domains/project/JOURNEYS.md) |
| `set` | 20 | 18 | 1 | 1 | 200 | [JOURNEYS.md](../out/domains/set/JOURNEYS.md) |
| `settled` | 8 | 7 | 1 | 0 | 27 | - |
| `stat` | 8 | 7 | 1 | 0 | 26 | - |
| `training` | 21 | 20 | 1 | 0 | 146 | [JOURNEYS.md](../out/domains/training/JOURNEYS.md) |
| `user` | 59 | 57 | 1 | 1 | 350 | [JOURNEYS.md](../out/domains/user/JOURNEYS.md) |
| **合计** | **458** | **423** | **25** | **10** | **2,442** | **7 份** |

---

## 三、冻结门禁基线

- **全量行为说明严格核验（`verify_frontend_narratives.py --scope all --strict`）**：`checked=458 passed=458 failed=0 missing=0 conditionConflicts=0 stepCoveredCalls=2442 exemptedCalls=0`
- **Phase 3 语义巡检（`audit_phase3_shard.py --strict`, 284 页）**：`checked=284 errorCount=0 warningCount=0`
- **Golden-30 Phase 1 确定性评测**：Call-site Recall `100.0%` · `routeId` Precision `100.0%` · Recall `100.0%` · 四层权限准确率 `100.0%` · 合并 API 边召回 `100.0%` · 未解析率 `0.39%`
- **Golden-30 Phase 2 L2 语义与四层权限评测**：覆盖 `30/30` · 四层权限 `100.0%`（0 例菜单隐藏误写为拦 URL 直达）· L2 断言 `62/62`（Precision `100.0%` / Recall `100.0%` / 0 矛盾）
- **共享业务组件校验（`verify_shared_components.py --strict`）**：全量 `272/272` 组件 0 缺漏/0 Schema 错；核心 `apiCalls ≥ 5` 共 `59/59` 摘要 0 证据错误
- **核心业务域跨页旅程校验（`verify_domain_journeys.py --strict`）**：`7/7` 通过，0 断链、0 未知 `pageId`/路由
- **前后端联合 RAG 检索与影响面评测（`evaluate_phase4_rag.py --strict`）**：索引 `4,710` 篇联合语料 / `44,679` 个 `## ` 章节分块（零截断）；产品/权限检索（含长文档后半段）Top-1 `94.4%` / Top-5 `100.0%`（MRR `0.9722`）；全链路纯中文业务问法（无 ID/路径）前端 Top-5 `87.5%`、纯词法 BM25 双侧基线 `50.0%`、经 `frontend-backend-links` 图谱桥接双侧 Top-5 `87.5%`（MRR `0.6823`）；全链路精确标识查找双侧 Top-5 `100.0%`（MRR `1.0000`）；后端→前端影响面与消费字段图谱精确通过率 `100.0%`（10/10，含 `SearchPopup`、`messageCenter` 及精确子句守卫校验）
- **自动化单元测试套**：`test_phase0.py`（5/5）、`test_phase1.py`（19/19）、`test_phase2_verifier.py`（16/16）、`test_phase3_ops.py`（5/5）、`test_phase4_release.py`（全过）

---

## 四、随时复验 `fe-v1.0.0` 完整性的命令（PowerShell 5.1）

```powershell
python scripts/freeze_fe_v1.py --check
python scripts/verify_phase3_exit.py
python scripts/audit_phase3_shard.py --staging out/pages/narratives --shard out/llm-bundles/shards/phase3/F-all.json --strict
python scripts/verify_shared_components.py --strict
python scripts/verify_domain_journeys.py --strict
python benchmark/evaluate_phase4_rag.py --strict
python benchmark/tests/test_phase4_release.py
```
