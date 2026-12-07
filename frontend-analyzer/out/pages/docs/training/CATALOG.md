# 前端页面行为说明目录：`training`

已渲染 **21** 篇逐路由 Markdown 文档。

| `pageId` | 路由路径 | 菜单标题 | 复杂度 | 生成方式 | API数 | 摘要 |
| --- | --- | --- | --- | --- | ---: | --- |
| [training](training.md) | `/training` | 在线培训 | `BRANCHED` | `deterministic_auto` | 0 | 共享业务布局路由 `/training`（菜单分组「在线培训」），挂载共享布局组件 `comp__views__Home`（`src/vie |
| [training__classes](training__classes.md) | `/training/classes` | 在线培训 > 课程内容 | `COMPLEX` | `llm` | 13 | 「课程内容」列表页（/training/classes）位于「在线培训 -> 课程内容」，按 query.id（课程 ID）与 query. |
| [training__classesEdit](training__classesEdit.md) | `/training/classesEdit` | 在线培训 > 课程内容 | `COMPLEX` | `llm` | 10 | 「课程内容编辑」页（/training/classesEdit）由「课程内容」列表页的「添加 / 编辑」按钮进入，按 query.type  |
| [training__exam](training__exam.md) | `/training/exam` | 在线培训 > 在线考试 | `COMPLEX` | `llm` | 11 | 「在线考试」列表页（/training/exam）位于左侧导航「在线培训 -> 在线考试」，用于维护协会在线考试（组件同时支持 examTy |
| [training__examClassification](training__examClassification.md) | `/training/examClassification` | 在线培训 > 考试分类管理 | `BRANCHED` | `llm` | 0 | 「考试分类管理」页（/training/examClassification）是从「在线考试」页「分类管理」按钮进入的考试分类维护页，本页路 |
| [training__examResults](training__examResults.md) | `/training/examResults` | 在线培训 > 考试结果 | `COMPLEX` | `llm` | 11 | 「考试结果」页（/training/examResults）展示某场考试（同一组件也服务培训课程与继续教育项目，由 query.type 区 |
| [training__examSignList](training__examSignList.md) | `/training/examSignList` | 在线培训 > 考试报名列表 | `BRANCHED` | `llm` | 5 | 「考试报名列表」页（/training/examSignList，左侧导航「在线培训 -> 考试报名列表」）是某场考试的报名人员清单：顶部显 |
| [training__examTopic](training__examTopic.md) | `/training/examTopic` | 在线培训 > 考试题目 | `COMPLEX` | `llm` | 12 | 「考试题目」页（/training/examTopic，路由表中静态声明 meta.hidden: true）是某个题库的题目维护台：由「在 |
| [training__examUpdate](training__examUpdate.md) | `/training/examUpdate` | 在线培训 > 编辑考试 | `COMPLEX` | `llm` | 14 | 「编辑考试」页（/training/examUpdate）位于「在线培训 -> 编辑考试」，是考试的新增/编辑一体化表单页：以 $route |
| [training__exerciseRecord](training__exerciseRecord.md) | `/training/exerciseRecord` | 在线培训 > 刷题记录 | `BRANCHED` | `llm` | 2 | 「刷题记录」页（/training/exerciseRecord）位于「在线培训 -> 刷题记录」，是从「在线考试」列表行内「刷题记录」按钮 |
| [training__paperContent](training__paperContent.md) | `/training/paperContent` | 在线培训 > 试卷内容 | `BRANCHED` | `llm` | 1 | 「试卷内容」页（/training/paperContent）位于「在线培训 -> 试卷内容」，是从「试卷管理」列表行内「试卷内容」按钮跳入 |
| [training__paperList](training__paperList.md) | `/training/paperList` | 在线培训 > 试卷管理 | `COMPLEX` | `llm` | 7 | 「试卷管理」页（/training/paperList，菜单「在线培训 -> 试卷管理」）维护在线培训考试的试卷清单：顶部显示「试卷数量」并 |
| [training__questionBank](training__questionBank.md) | `/training/questionBank` | 在线培训 > 考试题库 | `COMPLEX` | `llm` | 6 | 「考试题库」页（/training/questionBank，菜单「在线培训 -> 考试题库」）管理在线培训考试的题库：顶部显示「题库数量」 |
| [training__studentDetail](training__studentDetail.md) | `/training/studentDetail` | 在线培训 > 学员详情 | `COMPLEX` | `llm` | 7 | 「学员详情」页（/training/studentDetail）路由名 studentDetail，属于「在线培训 -> 学员详情」，是从学 |
| [training__studentList](training__studentList.md) | `/training/studentList` | 在线培训 > 学员管理 | `COMPLEX` | `llm` | 2 | 「学员管理」页（/training/studentList）路由名 studentList，位于「在线培训 -> 学员管理」，是协会在线培训 |
| [training__swiper](training__swiper.md) | `/training/swiper` | 在线培训 > 课程轮播 | `COMPLEX` | `llm` | 6 | 「课程轮播」页（/training/swiper）路由名 swiper，位于「在线培训 -> 课程轮播」，用于维护课程模块（moduleTy |
| [training__training](training__training.md) | `/training/training` | 在线培训 > 在线课程 | `COMPLEX` | `llm` | 10 | 「在线课程」页（/training/training）位于「在线培训 -> 在线课程」，是培训课程的列表管理页：顶部提供发布状态、培训分类两 |
| [training__trainingExamEdit](training__trainingExamEdit.md) | `/training/trainingExamEdit` | 在线培训 > 添加课程考试 | `BRANCHED` | `llm` | 0 | 「添加课程考试」页（/training/trainingExamEdit）位于「在线培训 -> 添加课程考试」，本身只有 36 行，是一个纯 |
| [training__trainingSignList](training__trainingSignList.md) | `/training/trainingSignList` | 在线培训 > 报名列表 | `COMPLEX` | `llm` | 9 | 「报名列表」页（/training/trainingSignList）是「在线培训」下某门课程/班级的报名学员清单页，`created` 中 |
| [training__trainingTag](training__trainingTag.md) | `/training/trainingTag` | 在线培训 > 培训分类 | `BRANCHED` | `llm` | 0 | 「培训分类」页（/training/trainingTag）是「在线培训」下维护培训课程分类的页面，路由组件本身只有一行模板，全部界面与增删 |
| [training__trainingUpdate](training__trainingUpdate.md) | `/training/trainingUpdate` | 在线培训 > 编辑课程 | `COMPLEX` | `llm` | 20 | 「编辑课程」页（/training/trainingUpdate，位于「在线培训 → 编辑课程」）是课程新增/编辑一体化表单页：主要入口是「 |
