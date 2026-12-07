# 菜单域索引与确定性导航图：`activitySet`

- 路由总数：**76**（page=74 / layout=1 / redirect=1）
- 跨页跳转边：**124**（已解析目标路由：97）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `activitySet` | `layout` | `/activitySet` | 活动管理 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__ActivitySignList` | `page` | `/activitySet/ActivitySignList` | 活动管理 > 参会者列表 | `COMPLEX` | 42 | 14 | 1/11 |
| `activitySet__ActivityVote` | `page` | `/activitySet/ActivityVote` | 活动管理 > 活动表决 | `BRANCHED` | 3 | 0 | 1/2 |
| `activitySet__ActivityVoteEdit` | `page` | `/activitySet/ActivityVoteEdit` | 活动管理 > 发起表决任务 | `BRANCHED` | 3 | 1 | 1/0 |
| `activitySet__ChamberActivity` | `page` | `/activitySet/ChamberActivity` | 活动管理 > 活动列表 | `COMPLEX` | 17 | 5 | 5/22 |
| `activitySet__ChamberActivityEdit` | `page` | `/activitySet/ChamberActivityEdit` | 活动管理 > 编辑活动 | `COMPLEX` | 18 | 13 | 4/7 |
| `activitySet__ChamberActivityLive` | `page` | `/activitySet/ChamberActivityLive` | 活动管理 > LIVE现场 | `BRANCHED` | 1 | 3 | 1/1 |
| `activitySet__activityAudit` | `page` | `/activitySet/activityAudit` | 活动管理 > 发布审核 | `BRANCHED` | 2 | 0 | 0/1 |
| `activitySet__activityBanquet` | `page` | `/activitySet/activityBanquet` | 活动管理 > 资源分配 | `COMPLEX` | 24 | 2 | 2/3 |
| `activitySet__activityClassification` | `page` | `/activitySet/activityClassification` | 活动管理 > 活动分类管理 | `BRANCHED` | 0 | 1 | 1/0 |
| `activitySet__activityEditChess` | `page` | `/activitySet/activityEditChess` | 活动管理 > 棋类赛事 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityEditDrawLots` | `page` | `/activitySet/activityEditDrawLots` | 活动管理 > 抽签活动 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityEditExamLevel` | `page` | `/activitySet/activityEditExamLevel` | 活动管理 > 考级活动 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityEditLive` | `page` | `/activitySet/activityEditLive` | 活动管理 > 现场活动 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityEditOffineTrain` | `page` | `/activitySet/activityEditOffineTrain` | 活动管理 > 线下培训 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityEditSports` | `page` | `/activitySet/activityEditSports` | 活动管理 > 体育赛事 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__activityGiven` | `page` | `/activitySet/activityGiven` | 活动管理 > 企业码 | `COMPLEX` | 8 | 2 | 2/1 |
| `activitySet__activityIconList` | `page` | `/activitySet/activityIconList` | 活动管理 > 活动工具栏 | `BRANCHED` | 1 | 1 | 1/0 |
| `activitySet__activityMatchList` | `page` | `/activitySet/activityMatchList` | 活动管理 > 对阵表 | `BRANCHED` | 4 | 1 | 1/0 |
| `activitySet__activityReport` | `page` | `/activitySet/activityReport` | 活动管理 > 活动报告 | `BRANCHED` | 3 | 0 | 1/1 |
| `activitySet__activitySettingTemplateEdit` | `page` | `/activitySet/activitySettingTemplateEdit` | 活动管理 > 编辑活动模板配置 | `BRANCHED` | 5 | 4 | 1/2 |
| `activitySet__activitySettingTemplateList` | `page` | `/activitySet/activitySettingTemplateList` | 活动管理 > 活动模板配置 | `BRANCHED` | 5 | 0 | 2/1 |
| `activitySet__activitySignUpLog` | `page` | `/activitySet/activitySignUpLog` | 活动管理 > 报名日志 | `SIMPLE_CRUD` | 1 | 0 | 0/1 |
| `activitySet__activitySportsResult` | `page` | `/activitySet/activitySportsResult` | 活动管理 > 赛事成绩 | `BRANCHED` | 5 | 2 | 1/0 |
| `activitySet__activityTemplateIconList` | `page` | `/activitySet/activityTemplateIconList` | 活动管理 > 活动模板工具栏 | `BRANCHED` | 1 | 1 | 1/0 |
| `activitySet__answerList` | `page` | `/activitySet/answerList` | 活动管理 > 答案列表 | `COMPLEX` | 9 | 7 | 3/4 |
| `activitySet__answerPercent` | `page` | `/activitySet/answerPercent` | 活动管理 > 答案统计 | `BRANCHED` | 2 | 0 | 1/1 |
| `activitySet__banquetPreview` | `page` | `/activitySet/banquetPreview` | 活动管理 > 分配预览 | `BRANCHED` | 2 | 0 | 1/2 |
| `activitySet__cardPrintConfig` | `page` | `/activitySet/cardPrintConfig` | 活动管理 > 胸卡打印配置 | `BRANCHED` | 3 | 0 | 2/0 |
| `activitySet__collectInfoList` | `page` | `/activitySet/collectInfoList` | 活动管理 > 信息收集 | `BRANCHED` | 0 | 1 | 1/0 |
| `activitySet__contributeList` | `page` | `/activitySet/contributeList` | 活动管理 > 作品投稿 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__dailyHistory` | `page` | `/activitySet/dailyHistory` | 活动管理 > 个人历史得分 | `SIMPLE_CRUD` | 1 | 0 | 2/2 |
| `activitySet__dailyQuestion` | `page` | `/activitySet/dailyQuestion` | 活动管理 > 每日答题 | `COMPLEX` | 5 | 0 | 0/5 |
| `activitySet__dataReport` | `page` | `/activitySet/dataReport` | 活动管理 > 数据上报 | `BRANCHED` | 0 | 1 | 0/0 |
| `activitySet__dataStatistics` | `page` | `/activitySet/dataStatistics` | 活动管理 > 数据统计 | `BRANCHED` | 5 | 0 | 2/1 |
| `activitySet__defaultSignForm` | `redirect` | `/activitySet/defaultSignForm` | 活动管理 > 活动模板配置 | `TRIVIAL` | 0 | 0 | 0/1 |
| `activitySet__documentSet` | `page` | `/activitySet/documentSet` | 活动管理 > 活动文档配置 | `BRANCHED` | 1 | 1 | 1/0 |
| `activitySet__documentSetEdit` | `page` | `/activitySet/documentSetEdit` | 活动管理 > 活动文档详情 | `BRANCHED` | 1 | 2 | 1/0 |
| `activitySet__electionEdit` | `page` | `/activitySet/electionEdit` | 活动管理 > 选举详情 | `COMPLEX` | 10 | 4 | 2/0 |
| `activitySet__electionList` | `page` | `/activitySet/electionList` | 活动管理 > 差额选举 | `BRANCHED` | 4 | 1 | 0/3 |
| `activitySet__electionRes` | `page` | `/activitySet/electionRes` | 活动管理 > 选举结果 | `BRANCHED` | 2 | 1 | 1/1 |
| `activitySet__expertSubmit` | `page` | `/activitySet/expertSubmit` | 活动管理 > 参会专家 | `BRANCHED` | 3 | 1 | 1/1 |
| `activitySet__knowledgeRaceEdit` | `page` | `/activitySet/knowledgeRaceEdit` | 活动管理 > 添加知识竞赛 | `BRANCHED` | 1 | 1 | 2/0 |
| `activitySet__knowledgeRaceList` | `page` | `/activitySet/knowledgeRaceList` | 活动管理 > 知识竞赛 | `COMPLEX` | 5 | 0 | 0/4 |
| `activitySet__knowledgeRaceRankList` | `page` | `/activitySet/knowledgeRaceRankList` | 活动管理 > 竞赛排名 | `BRANCHED` | 4 | 0 | 1/1 |
| `activitySet__materialReceive` | `page` | `/activitySet/materialReceive` | 活动管理 > 现场码记录 | `BRANCHED` | 1 | 0 | 1/1 |
| `activitySet__materialServe` | `page` | `/activitySet/materialServe` | 活动管理 > 现场码 | `BRANCHED` | 4 | 0 | 1/2 |
| `activitySet__meetingSeat` | `page` | `/activitySet/meetingSeat` | 活动管理 > 会议排座 | `COMPLEX` | 22 | 0 | 1/1 |
| `activitySet__optionUpdata` | `page` | `/activitySet/optionUpdata` | 活动管理 > 编辑选项 | `BRANCHED` | 3 | 2 | 2/1 |
| `activitySet__questReport` | `page` | `/activitySet/questReport` | 活动管理 > 答卷 | `BRANCHED` | 1 | 1 | 1/0 |
| `activitySet__question` | `page` | `/activitySet/question` | 活动管理 > 问卷题目列表 | `BRANCHED` | 0 | 1 | 3/0 |
| `activitySet__questionAdd` | `page` | `/activitySet/questionAdd` | 活动管理 > 编辑每日答题 | `BRANCHED` | 4 | 2 | 2/1 |
| `activitySet__questionDetail` | `page` | `/activitySet/questionDetail` | 活动管理 > 问卷详情 | `BRANCHED` | 1 | 3 | 2/1 |
| `activitySet__questionList` | `page` | `/activitySet/questionList` | 活动管理 > 问卷调查 | `COMPLEX` | 7 | 2 | 0/9 |
| `activitySet__questionStat` | `page` | `/activitySet/questionStat` | 活动管理 > 每日答题题目统计 | `BRANCHED` | 2 | 0 | 1/1 |
| `activitySet__raceExamEdit` | `page` | `/activitySet/raceExamEdit` | 活动管理 > 添加竞赛考试 | `BRANCHED` | 0 | 1 | 2/0 |
| `activitySet__raceExamList` | `page` | `/activitySet/raceExamList` | 活动管理 > 知识竞赛考试 | `BRANCHED` | 0 | 1 | 1/0 |
| `activitySet__regionRank` | `page` | `/activitySet/regionRank` | 活动管理 > 每日答题地区排名 | `BRANCHED` | 2 | 0 | 1/1 |
| `activitySet__resolveGroupEdit` | `page` | `/activitySet/resolveGroupEdit` | 活动管理 > 编辑分组 | `COMPLEX` | 7 | 2 | 0/1 |
| `activitySet__resolveList` | `page` | `/activitySet/resolveList` | 活动管理 > 议事表决 | `BRANCHED` | 0 | 1 | 0/1 |
| `activitySet__resolveRes` | `page` | `/activitySet/resolveRes` | 活动管理 > 表决统计 | `COMPLEX` | 8 | 1 | 4/1 |
| `activitySet__resolveResList` | `page` | `/activitySet/resolveResList` | 活动管理 > 表决答卷 | `BRANCHED` | 5 | 0 | 5/1 |
| `activitySet__resource` | `page` | `/activitySet/resource` | 活动管理 > 资源列表 | `COMPLEX` | 6 | 1 | 1/2 |
| `activitySet__scanCodeSignIn` | `page` | `/activitySet/scanCodeSignIn` | 活动管理 > 扫码入场码 | `SIMPLE_CRUD` | 1 | 0 | 0/0 |
| `activitySet__setUsers` | `page` | `/activitySet/setUsers` | 活动管理 > 设置用户 | `BRANCHED` | 5 | 1 | 1/0 |
| `activitySet__shotServe` | `page` | `/activitySet/shotServe` | 活动管理 > 拍摄服务 | `BRANCHED` | 3 | 0 | 1/1 |
| `activitySet__signUpModifyLogList` | `page` | `/activitySet/signUpModifyLogList` | 活动管理 > 报名修改日志 | `BRANCHED` | 2 | 0 | 3/1 |
| `activitySet__signUpSet` | `page` | `/activitySet/signUpSet` | 活动管理 > 报名表单 | `BRANCHED` | 5 | 1 | 5/0 |
| `activitySet__userRank` | `page` | `/activitySet/userRank` | 活动管理 > 每日答题个人排名 | `BRANCHED` | 2 | 0 | 1/2 |
| `activitySet__voteDetail` | `page` | `/activitySet/voteDetail` | 活动管理 > 编辑投票 | `BRANCHED` | 2 | 2 | 2/1 |
| `activitySet__voteList` | `page` | `/activitySet/voteList` | 活动管理 > 投票评选 | `COMPLEX` | 6 | 0 | 0/5 |
| `activitySet__voteMatters` | `page` | `/activitySet/voteMatters` | 活动管理 > 表决事项 | `COMPLEX` | 8 | 4 | 1/4 |
| `activitySet__voteOptionList` | `page` | `/activitySet/voteOptionList` | 活动管理 > 选项列表 | `BRANCHED` | 3 | 1 | 1/3 |
| `activitySet__voteQuestList` | `page` | `/activitySet/voteQuestList` | 活动管理 > 投票问题列表 | `BRANCHED` | 3 | 3 | 1/2 |
| `activitySet__voteResult` | `page` | `/activitySet/voteResult` | 活动管理 > 投票统计 | `BRANCHED` | 4 | 0 | 2/1 |
| `activitySet__worksList` | `page` | `/activitySet/worksList` | 活动管理 > 作品列表 | `COMPLEX` | 8 | 2 | 0/1 |
