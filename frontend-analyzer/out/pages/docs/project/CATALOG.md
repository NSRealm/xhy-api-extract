# 前端页面行为说明目录：`project`

已渲染 **20** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [project](project.md) | `/project` | 项目评审 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/project`（菜单分组「项目评审」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [project__activityLog](project__activityLog.md) | `/project/activityLog` | 项目评审 > 最新动态 | `BRANCHED` | `llm` | 1 | 「最新动态」页（/project/activityLog）位于「项目评审 -> 最新动态」，以共享表格组件 xhy-table（comp__ |
| [project__commentHistory](project__commentHistory.md) | `/project/commentHistory` | 项目评审 > 评审历史 | `BRANCHED` | `llm` | 4 | 「评审历史」页（/project/commentHistory）位于「项目评审 -> 评审历史」，按申报主题与终评环节查看历次评审记录，并可 |
| [project__companyAuditSummary](project__companyAuditSummary.md) | `/project/companyAuditSummary` | 项目评审 > 单位审核汇总表 | `BRANCHED` | `llm` | 5 | 「单位审核汇总表」页（/project/companyAuditSummary）位于「项目评审 -> 单位审核汇总表」，按申报主题与「单位审 |
| [project__declarationDetail](project__declarationDetail.md) | `/project/declarationDetail` | 项目评审 > 编辑项目申报 | `COMPLEX` | `llm` | 27 | 「编辑项目申报」页（/project/declarationDetail）位于「项目评审 -> 编辑项目申报」，是单个项目申报主题的配置与运 |
| [project__declarationList](project__declarationList.md) | `/project/declarationList` | 项目评审 > 项目申报 | `COMPLEX` | `llm` | 4 | 「项目申报」页（/project/declarationList）位于「项目评审 -> 项目申报」，是项目申报主题的列表管理页：顶部可切换协 |
| [project__declarationNumberingRules](project__declarationNumberingRules.md) | `/project/declarationNumberingRules` | 项目评审 > 申报编号规则配置 | `BRANCHED` | `llm` | 0 | 「申报编号规则配置」页（/project/declarationNumberingRules）位于「项目评审 -> 申报编号规则配置」，是一 |
| [project__declarationRecord](project__declarationRecord.md) | `/project/declarationRecord` | 项目评审 > 项目申报记录 | `COMPLEX` | `llm` | 28 | 「项目申报记录」页（/project/declarationRecord，左侧菜单「项目评审 -> 项目申报记录」）是单个申报项目下全部申报 |
| [project__declarationRecordAudit](project__declarationRecordAudit.md) | `/project/declarationRecordAudit` | 项目评审 > 项目申报审核记录 | `BRANCHED` | `llm` | 2 | 「项目申报审核记录」页（/project/declarationRecordAudit）位于「项目评审 -> 项目申报审核记录」，按申报记录 |
| [project__declarationType](project__declarationType.md) | `/project/declarationType` | 项目评审 > 申报类型 | `COMPLEX` | `llm` | 6 | 「申报类型」页（/project/declarationType）位于「项目评审 -> 申报类型」，维护项目申报的两级分类数据（分类 typ |
| [project__expertReviewPage](project__expertReviewPage.md) | `/project/expertReviewPage` | 项目评审 > 专家评审管理 | `COMPLEX` | `llm` | 30 | 「专家评审管理」页（/project/expertReviewPage，菜单「项目评审 -> 专家评审管理」）是项目申报的专家评审工作台，由 |
| [project__expertReviewWorkDetail](project__expertReviewWorkDetail.md) | `/project/expertReviewWorkDetail` | 项目评审 > 专家评审工作 | `BRANCHED` | `llm` | 1 | 「专家评审工作」详情页（/project/expertReviewWorkDetail）位于「项目评审 -> 专家评审工作」，按 URL 上 |
| [project__expertScoreCategory](project__expertScoreCategory.md) | `/project/expertScoreCategory` | 项目评审 > 评分模块设置 | `BRANCHED` | `llm` | 4 | 「评分模块设置」页（/project/expertScoreCategory）位于「项目评审 -> 评分模块设置」，维护某次项目申报下的专家 |
| [project__expertSignVote](project__expertSignVote.md) | `/project/expertSignVote` | 项目评审 > 会审投票评选 | `COMPLEX` | `llm` | 17 | 「会审投票评选」页（/project/expertSignVote）位于「项目评审 -> 会审投票评选」，按 query 的 id（申报记录 |
| [project__expertView](project__expertView.md) | `/project/expertView` | 项目评审 > 专家评审 | `COMPLEX` | `llm` | 9 | 「专家评审」页（/project/expertView）位于「项目评审 -> 专家评审」，本路由没有有效的页内 push 入口：declar |
| [project__finalCommentManagement](project__finalCommentManagement.md) | `/project/finalCommentManagement` | 项目评审 > 综评管理 | `COMPLEX` | `llm` | 10 | 「综评管理」页（/project/finalCommentManagement）位于「项目评审 -> 综评管理」，由「项目申报记录」页 de |
| [project__finalCommentVote](project__finalCommentVote.md) | `/project/finalCommentVote` | 项目评审 > 表决历史 | `BRANCHED` | `llm` | 5 | 「项目评审 -> 表决历史」页（/project/finalCommentVote）是等额表决与差额选举两类表决历史的合并清单页，顶部展示项 |
| [project__finalCommentVoteResult](project__finalCommentVoteResult.md) | `/project/finalCommentVoteResult` | 项目评审 > 表决结果 | `COMPLEX` | `llm` | 10 | 「项目评审 -> 表决结果」页（/project/finalCommentVoteResult）承接表决历史页的「查看结果」跳转，按 que |
| [project__recordAudit](project__recordAudit.md) | `/project/recordAudit` | 项目评审 > 申报审核 | `COMPLEX` | `llm` | 7 | 「申报审核」页（/project/recordAudit）位于「项目评审 -> 申报审核」，供秘书处/评审人查看单条项目申报记录的流程节点、 |
| [project__recordDetail](project__recordDetail.md) | `/project/recordDetail` | 项目评审 > 申报详情 | `COMPLEX` | `llm` | 8 | 「申报详情」页（/project/recordDetail）位于「项目评审 -> 申报详情」，是单条项目申报记录的详情页：展示流程节点条、申 |
