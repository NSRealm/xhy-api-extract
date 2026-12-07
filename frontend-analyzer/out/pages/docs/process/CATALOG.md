# 前端页面行为说明目录：`process`

已渲染 **18** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [process](process.md) | `/process` | 流程管理 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/process`（菜单分组「流程管理」），挂载共享布局组件 `comp__views__Home`（`src/view |
| [process__applyCenter](process__applyCenter.md) | `/process/applyCenter` | 流程管理 > 申请中心 | `COMPLEX` | `llm` | 12 | 「申请中心」页（/process/applyCenter）位于「流程管理 -> 申请中心」，管理协会对外/对内的线上申请入口模板：列表展示图 |
| [process__applyTodo](process__applyTodo.md) | `/process/applyTodo` | 流程管理 > OA管理 | `BRANCHED` | `llm` | 3 | 「OA管理」页（/process/applyTodo）位于「流程管理 -> OA管理」，是协会 OA 申请单的只读归档列表：展示 OA 模板 |
| [process__approvalList](process__approvalList.md) | `/process/approvalList` | 流程管理 > OA模板 | `COMPLEX` | `llm` | 7 | 「OA模板」页（/process/approvalList）位于左侧导航「流程管理 -> OA模板」，用于维护 OA 申请模板（模板标题、绑 |
| [process__certProcessList](process__certProcessList.md) | `/process/certProcessList` | 流程管理 > 证书流程 | `COMPLEX` | `llm` | 7 | 「证书流程」页（/process/certProcessList）位于左侧导航「流程管理 -> 证书流程」，用于把证书模板绑定到审批流程与提 |
| [process__declareApply](process__declareApply.md) | `/process/declareApply` | 流程管理 > 我的申请 | `COMPLEX` | `llm` | 10 | 「我的申请」页（/process/declareApply）是项目申报的填写与流转页面，本仓库源码内唯一可见入口是首页工作台「我的申请」卡片 |
| [process__document__config](process__document__config.md) | `/process/document/config` | 流程管理 > 发文模板 | `BRANCHED` | `llm` | 4 | 「发文模板」页（/process/document/config，路由名 documentConfig）位于「流程管理 -> 发文模板」，用 |
| [process__document__detail](process__document__detail.md) | `/process/document/detail` | 流程管理 > 公文详情 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/process/document/detail`（所属域 `process`），访问后由 Vue Router 自动重定向 |
| [process__document__edit](process__document__edit.md) | `/process/document/edit` | 流程管理 > 发文编辑 | `COMPLEX` | `llm` | 14 | 「发文编辑」页（/process/document/edit，路由名 documentEdit）是公文统一页面：新建、编辑、驳回重填与已提交 |
| [process__document__list](process__document__list.md) | `/process/document/list` | 流程管理 > 公文管理 | `BRANCHED` | `llm` | 2 | 「公文管理」页（/process/document/list，路由 name=documentList）挂在「流程管理 / 公文管理」下，是 |
| [process__document__seal](process__document__seal.md) | `/process/document/seal` | 流程管理 > 印章管理 | `TRIVIAL` | `deterministic_auto` | 0 | 纯重定向路由 `/process/document/seal`（所属域 `process`），访问后由 Vue Router 自动重定向至  |
| [process__formField](process__formField.md) | `/process/formField` | 流程管理 > 表单设置 | `BRANCHED` | `llm` | 0 | 「表单设置」页（/process/formField，路由 name=formField）位于「流程管理 / 表单设置」，是流程表单、节点表 |
| [process__formList](process__formList.md) | `/process/formList` | 流程管理 > 表单管理 | `BRANCHED` | `llm` | 4 | 「表单管理」页（/process/formList，路由 name=formList）位于「流程管理 / 表单管理」，用于维护流程表单列表（ |
| [process__list](process__list.md) | `/process/list` | 流程管理 > 流程列表 | `BRANCHED` | `llm` | 3 | 「流程列表」页（/process/list）位于「流程管理 -> 流程列表」，是协会自定义审批流程模板的列表管理页。左侧菜单显隐由 perm |
| [process__oaApply](process__oaApply.md) | `/process/oaApply` | 流程管理 > OA申请 | `COMPLEX` | `llm` | 7 | 「OA申请」页（/process/oaApply）位于「流程管理 -> OA申请」，是协会成员按后端下发的 OA 模板填写并提交审批单据的表 |
| [process__practitionerApplyDetail](process__practitionerApplyDetail.md) | `/process/practitionerApplyDetail` | 流程管理 > 从业流程申请详情 | `BRANCHED` | `llm` | 3 | 「从业流程申请详情」页（/process/practitionerApplyDetail）位于「流程管理 -> 从业流程申请详情」，用于查看 |
| [process__todoList](process__todoList.md) | `/process/todoList` | 流程管理 > 我的待办 | `COMPLEX` | `llm` | 11 | 「我的待办」页（/process/todoList）位于「流程管理 -> 我的待办」，是协会管理员集中处理各类审批待办（入会、项目申报、文章 |
| [process__userGroup](process__userGroup.md) | `/process/userGroup` | 流程管理 > 用户组列表 | `BRANCHED` | `llm` | 5 | 「用户组列表」页（/process/userGroup）位于「流程管理 -> 用户组列表」，用于维护 OA 流程可指派的用户组、单位组与专家 |
