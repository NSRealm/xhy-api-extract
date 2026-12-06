# xhy-api 剩余 3,345 条路由分布式 LLM 行为说明生成 —— 执行报告

> 依据：`docs/09-xhy-api-distributed-narration-guide.md`（下称《指南》）
> 执行时间：2026-12-06 16:09 ~ 18:00（Asia/Singapore）
> 执行模型：DeepSeek-V4.1-Flash（DSH workflow 子 Agent，每批 2~6 个接口、写盘后自跑核验器修复）
> 结果：**3,345/3,345 全部生成并通过严格核验；全库 4,186/4,186 严格核验 PASS；Canary L2-30 准入通过；全套回归门禁全绿。**

---

## 一、输入数据包与分片清单核对（《指南》2.1）

| 项目 | 结果 |
| --- | --- |
| `out/llm-bundles/xhy-api/` Bundle（`llm-behavior-bundle/0.2`） | 3,383 份，齐全 |
| `out/llm-bundles/canary-l2-30/manifest.json` | 30 接口 / 54 条 L2 断言，覆盖 5 服务 |
| `out/llm-bundles/shards/S01.json ~ S10.json` | 合计 3,345 条，与《指南》1.2 精确一致（196/147/206/333/454/294/472/355/530/358） |
| 分片与 `out/contracts/xhy-api/narratives/` 现有 38 条的重叠 | 0（分片已剔除已完成 38 条，含 1 对 handler 别名同批复用） |
| 分批计划完整性复核 | 10 个分片 batch plan 并集 = 分片清单全集，`check_plans.py` 全部 `match=True` |

## 二、准入试跑 Canary L2-30（《指南》5.1，先于 S01–S10 执行）

隔离目录：`out/canary-eval/deepseek/`（30 份全新生成，未复用 `out/contracts/` 既有说明，`--exact-shard` 校验无多余文件）

```text
verify_narratives.py --shard canary-l2-30/manifest.json --exact-shard --narratives-root out/canary-eval/deepseek --strict
=> checked=30 passed=30 failed=0 missing=0 extra=0 condition_conflicts=0 routes_with_conflicts=0  (exit 0)

evaluate_golden_behavior.py --narratives-root out/canary-eval/deepseek --min-precision 1.0 --min-recall 0.70 --max-incorrect 0 --strict
=> samples=30/30 correct=41/54 incorrect=0 precision=100.0% recall=75.9%
   Condition: 20/33（60.6%，incorrect=0）  Order: 21/21（100.0%，incorrect=0）
=> [GATE PASS] All Canary L2 thresholds satisfied.  (exit 0)
```

## 三、S01–S10 生产生成与单片回收

执行方式：将每片拆为「同控制器 2~6 接口」的批任务包（digest 提供静态事实与必需 sideEffects/条件锚点，`batch self-verify`），由 2 条 workflow 流并行调度（每流 FIFO 并发 16，合计 32，低于全局 36 并发上限）；每批 Agent 生成后自行运行 `verify_narratives.py --shard <batch> --strict` 并修复至通过，再按分片做 `--exact-shard --strict` 回收验收。

| 分片 | 路由数 | 批数 | 单片暂存严格核验（exact-shard） | 合入 `out/contracts` 后核验 |
| --- | ---: | ---: | --- | --- |
| S01 | 196 | 34 | passed=196 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S02 | 147 | 28 | passed=147 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S03 | 206 | 41 | passed=206 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S04 | 333 | 81 | passed=333 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S05 | 454 | 91 | passed=454 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S06 | 294 | 65 | passed=294 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S07 | 472 | 96 | passed=472 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S08 | 355 | 68 | passed=355 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S09 | 530 | 109 | passed=530 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| S10 | 358 | 72 | passed=358 failed=0 missing=0 extra=0 conflicts=0 | PASS |
| **合计** | **3,345** | **685** | **全部首轮/自修复后 0 失败** | **全部 PASS** |

- workflow 批次执行结果：Stream A（S01–S06，340 批）`ok=340 / failed=0`；Stream B（S07–S10，345 批）`ok=345 / failed=0`。
- 每批 Agent 写盘后自跑核验器，批次级 `failed` 全部在自检轮内清零，未产生跨轮返工。

## 四、软质量复核与定向修复（《指南》6-Step3 抽检建议的自动化加码）

严格核验通过后，额外做语义离群审计：定位「step 证据覆盖了带 `branch` 的 dbOp/Feign callSite，但 condition 仍写成无条件」的软缺陷 137 条（占 4.1%）。对其执行 1 轮定向修复（52 个修复批次，`ok=52/52`），要求带 branch 操作独立成步并原样写「仅在 `<branch 原文>` 成立时触发」；修复后：

- 10 个分片 `--exact-shard --strict` 复核：全部 `passed / failed=0 missing=0 extra=0 condition_conflicts=0`；
- 软缺陷复审计：**137 → 0**；
- 修复稿已合入 `out/contracts/xhy-api/narratives/` 并重新渲染文档。

## 五、最终闭环门禁（《指南》6-Step4）

```text
verify_narratives.py --shard S01..S10 --strict  => checked=3345 passed=3345 failed=0 missing=0 extra=0 condition_conflicts=0
verify_narratives.py --strict（全库 7 服务）       => checked=4186 passed=4186 failed=0 missing=0 extra=0 condition_conflicts=0
render_docs.py                                  => Rendered 4186 Markdown docs (with 4186 LLM narratives)
benchmark/verify_pilots.py                      => ALL 7 PILOT ENDPOINTS PASSED (exit 0)
benchmark/test_narrative_conditions.py           => OK (7 tests)
benchmark/test_verify_narratives.py             => OK (11 tests)
benchmark/test_golden_behavior.py               => OK (10 tests)
scripts/evaluate_golden_100.py                  => exit 0（route/inputs P/R = 1.0/1.0，关键项无回退）
scripts/export_http_contracts.py --check        => PASS: 4186 public HTTP contracts
```

`out/pipeline/final-gates.json`：`allPassed=true`（9/9 门禁全绿）。

## 六、交付物与统计

- 正式行为说明：`out/contracts/xhy-api/narratives/<routeId>.json` —— 3,383 份（含原有 38 份），新增 3,345 份；总计约 25.2 MB，平均 7.44 KB/份。
- 逐路由 Markdown：`out/contracts/xhy-api/docs/` 3,383 份；`out/contracts/README.md` 与各服务 `CATALOG.md` 已重渲染。
- 全库严格核验报告：`out/contracts/narrative-verification.json`（checked=4186 passed=4186 failed=0 missing=0 extra=0 condition_conflicts=0）。
- 准入试跑证据：`out/canary-eval/deepseek/`（30 份说明 + `l2-eval.json`）、`out/pipeline/reports/canary-gate.verify.json`。
- 生产/修复过程证据：`out/pipeline/reports/`（685 批次核验报告 + 分片验收 + 软缺陷审计）、`out/pipeline/batches/`、`out/pipeline/packs/`、`out/pipeline/final-logs/`、`out/pipeline/final-gates.json`。
- 分片暂存目录保留于 `out/staging/S01 ~ S10`（含隔离验收产物，便于追溯）。

**结论：按《指南》完整执行 Canary 准入 → S01–S10 分布式生成 → 单片严格回收 → 全量核验/渲染/回归门禁，全部通过；xhy-5.11 全量 4,186 条接口调用契约与行为说明已达到 `4,186/4,186 PASS, 0 condition_conflicts` 的冻结口径。**
