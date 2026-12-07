# 菜单域索引与确定性导航图：`training`

- 路由总数：**21**（page=20 / layout=1 / redirect=0）
- 跨页跳转边：**51**（已解析目标路由：41）

## 路由清单

| `pageId` | 类型 | 路由路径 | 菜单标题 | 复杂度 | API数 | 共享组件 | 入/出度 |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| `training` | `layout` | `/training` | 在线培训 | `BRANCHED` | 0 | 1 | 0/0 |
| `training__classes` | `page` | `/training/classes` | 在线培训 > 课程内容 | `COMPLEX` | 13 | 3 | 4/3 |
| `training__classesEdit` | `page` | `/training/classesEdit` | 在线培训 > 课程内容 | `COMPLEX` | 10 | 2 | 1/1 |
| `training__exam` | `page` | `/training/exam` | 在线培训 > 在线考试 | `COMPLEX` | 11 | 1 | 0/10 |
| `training__examClassification` | `page` | `/training/examClassification` | 在线培训 > 考试分类管理 | `BRANCHED` | 0 | 1 | 1/0 |
| `training__examResults` | `page` | `/training/examResults` | 在线培训 > 考试结果 | `COMPLEX` | 11 | 3 | 5/3 |
| `training__examSignList` | `page` | `/training/examSignList` | 在线培训 > 考试报名列表 | `BRANCHED` | 5 | 7 | 1/3 |
| `training__examTopic` | `page` | `/training/examTopic` | 在线培训 > 考试题目 | `COMPLEX` | 12 | 4 | 1/2 |
| `training__examUpdate` | `page` | `/training/examUpdate` | 在线培训 > 编辑考试 | `COMPLEX` | 14 | 5 | 3/1 |
| `training__exerciseRecord` | `page` | `/training/exerciseRecord` | 在线培训 > 刷题记录 | `BRANCHED` | 2 | 0 | 3/2 |
| `training__paperContent` | `page` | `/training/paperContent` | 在线培训 > 试卷内容 | `BRANCHED` | 1 | 0 | 1/1 |
| `training__paperList` | `page` | `/training/paperList` | 在线培训 > 试卷管理 | `COMPLEX` | 7 | 1 | 1/1 |
| `training__questionBank` | `page` | `/training/questionBank` | 在线培训 > 考试题库 | `COMPLEX` | 6 | 0 | 0/2 |
| `training__studentDetail` | `page` | `/training/studentDetail` | 在线培训 > 学员详情 | `COMPLEX` | 7 | 5 | 1/1 |
| `training__studentList` | `page` | `/training/studentList` | 在线培训 > 学员管理 | `COMPLEX` | 2 | 2 | 0/4 |
| `training__swiper` | `page` | `/training/swiper` | 在线培训 > 课程轮播 | `COMPLEX` | 6 | 1 | 0/0 |
| `training__training` | `page` | `/training/training` | 在线培训 > 在线课程 | `COMPLEX` | 10 | 2 | 0/8 |
| `training__trainingExamEdit` | `page` | `/training/trainingExamEdit` | 在线培训 > 添加课程考试 | `BRANCHED` | 0 | 1 | 2/0 |
| `training__trainingSignList` | `page` | `/training/trainingSignList` | 在线培训 > 报名列表 | `COMPLEX` | 9 | 8 | 1/5 |
| `training__trainingTag` | `page` | `/training/trainingTag` | 在线培训 > 培训分类 | `BRANCHED` | 0 | 1 | 1/0 |
| `training__trainingUpdate` | `page` | `/training/trainingUpdate` | 在线培训 > 编辑课程 | `COMPLEX` | 20 | 4 | 1/4 |
