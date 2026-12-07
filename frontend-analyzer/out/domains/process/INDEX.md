# 菜单域索引与确定性导航图：`process`

- 路由总数：**18**（page=15 / layout=1 / redirect=2）
- 跨页跳转边：**43**（已解析目标路由：35）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `process` | `layout` | `/process` | 流程管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `process__applyCenter` | `page` | `/process/applyCenter` | 流程管理 > 申请中心 | `COMPLEX` | 12 | 3 | 1/1 |
| `process__applyTodo` | `page` | `/process/applyTodo` | 流程管理 > OA管理 | `BRANCHED` | 3 | 2 | 1/1 |
| `process__approvalList` | `page` | `/process/approvalList` | 流程管理 > OA模板 | `COMPLEX` | 7 | 0 | 2/2 |
| `process__certProcessList` | `page` | `/process/certProcessList` | 流程管理 > 证书流程 | `COMPLEX` | 7 | 0 | 0/3 |
| `process__declareApply` | `page` | `/process/declareApply` | 流程管理 > 我的申请 | `COMPLEX` | 10 | 4 | 1/1 |
| `process__document__config` | `page` | `/process/document/config` | 流程管理 > 发文模板 | `BRANCHED` | 4 | 0 | 2/1 |
| `process__document__detail` | `redirect` | `/process/document/detail` | 流程管理 > 公文详情 | `TRIVIAL` | 0 | 0 | 0/1 |
| `process__document__edit` | `page` | `/process/document/edit` | 流程管理 > 发文编辑 | `COMPLEX` | 14 | 4 | 5/5 |
| `process__document__list` | `page` | `/process/document/list` | 流程管理 > 公文管理 | `BRANCHED` | 2 | 0 | 0/3 |
| `process__document__seal` | `redirect` | `/process/document/seal` | 流程管理 > 印章管理 | `TRIVIAL` | 0 | 0 | 0/1 |
| `process__formField` | `page` | `/process/formField` | 流程管理 > 表单设置 | `BRANCHED` | 0 | 1 | 3/0 |
| `process__formList` | `page` | `/process/formList` | 流程管理 > 表单管理 | `BRANCHED` | 4 | 0 | 2/2 |
| `process__list` | `page` | `/process/list` | 流程管理 > 流程列表 | `BRANCHED` | 3 | 1 | 2/2 |
| `process__oaApply` | `page` | `/process/oaApply` | 流程管理 > OA申请 | `COMPLEX` | 7 | 3 | 1/1 |
| `process__practitionerApplyDetail` | `page` | `/process/practitionerApplyDetail` | 流程管理 > 从业流程申请详情 | `BRANCHED` | 3 | 4 | 1/0 |
| `process__todoList` | `page` | `/process/todoList` | 流程管理 > 我的待办 | `COMPLEX` | 11 | 5 | 0/19 |
| `process__userGroup` | `page` | `/process/userGroup` | 流程管理 > 用户组列表 | `BRANCHED` | 5 | 2 | 1/0 |
