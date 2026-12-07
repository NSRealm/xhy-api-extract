# 菜单域索引与确定性导航图：`column`

- 路由总数：**30**（page=29 / layout=1 / redirect=0）
- 跨页跳转边：**46**（已解析目标路由：41）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `column` | `layout` | `/column` | 平台版块 | `BRANCHED` | 0 | 1 | 0/0 |
| `column__classroom` | `page` | `/column/classroom` | 平台版块 > 在线课堂 | `BRANCHED` | 4 | 1 | 0/2 |
| `column__classroomCategory` | `page` | `/column/classroomCategory` | 平台版块 > 编辑课程栏目 | `BRANCHED` | 3 | 1 | 2/1 |
| `column__classroomUpdate` | `page` | `/column/classroomUpdate` | 平台版块 > 编辑视频课程 | `BRANCHED` | 5 | 2 | 1/2 |
| `column__commonProblem` | `page` | `/column/commonProblem` | 平台版块 > 编辑服务 | `BRANCHED` | 5 | 1 | 0/2 |
| `column__continueEducationEdit` | `page` | `/column/continueEducationEdit` | 平台版块 > 继续教育编辑 | `COMPLEX` | 10 | 4 | 2/4 |
| `column__continueEducationExamEdit` | `page` | `/column/continueEducationExamEdit` | 平台版块 > 添加继续教育考试 | `BRANCHED` | 0 | 1 | 2/0 |
| `column__continueEducationList` | `page` | `/column/continueEducationList` | 平台版块 > 继续教育 | `COMPLEX` | 3 | 1 | 0/5 |
| `column__continueEducationSignList` | `page` | `/column/continueEducationSignList` | 平台版块 > 继续教育报名列表 | `COMPLEX` | 6 | 6 | 1/2 |
| `column__continueEducationTraining` | `page` | `/column/continueEducationTraining` | 平台版块 > 继续教育课程列表 | `BRANCHED` | 1 | 1 | 1/2 |
| `column__continueEducationTrainingEdit` | `page` | `/column/continueEducationTrainingEdit` | 平台版块 > 添加继续教育培训 | `BRANCHED` | 0 | 1 | 2/0 |
| `column__fileList` | `page` | `/column/fileList` | 平台版块 > 重要文件 | `BRANCHED` | 2 | 0 | 0/0 |
| `column__forumCategory` | `page` | `/column/forumCategory` | 平台版块 > 论坛分类 | `BRANCHED` | 2 | 0 | 1/0 |
| `column__forumDetail` | `page` | `/column/forumDetail` | 平台版块 > 论坛详情 | `BRANCHED` | 3 | 2 | 1/0 |
| `column__forumList` | `page` | `/column/forumList` | 平台版块 > 论坛管理 | `BRANCHED` | 3 | 1 | 0/3 |
| `column__forumReply` | `page` | `/column/forumReply` | 平台版块 > 评论列表 | `BRANCHED` | 3 | 1 | 1/0 |
| `column__memberServe` | `page` | `/column/memberServe` | 平台版块 > 服务窗口 | `COMPLEX` | 6 | 6 | 5/3 |
| `column__partyCenter` | `page` | `/column/partyCenter` | 平台版块 > 党建中心 | `COMPLEX` | 6 | 4 | 0/2 |
| `column__partyMemberEdit` | `page` | `/column/partyMemberEdit` | 平台版块 > 党组成员 | `BRANCHED` | 1 | 4 | 0/1 |
| `column__partyNewEdit` | `page` | `/column/partyNewEdit` | 平台版块 > 党建动态编辑 | `BRANCHED` | 3 | 4 | 0/1 |
| `column__periodical` | `page` | `/column/periodical` | 平台版块 > 会刊专栏 | `COMPLEX` | 8 | 1 | 0/0 |
| `column__pluginList` | `page` | `/column/pluginList` | 平台版块 > 行业插件 | `TRIVIAL` | 0 | 0 | 0/0 |
| `column__skillExamEdit` | `page` | `/column/skillExamEdit` | 平台版块 > 职业技能认定编辑 | `COMPLEX` | 6 | 2 | 3/2 |
| `column__skillExamExaminerList` | `page` | `/column/skillExamExaminerList` | 平台版块 > 职业技能认定考评员 | `COMPLEX` | 6 | 2 | 1/1 |
| `column__skillExamList` | `page` | `/column/skillExamList` | 平台版块 > 职业技能认定 | `COMPLEX` | 4 | 1 | 5/6 |
| `column__skillExamScoreDetail` | `page` | `/column/skillExamScoreDetail` | 平台版块 > 职业技能认定考评详情 | `BRANCHED` | 4 | 1 | 1/1 |
| `column__skillExamScoreList` | `page` | `/column/skillExamScoreList` | 平台版块 > 职业技能认定成绩 | `BRANCHED` | 3 | 1 | 2/2 |
| `column__skillExamScoreLog` | `page` | `/column/skillExamScoreLog` | 平台版块 > 职业技能认定考评记录 | `BRANCHED` | 1 | 1 | 2/2 |
| `column__skillExamScoreLogDetail` | `page` | `/column/skillExamScoreLogDetail` | 平台版块 > 职业技能认定考评记录详情 | `BRANCHED` | 1 | 0 | 1/1 |
| `column__skillExamSignList` | `page` | `/column/skillExamSignList` | 平台版块 > 职业技能认定报名列表 | `BRANCHED` | 4 | 2 | 1/1 |
