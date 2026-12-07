# 前端页面行为说明目录：`column`

已渲染 **30** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [column](column.md) | `/column` | 平台版块 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/column`（菜单分组「平台版块」），挂载共享布局组件 `comp__views__Home`（`src/views |
| [column__classroom](column__classroom.md) | `/column/classroom` | 平台版块 > 在线课堂 | `BRANCHED` | `llm` | 4 | 「在线课堂」页（/column/classroom）位于「平台版块 -> 在线课堂」，是协会视频课程/课程链接的列表管理与排序入口。左侧菜单 |
| [column__classroomCategory](column__classroomCategory.md) | `/column/classroomCategory` | 平台版块 > 编辑课程栏目 | `BRANCHED` | `llm` | 5 | 「编辑课程栏目」页（/column/classroomCategory）位于「平台版块 -> 编辑课程栏目」，用 el-tree 维护在线课 |
| [column__classroomUpdate](column__classroomUpdate.md) | `/column/classroomUpdate` | 平台版块 > 编辑视频课程 | `BRANCHED` | `llm` | 5 | 「编辑视频课程」页（/column/classroomUpdate）位于「平台版块 -> 编辑视频课程」，是在线课堂课程的新增/编辑表单，内 |
| [column__commonProblem](column__commonProblem.md) | `/column/commonProblem` | 平台版块 > 编辑服务 | `COMPLEX` | `llm` | 7 | 「编辑服务」页（/column/commonProblem，菜单归属「平台版块 -> 编辑服务」）是协会易官网服务窗口条目的新增/编辑表单： |
| [column__continueEducationEdit](column__continueEducationEdit.md) | `/column/continueEducationEdit` | 平台版块 > 继续教育编辑 | `COMPLEX` | `llm` | 12 | 「继续教育编辑」页（/column/continueEducationEdit，菜单归属「平台版块 -> 继续教育编辑」）以四个 Tab 承 |
| [column__continueEducationExamEdit](column__continueEducationExamEdit.md) | `/column/continueEducationExamEdit` | 平台版块 > 添加继续教育考试 | `BRANCHED` | `llm` | 0 | 「添加继续教育考试」页（/column/continueEducationExamEdit）是继续教育考试的新增/编辑壳页面：模板只渲染一个 |
| [column__continueEducationList](column__continueEducationList.md) | `/column/continueEducationList` | 平台版块 > 继续教育 | `COMPLEX` | `llm` | 3 | 「继续教育」项目列表页（/column/continueEducationList，菜单「平台版块 -> 继续教育」）是继续教育项目的维护入 |
| [column__continueEducationSignList](column__continueEducationSignList.md) | `/column/continueEducationSignList` | 平台版块 > 继续教育报名列表 | `COMPLEX` | `llm` | 6 | 「继续教育报名列表」页（/column/continueEducationSignList，菜单「平台版块 -> 继续教育报名列表」）展示某 |
| [column__continueEducationTraining](column__continueEducationTraining.md) | `/column/continueEducationTraining` | 平台版块 > 继续教育课程列表 | `BRANCHED` | `llm` | 1 | 「继续教育课程列表」页（/column/continueEducationTraining）位于「平台版块 -> 继续教育课程列表」，是继续 |
| [column__continueEducationTrainingEdit](column__continueEducationTrainingEdit.md) | `/column/continueEducationTrainingEdit` | 平台版块 > 添加继续教育培训 | `BRANCHED` | `llm` | 0 | 「添加继续教育培训」页（/column/continueEducationTrainingEdit）位于「平台版块 -> 添加继续教育培训」 |
| [column__fileList](column__fileList.md) | `/column/fileList` | 平台版块 > 重要文件 | `BRANCHED` | `llm` | 4 | 「重要文件」页（/column/fileList）位于「平台版块 -> 重要文件」，是协会官网/小程序重要文件资料的上传与维护页。路由表未声 |
| [column__forumCategory](column__forumCategory.md) | `/column/forumCategory` | 平台版块 > 论坛分类 | `BRANCHED` | `llm` | 4 | 「论坛分类」页（/column/forumCategory）位于「平台版块 -> 论坛分类」，用于维护论坛帖子分类字典：顶部展示分类数量，表 |
| [column__forumDetail](column__forumDetail.md) | `/column/forumDetail` | 平台版块 > 论坛详情 | `BRANCHED` | `llm` | 3 | 「论坛详情」页（/column/forumDetail）位于「平台版块 -> 论坛详情」，用于编辑单个论坛帖子的标题、分类与富文本正文。cr |
| [column__forumList](column__forumList.md) | `/column/forumList` | 平台版块 > 论坛管理 | `BRANCHED` | `llm` | 5 | 「论坛管理」页（/column/forumList）位于「平台版块 -> 论坛管理」，是论坛帖子的运营列表：顶部显示帖子总数、按分类下拉筛选 |
| [column__forumReply](column__forumReply.md) | `/column/forumReply` | 平台版块 > 评论列表 | `BRANCHED` | `llm` | 3 | 「评论列表」页（/column/forumReply）位于「平台版块 -> 评论列表」，是论坛某条帖子下的评论管理页。左侧菜单显隐由后端返回 |
| [column__memberServe](column__memberServe.md) | `/column/memberServe` | 平台版块 > 服务窗口 | `COMPLEX` | `llm` | 6 | 「服务窗口」页（/column/memberServe）位于「平台版块 -> 服务窗口」，是协会处理会员咨询与配置服务项目的多视图页，靠 t |
| [column__partyCenter](column__partyCenter.md) | `/column/partyCenter` | 平台版块 > 党建中心 | `COMPLEX` | `llm` | 6 | 「党建中心」页（/column/partyCenter）位于「平台版块 -> 党建中心」，是协会官网党建模块的集中配置页。页面首个 Tab「 |
| [column__partyMemberEdit](column__partyMemberEdit.md) | `/column/partyMemberEdit` | 平台版块 > 党组成员 | `BRANCHED` | `llm` | 3 | 「党组成员」页（/column/partyMemberEdit，query.id 为党组成员 ID）是党建中心的党组成员新建与编辑页：左侧由 |
| [column__partyNewEdit](column__partyNewEdit.md) | `/column/partyNewEdit` | 平台版块 > 党建动态编辑 | `BRANCHED` | `llm` | 3 | 「党建动态编辑」页（/column/partyNewEdit，query 携带 id / categoryName / categorySn |
| [column__periodical](column__periodical.md) | `/column/periodical` | 平台版块 > 会刊专栏 | `COMPLEX` | `llm` | 8 | 「会刊专栏」页（/column/periodical，左侧菜单「平台版块 -> 会刊专栏」）用于配置协会官网会刊栏目：三个折叠面板分别维护期 |
| [column__pluginList](column__pluginList.md) | `/column/pluginList` | 平台版块 > 行业插件 | `TRIVIAL` | `llm` | 0 | 「行业插件」页（/column/pluginList，左侧菜单「平台版块 -> 行业插件」）是插件入口卡片页，整页只有一张 el-card  |
| [column__skillExamEdit](column__skillExamEdit.md) | `/column/skillExamEdit` | 平台版块 > 职业技能认定编辑 | `COMPLEX` | `llm` | 6 | 「职业技能认定编辑」页（/column/skillExamEdit，左侧菜单「平台版块 -> 职业技能认定编辑」）用于新建或编辑考试批次：批 |
| [column__skillExamExaminerList](column__skillExamExaminerList.md) | `/column/skillExamExaminerList` | 平台版块 > 职业技能认定考评员 | `COMPLEX` | `llm` | 6 | 「职业技能认定考评员」页（/column/skillExamExaminerList）是单个认定批次的考评员名单维护页：页头展示「批次名称  |
| [column__skillExamList](column__skillExamList.md) | `/column/skillExamList` | 平台版块 > 职业技能认定 | `COMPLEX` | `llm` | 4 | 「职业技能认定」页（/column/skillExamList）是职业技能认定批次的列表与配置入口：按批次名称搜索、分页浏览批次，可新增/编 |
| [column__skillExamScoreDetail](column__skillExamScoreDetail.md) | `/column/skillExamScoreDetail` | 平台版块 > 职业技能认定考评详情 | `BRANCHED` | `llm` | 4 | 「职业技能认定考评详情」页（/column/skillExamScoreDetail）是单个考生在当前批次某张考卷上的只读/改分评卷页：页头 |
| [column__skillExamScoreList](column__skillExamScoreList.md) | `/column/skillExamScoreList` | 平台版块 > 职业技能认定成绩 | `BRANCHED` | `llm` | 3 | 「职业技能认定成绩」页（/column/skillExamScoreList）属于「平台版块」菜单域，展示某一职业技能认定批次下全体考生的总 |
| [column__skillExamScoreLog](column__skillExamScoreLog.md) | `/column/skillExamScoreLog` | 平台版块 > 职业技能认定考评记录 | `BRANCHED` | `llm` | 1 | 「职业技能认定考评记录」页（/column/skillExamScoreLog）属于「平台版块」菜单域，按考试批次汇总展示考评打分的变更审计 |
| [column__skillExamScoreLogDetail](column__skillExamScoreLogDetail.md) | `/column/skillExamScoreLogDetail` | 平台版块 > 职业技能认定考评记录详情 | `BRANCHED` | `llm` | 1 | 「职业技能认定考评记录详情」页（/column/skillExamScoreLogDetail）是考评记录列表 /column/skillE |
| [column__skillExamSignList](column__skillExamSignList.md) | `/column/skillExamSignList` | 平台版块 > 职业技能认定报名列表 | `BRANCHED` | `llm` | 4 | 「职业技能认定报名列表」页（/column/skillExamSignList）位于「平台版块 -> 职业技能认定报名列表」，是某场职业技能 |
