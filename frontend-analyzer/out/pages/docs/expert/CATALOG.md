# 前端页面行为说明目录：`expert`

已渲染 **16** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [expert](expert.md) | `/expert` | 专家管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/expert`（菜单分组「专家管理」），挂载共享布局组件 `comp__views__Home`（`src/views |
| [expert__auditExpect](expert__auditExpect.md) | `/expert/auditExpect` | 专家管理 > 专家申请 | `BRANCHED` | `llm` | 2 | 「专家申请」审核/详情页（/expert/auditExpect，路由名 auditExpect），归在「专家管理 -> 专家申请」下，靠  |
| [expert__expertApplyType](expert__expertApplyType.md) | `/expert/expertApplyType` | 专家管理 > 专家申请配置 | `COMPLEX` | `llm` | 10 | 「专家申请配置」页（/expert/expertApplyType，路由名 expertApplyType）把专家申请的协会级配置、专家类型 |
| [expert__expertClass](expert__expertClass.md) | `/expert/expertClass` | 专家管理 > 专家分类 | `BRANCHED` | `llm` | 0 | 「专家分类」页（/expert/expertClass，路由名 expertClass）是一个纯壳页面：入口文件只有 17 行，模板里唯一内 |
| [expert__expertDepartList](expert__expertDepartList.md) | `/expert/expertDepartList` | 专家管理 > 离库专家 | `BRANCHED` | `llm` | 4 | 「离库专家」页（/expert/expertDepartList）位于「专家管理 -> 离库专家」，展示已离库（status:1）的专家名单 |
| [expert__expertDrawDetail](expert__expertDrawDetail.md) | `/expert/expertDrawDetail` | 专家管理 > 专家抽签详情 | `COMPLEX` | `llm` | 9 | 「专家抽签详情」页（/expert/expertDrawDetail）位于「专家管理 -> 专家抽签详情」，用于审阅并处理某次专家抽签的结果 |
| [expert__expertDrawList](expert__expertDrawList.md) | `/expert/expertDrawList` | 专家管理 > 专家抽签 | `BRANCHED` | `llm` | 4 | 「专家抽签」列表页（/expert/expertDrawList）位于「专家管理 -> 专家抽签」，用表格列出全部抽签事项及其抽签数、同意数 |
| [expert__expertDrawNumber](expert__expertDrawNumber.md) | `/expert/expertDrawNumber` | 专家管理 > 抽取编号 | `COMPLEX` | `llm` | 7 | 「抽取编号」页（/expert/expertDrawNumber）位于「专家管理 -> 抽取编号」，是专家抽签现场的取号作业页：左侧展示已产 |
| [expert__expertEdit](expert__expertEdit.md) | `/expert/expertEdit` | 专家管理 > 专家详情 | `COMPLEX` | `llm` | 9 | 「专家详情」页（/expert/expertEdit）同时承担专家新增与编辑：有 query.id 为详情（按字段各自保存），无 id 为新 |
| [expert__expertField](expert__expertField.md) | `/expert/expertField` | 专家管理 > 专家字段 | `BRANCHED` | `llm` | 1 | 「专家字段」页（/expert/expertField）位于「专家管理 -> 专家字段」，是专家资料表单的字段配置壳容器：created 里 |
| [expert__expertList](expert__expertList.md) | `/expert/expertList` | 专家管理 > 专家库 | `COMPLEX` | `llm` | 15 | 「专家库」页（/expert/expertList）位于「专家管理 → 专家库」，是协会专家资源的列表与运营主入口：按专家类型 Tab 隔离 |
| [expert__expertNoRule](expert__expertNoRule.md) | `/expert/expertNoRule` | 专家管理 > 专家编号规则 | `COMPLEX` | `llm` | 14 | 「专家编号规则」页（/expert/expertNoRule）位于左侧导航「专家管理 -> 专家编号规则」，用分段（固定段 / 递增段 /  |
| [expert__expertStyle](expert__expertStyle.md) | `/expert/expertStyle` | 专家管理 > 专家风采 | `COMPLEX` | `llm` | 10 | 「专家风采」页（/expert/expertStyle）位于「专家管理 -> 专家风采」，是协会官网与小程序专家风采展示内容的管理列表：顶部 |
| [expert__expertStyleEdit](expert__expertStyleEdit.md) | `/expert/expertStyleEdit` | 专家管理 > 编辑专家风采 | `BRANCHED` | `llm` | 5 | 「编辑专家风采」页（/expert/expertStyleEdit）是专家风采内容的新增/编辑表单页，由「专家风采」列表（expert__e |
| [expert__joinReview](expert__joinReview.md) | `/expert/joinReview` | 专家管理 > 入库审核 | `BRANCHED` | `llm` | 4 | 「入库审核」页（/expert/joinReview）位于「专家管理 -> 入库审核」，用于审核专家入库（入会）申请单：顶部显示「人数」统计 |
| [expert__modifyAudit](expert__modifyAudit.md) | `/expert/modifyAudit` | 专家管理 > 修改信息审核 | `BRANCHED` | `llm` | 1 | 「修改信息审核」页（/expert/modifyAudit）位于「专家管理 -> 修改信息审核」，用于逐条审核专家资料修改申请：表格列出示专 |
