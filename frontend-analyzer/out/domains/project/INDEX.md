# 菜单域索引与确定性导航图：`project`

- 路由总数：**20**（page=19 / layout=1 / redirect=0）
- 跨页跳转边：**57**（已解析目标路由：40）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `project` | `layout` | `/project` | 项目评审 | `BRANCHED` | 0 | 1 | 0/0 |
| `project__activityLog` | `page` | `/project/activityLog` | 项目评审 > 最新动态 | `BRANCHED` | 1 | 2 | 0/1 |
| `project__commentHistory` | `page` | `/project/commentHistory` | 项目评审 > 评审历史 | `BRANCHED` | 4 | 0 | 1/3 |
| `project__companyAuditSummary` | `page` | `/project/companyAuditSummary` | 项目评审 > 单位审核汇总表 | `BRANCHED` | 5 | 1 | 1/3 |
| `project__declarationDetail` | `page` | `/project/declarationDetail` | 项目评审 > 编辑项目申报 | `COMPLEX` | 25 | 11 | 2/5 |
| `project__declarationList` | `page` | `/project/declarationList` | 项目评审 > 项目申报 | `COMPLEX` | 4 | 0 | 1/4 |
| `project__declarationNumberingRules` | `page` | `/project/declarationNumberingRules` | 项目评审 > 申报编号规则配置 | `BRANCHED` | 0 | 1 | 1/0 |
| `project__declarationRecord` | `page` | `/project/declarationRecord` | 项目评审 > 项目申报记录 | `COMPLEX` | 28 | 16 | 1/11 |
| `project__declarationRecordAudit` | `page` | `/project/declarationRecordAudit` | 项目评审 > 项目申报审核记录 | `BRANCHED` | 2 | 0 | 2/1 |
| `project__declarationType` | `page` | `/project/declarationType` | 项目评审 > 申报类型 | `BRANCHED` | 4 | 0 | 1/1 |
| `project__expertReviewPage` | `page` | `/project/expertReviewPage` | 项目评审 > 专家评审管理 | `COMPLEX` | 30 | 9 | 1/8 |
| `project__expertReviewWorkDetail` | `page` | `/project/expertReviewWorkDetail` | 项目评审 > 专家评审工作 | `BRANCHED` | 1 | 2 | 1/1 |
| `project__expertScoreCategory` | `page` | `/project/expertScoreCategory` | 项目评审 > 评分模块设置 | `BRANCHED` | 2 | 1 | 1/1 |
| `project__expertSignVote` | `page` | `/project/expertSignVote` | 项目评审 > 会审投票评选 | `COMPLEX` | 17 | 3 | 1/5 |
| `project__expertView` | `page` | `/project/expertView` | 项目评审 > 专家评审 | `COMPLEX` | 9 | 1 | 1/1 |
| `project__finalCommentManagement` | `page` | `/project/finalCommentManagement` | 项目评审 > 综评管理 | `COMPLEX` | 10 | 7 | 2/5 |
| `project__finalCommentVote` | `page` | `/project/finalCommentVote` | 项目评审 > 表决历史 | `BRANCHED` | 5 | 0 | 3/2 |
| `project__finalCommentVoteResult` | `page` | `/project/finalCommentVoteResult` | 项目评审 > 表决结果 | `COMPLEX` | 10 | 2 | 1/4 |
| `project__recordAudit` | `page` | `/project/recordAudit` | 项目评审 > 申报审核 | `COMPLEX` | 11 | 7 | 3/0 |
| `project__recordDetail` | `page` | `/project/recordDetail` | 项目评审 > 申报详情 | `COMPLEX` | 12 | 5 | 4/1 |
