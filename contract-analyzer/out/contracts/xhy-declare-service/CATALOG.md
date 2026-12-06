# xhy-declare-service 接口契约与行为目录

- 路由总数：**255** 条（其中含 LLM 行为说明：**255** 条）

## AdminDeclarationDocTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/docTemplate/add` | 新增项目申报导出模板 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_type` | [✨ LLM](docs/36587601e8bf796b.md) |
| `POST` | `/admin/declaration/docTemplate/update` | 更新项目申报导出模板 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_type` | [✨ LLM](docs/f0c7b8a9f09597b9.md) |
| `POST` | `/admin/declaration/docTemplate/delete` | 删除项目申报导出模板 | `admin_required` | `COMPLEX` | `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node`, `xhy_project_declaration_doc_template_type` | [✨ LLM](docs/a214f32bc52640ae.md) |
| `GET` | `/admin/declaration/docTemplate/list` | 项目申报导出模板列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/2ea7e5de21338687.md) |

## AdminDeclarationFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/form/nodeContext` | 获取当前审核节点表单能力 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/735548ad8cb6e046.md) |
| `POST` | `/admin/declaration/form/nodeTemplate` | 合并当前节点答案和已保存申报答案下载模板 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/c73c7919da8f184f.md) |
| `GET` | `/admin/declaration/form/processDocuments` | 查看已上传的流程文档 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/53e7787581cab411.md) |
| `POST` | `/admin/declaration/form/pageWithAnswer` | 获取表单结构及答案 | `admin_required` | `BRANCHED` | `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/64563a9078de43f2.md) |
| `POST` | `/admin/declaration/form/addPage` | 添加表单页 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/a9ce932a7b72337f.md) |
| `POST` | `/admin/declaration/form/updatePage` | 更新表单页 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/dd1407f3e1d0c4a6.md) |
| `GET` | `/admin/declaration/form/mappingOptions` | 申报字段映射可选项 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/86fa9e950667051d.md) |
| `POST` | `/admin/declaration/form/mapField` | 映射申报字段业务属性或字段池 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/27210c8064f5951a.md) |
| `POST` | `/admin/declaration/form/deletePage` | 删除表单页 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type_page` | [✨ LLM](docs/2793c4980eaf8728.md) |

## AdminDeclarationProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/process/ensureNodeForm` | 配置节点表单 | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/5e74a99b702650b7.md) |
| `POST` | `/admin/declaration/process/clearNodeForm` | 取消节点表单 | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/28dec5d88c30e075.md) |
| `POST` | `/admin/declaration/process/addProcessNode` | 创建流程节点 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template_node`, `xhy_project_declaration_result_type` | [✨ LLM](docs/7f3fb056304a8087.md) |
| `POST` | `/admin/declaration/process/updateProcessNode` | 编辑流程节点 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template_node`, `xhy_project_declaration_result_type` | [✨ LLM](docs/4a9f24b89e9c19ce.md) |
| `GET` | `/admin/declaration/process/getNodesByTemplateId` | 流程模版节点 | `admin_required` | `COMPLEX` | `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` | [✨ LLM](docs/0d6bc862c88c54e0.md) |
| `POST` | `/admin/declaration/process/finish` | 秘书处结束流程（淘汰） | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_expert_review_round` ... | [✨ LLM](docs/d1bb398e1912659c.md) |

## AdminDeclareCompanySummaryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/companySummary/page` | 单位审核汇总表看板列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/10267e9b3e386407.md) |
| `GET` | `/admin/declaration/companySummary/template` | 取单位审核节点的汇总表模版 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` | [✨ LLM](docs/bfa3473240b039c7.md) |
| `POST` | `/admin/declaration/companySummary/template` | 保存（新增或替换）单位审核节点的汇总表模版 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/5730f087c836ff69.md) |
| `DELETE` | `/admin/declaration/companySummary/template` | 删除单位审核节点的汇总表模版 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/82933e9deb7da9ae.md) |
| `POST` | `/admin/declaration/companySummary/template/delete` | 删除单位审核节点的汇总表模版（POST 兼容写法） | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/55a89f403de4dae9.md) |
| `POST` | `/admin/declaration/companySummary/batchDownload` | 批量下载已提交的盖章汇总表（提交导出任务，完成后到导出列表下载） | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/3bf7c0d1a807726a.md) |

## AdminExpertGroupController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/expert/expertGroups` | 专家组列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/28626206b728b801.md) |
| `POST` | `/admin/declaration/expert/addGroup` | 添加组 | `admin_required` | `BRANCHED` | `xhy_project_expert_group` | [✨ LLM](docs/54d649876314287d.md) |
| `POST` | `/admin/declaration/expert/updateGroupName` | 修改组名 | `admin_required` | `BRANCHED` | `xhy_project_expert_group` | [✨ LLM](docs/569877dd9db9c7b0.md) |
| `POST` | `/admin/declaration/expert/deleteGroup` | 删除组 | `admin_required` | `COMPLEX` | `xhy_project_expert_group`, `xhy_project_expert_group_record`, `xhy_project_expert_group_user` | [✨ LLM](docs/f145022b7af43d21.md) |
| `POST` | `/admin/declaration/expert/addExpert` | 往组内添加专家 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/bb1710bc6035d573.md) |
| `POST` | `/admin/declaration/expert/removeExpert` | 移除组内专家 | `admin_required` | `COMPLEX` | `xhy_project_expert_group_user` | [✨ LLM](docs/a1a220d28d6722b0.md) |
| `GET` | `/admin/declaration/expert/markLeader` | 设置/取消组长 | `admin_required` | `BRANCHED` | `xhy_project_expert_group_user` | [✨ LLM](docs/93c5e7d6b4e6db8a.md) |
| `GET` | `/admin/declaration/expert/existExpertTeams` | 获取专家工作组已有的评审小组 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/69e1520a3a7004e5.md) |
| `POST` | `/admin/declaration/expert/saveTeam` | 保存评审小组 | `admin_required` | `BRANCHED` | `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/41cbc011dbd8f12f.md) |
| `POST` | `/admin/declaration/expert/delTeam` | 删除评审小组 | `admin_required` | `BRANCHED` | `xhy_expert_review_round`, `xhy_project_node_vote` | [✨ LLM](docs/b8649372949935e9.md) |
| `POST` | `/admin/declaration/expert/assignGroup` | 分配工作组 | `admin_required` | `COMPLEX` | `xhy_project_expert_group`, `xhy_project_expert_group_record`, `xhy_project_expert_group_user` | [✨ LLM](docs/28539f2a93720fa3.md) |
| `GET` | `/admin/declaration/expert/getDeclareRecords` | 获取工作组专家打分情况 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/e9e42a4a58972ebf.md) |
| `GET` | `/admin/declaration/expert/getDeclareRecordsForAssign` | 获取分配给专家组的申报记录 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declare_record` ... | [✨ LLM](docs/23718a443fafa4e3.md) |
| `POST` | `/admin/declaration/expert/rollbackSubmission` | 退回专家重新评审 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/90050ce647295fa1.md) |
| `POST` | `/admin/declaration/expert/finishExpertComment` | 结束专家评审 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/ca402784d324b2c5.md) |
| `GET` | `/admin/declaration/expert/getRoundsByRecordId` | 获取申报记录的所有评审轮次（含专家提交详情、组员信息） | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission` | [✨ LLM](docs/387ec71a0368854d.md) |
| `GET` | `/admin/declaration/expert/commentResult` | 评审结果 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/4356931b4555cf52.md) |
| `GET` | `/admin/declaration/expert/expertStat` | 专家评审工作汇总 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/3a4d4bcba0165bb3.md) |
| `GET` | `/admin/declaration/expert/expertStatDetail` | 专家评审工作汇总 专家详情 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` | [✨ LLM](docs/d0729f0607458762.md) |
| `GET` | `/admin/declaration/expert/isAssignedGroup` | 判断某一项目申报是否分配了工作组（用于区分不使用工作组的情况） | `admin_required` | `SIMPLE_CRUD` | `xhy_project_expert_group_record` | [✨ LLM](docs/5bbade31d9decc6d.md) |
| `GET` | `/admin/declaration/expert/expertStatExport` | 专家评审工作汇总导出 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/d3fbeefa0ad9f152.md) |
| `GET` | `/admin/declaration/expert/expertScoreExport` | 专家评分导出 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/3011bb3920e5b39a.md) |
| `POST` | `/admin/declaration/expert/assignRoundGroup` | 分配专家 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declare_record` ... | [✨ LLM](docs/ba13df18f968dd16.md) |
| `POST` | `/admin/declaration/expert/list` | 专家库列表，增强原接口，标识出已分配的专家 | `admin_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/ff6becc0fbb0447c.md) |
| `GET` | `/admin/declaration/expert/scoreAnswerList` | 获取评分结果 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission` | [✨ LLM](docs/6d7415d1852769d0.md) |
| `GET` | `/admin/declaration/expert/randomAssignExperts` | 自动随机分配专家 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_group_user` | [✨ LLM](docs/e6200714891a9943.md) |
| `POST` | `/admin/declaration/expert/expertReview/updateRoundResult` | 更新专家会审轮次评审结果（不关闭轮次） | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_expert_review_round` ... | [✨ LLM](docs/721e1f2166931a8a.md) |
| `POST` | `/admin/declaration/expert/batchAdjustScore` | 批量调整专家会审修正分 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/d0e56b2296e03777.md) |
| `POST` | `/admin/declaration/expert/batchFinishExpertSign` | 批量结束专家会审（通过/淘汰） | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/ff29bc5582c30e4a.md) |
| `GET` | `/admin/declaration/expert/expertSignVote/page` | 专家会审投票评选列表（含投票统计） | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/7ee7fab8fc559f07.md) |
| `POST` | `/admin/declaration/expert/expertSignVote/launch` | 发起/重新发起专家会审投票表决（投票人自动取专家组全体专家） | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/e19f26c0a851b54d.md) |
| `GET` | `/admin/declaration/expert/expertSignVote/export` | 导出专家会审投票评审结果（按专家展示投票明细） | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/ac0bfdef34e9bda6.md) |

## AdminExpertScoreCategoryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/expert/score/category/add` | 新增专家评审打分类别 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/a26206d6bdffa906.md) |
| `POST` | `/admin/declaration/expert/score/category/update` | 更新专家评审打分类别 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/ef19d5e9edc8c15d.md) |
| `POST` | `/admin/declaration/expert/score/category/delete` | 删除专家评审打分类别 | `admin_required` | `COMPLEX` | `xhy_project_expert_score_category` | [✨ LLM](docs/124240363c398372.md) |
| `GET` | `/admin/declaration/expert/score/category/list` | 申报专家评审类别列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/db5d4919a743a84e.md) |
| `GET` | `/admin/declaration/expert/score/category/allCategory` | 申报专家评审类别列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/f6640880b04890fd.md) |
| `POST` | `/admin/declaration/expert/score/category/move` | 模块排序 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/c6d7873371b05be3.md) |

## AdminFinalCommentVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/finalVote/page` | 终评筛选下的列表 +（若有）每项表决票数 | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/b58189bc1a8356ec.md) |
| `POST` | `/admin/declaration/finalComment/page` | 终评筛选下的列表 +（若有）每项表决票数 | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/d6945e72db1765b9.md) |
| `POST` | `/admin/declaration/finalVote/launch` | 发起终评议事表决（每次独立创建新分组，返回新创建的 voteGroupId） | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/f0d42f90cdb2c447.md) |
| `POST` | `/admin/declaration/finalComment/launch` | 发起终评议事表决（每次独立创建新分组，返回新创建的 voteGroupId） | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/bf576c7f34e9cf17.md) |
| `POST` | `/admin/declaration/finalVote/export` | 导出投票评审结果 | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/902347c592e71de8.md) |
| `POST` | `/admin/declaration/finalComment/export` | 导出投票评审结果 | `admin_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/6318d5d49dcdaa16.md) |
| `GET` | `/admin/declaration/finalVote/finishFinalComment` | 管理员批量通过特殊节点 | `admin_required` | `COMPLEX` | `xhy_comment_history`, `xhy_comment_record_relation`, `xhy_expert_review_round` ... | [✨ LLM](docs/fc8ec939dfef5be1.md) |
| `GET` | `/admin/declaration/finalComment/finishFinalComment` | 管理员批量通过特殊节点 | `admin_required` | `COMPLEX` | `xhy_comment_history`, `xhy_comment_record_relation`, `xhy_expert_review_round` ... | [✨ LLM](docs/f8d934244e7e5b51.md) |
| `GET` | `/admin/declaration/finalVote/historyList` | 查询申报+节点下所有表决历史 | `admin_required` | `COMPLEX` | `xhy_project_node_vote` | [✨ LLM](docs/c847cf9baf8c5351.md) |
| `GET` | `/admin/declaration/finalComment/historyList` | 查询申报+节点下所有表决历史 | `admin_required` | `COMPLEX` | `xhy_project_node_vote` | [✨ LLM](docs/339166bd923fa5eb.md) |
| `POST` | `/admin/declaration/finalVote/deleteHistory` | 删除表决历史（级联删除表决模块数据） | `admin_required` | `BRANCHED` | `xhy_declare_vote_record_ref`, `xhy_project_node_vote` | [✨ LLM](docs/d7b26a92464a1588.md) |
| `POST` | `/admin/declaration/finalComment/deleteHistory` | 删除表决历史（级联删除表决模块数据） | `admin_required` | `BRANCHED` | `xhy_declare_vote_record_ref`, `xhy_project_node_vote` | [✨ LLM](docs/e4796afdaf7770df.md) |
| `POST` | `/admin/declaration/finalVote/batchProcess` | 综合评审批量通过或淘汰 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/ce46a09658f11fe9.md) |
| `POST` | `/admin/declaration/finalComment/batchProcess` | 综合评审批量通过或淘汰 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/123c06a432e7a616.md) |

## AdminProjectDeclarationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/data` | 项目申报统计数据 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/be71b6ca35b131d7.md) |
| `GET` | `/admin/declaration/draftRecordList` | 申报草稿列表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/2fc6d90540c39107.md) |
| `GET` | `/admin/declaration/fields` | 可统计的字段 | `admin_required` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/84ba7f9677c26d9a.md) |
| `GET` | `/admin/declaration/fieldStat` | 字段统计结果 | `admin_required` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/c2b9e044ee0dd918.md) |
| `GET` | `/admin/declaration/processLogs` | 最新动态 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/1915f7f075363697.md) |
| `GET` | `/admin/declaration/list` | 项目申报列表 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/7dcdab9c17264ee0.md) |
| `GET` | `/admin/declaration/getDeclareByTitle` | 根据标题搜索项目申报列表 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/c87fc84b333f2397.md) |
| `GET` | `/admin/declaration/detail` | 项目申报详情 | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/c66bc9c8e6b0c758.md) |
| `POST` | `/admin/declaration/create` | 创建项目申报 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_result_type`, `xhy_project_declaration_type` ... | [✨ LLM](docs/49a5032cf68e33dd.md) |
| `POST` | `/admin/declaration/update` | 编辑/删除/上下线项目申报 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/dcf38cdaa0e2cecd.md) |
| `POST` | `/admin/declaration/copy` | 复制项目申报 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/dfaedfaa77a39032.md) |
| `POST` | `/admin/declaration/commit` | 秘书处修改申报信息 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/696bd267b328780a.md) |
| `POST` | `/admin/declaration/commitDraft` | 保存申报草稿 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/599f4448c0adf553.md) |
| `POST` | `/admin/declaration/updateSingleFieldAns` | 秘书处修改单个表单字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_project_declaration`, `xhy_project_declare_record` ... | [✨ LLM](docs/7cf739b26bd8bcd8.md) |
| `POST` | `/admin/declaration/recordList` | 申报记录 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/e0d2bd9ff83fb1e7.md) |
| `POST` | `/admin/declaration/simpleRecordList` | 获取简易的申报记录 不包含表单流程等 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/acbb6debff02d262.md) |
| `GET` | `/admin/declaration/recordDetail` | 申报详情 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/4a68e88a60e20c5a.md) |
| `POST` | `/admin/declaration/genRecordNo` | 按规则生成申报编号 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/853c53d028a9386b.md) |
| `GET` | `/admin/declaration/certFillInfo` | 项目申报发证预填信息 | `admin_required` | `COMPLEX` | `xhy_project_declaration_result_type`, `xhy_project_declare_record` | [✨ LLM](docs/e1463c8ee2d07911.md) |
| `POST` | `/admin/declaration/deleteRecord` | 删除申报记录 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record`, `xhy_project_declare_record_company` ... | [✨ LLM](docs/9cff2a9c04d484a7.md) |
| `POST` | `/admin/declaration/setRefRecord` | 设置关联申报记录 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/69af7a46e2e7a2ef.md) |
| `POST` | `/admin/declaration/clearRefRecord` | 取消关联申报记录 | `admin_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/3569541a410d8f95.md) |
| `POST` | `/admin/declaration/materialVerify` | 申报材料审核 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/e22e9e13dfb21191.md) |
| `GET` | `/admin/declaration/getApplyDocByDeclarationRecordId` | 通过申报记录id生成申报表 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/d9968f268ef39287.md) |
| `GET` | `/admin/declaration/getExpertReviewApplyDoc` | 导出专家评审申报表 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/273d6431adeab576.md) |
| `POST` | `/admin/declaration/batchGetExpertReviewApplyDoc` | 批量导出专家评审申报表 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/0402bb60ca1621b9.md) |
| `POST` | `/admin/declaration/exportRecordFormAnswer` | 导出申报表单答案 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/da0060e7d2e5450a.md) |
| `GET` | `/admin/declaration/expertAcceptanceList` | 专家评审需知提交记录 | `admin_required` | `BRANCHED` | `xhy_project_expert_acceptance`, `xhy_project_expert_group_user` | [✨ LLM](docs/222a2e9506a296a2.md) |
| `POST` | `/admin/declaration/expertCommentExport` | 导出申报记录 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/6f3c9f2a9a563550.md) |
| `GET` | `/admin/declaration/attachmentFields` | 项目申报附件字段 | `admin_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/88432adf87c9c6c6.md) |
| `POST` | `/admin/declaration/attachmentExport` | 导出项目申报附件 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/f8628eea5747ff55.md) |
| `POST` | `/admin/declaration/exportDeclareProcessRecords` | 导出项目申报审批记录 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/58ecb86de438791b.md) |
| `GET` | `/admin/declaration/getDeclareId` | 根据recordId查询declareId | `admin_required` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/6bc55dfce81f6b5b.md) |
| `POST` | `/admin/declaration/noticeExpertComment` | 通知专家评审 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission` | [✨ LLM](docs/d19ac1f000c02d8f.md) |
| `POST` | `/admin/declaration/setDeclareResult` | 设置评审结果 | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/5ff528a8a208916f.md) |
| `GET` | `/admin/declaration/getUploadApplyProcess` | 获取流程中的申报表数据 | `admin_required` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/7dfcda708f3096a8.md) |
| `GET` | `/admin/declaration/getInquiryProcess` | 获取流程中的问询节点数据 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/56361b69cd729c7b.md) |
| `GET` | `/admin/declaration/getCommentHistoryList` | 获取评审历史记录列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_comment_history` | [✨ LLM](docs/79e2e9361ca7fee9.md) |
| `POST` | `/admin/declaration/getHistoryRelationList` | 获取评审历史关联的申报记录 | `admin_required` | `COMPLEX` | `xhy_comment_history`, `xhy_comment_record_relation`, `xhy_expert_review_round` ... | [✨ LLM](docs/349e0a32132f0f53.md) |
| `POST` | `/admin/declaration/updateCommentHistory` | 更新评审历史记录 | `admin_required` | `COMPLEX` | `xhy_comment_history` | [✨ LLM](docs/10644382b24f1cb9.md) |
| `POST` | `/admin/declaration/sendResultMessage` | 发送申报记录结果通知给申请人 | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/f0790a26d3f1d8e3.md) |

## AdminProjectDeclareAuditRoleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/auditRole/list` | 评审角色权限列表 | `admin_required` | `COMPLEX` | `xhy_project_declare_audit_role` | [✨ LLM](docs/0495db43345b34b2.md) |
| `POST` | `/admin/declaration/auditRole/save` | 保存评审角色权限 | `admin_required` | `COMPLEX` | `xhy_project_declare_audit_role` | [✨ LLM](docs/758bb03f8db5b97c.md) |

## AdminProjectElectionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/projectElection/preview` |  | `admin_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/ac4c35d9195e12c0.md) |
| `POST` | `/admin/declaration/projectElection/launch` |  | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_expert_review_submission` ... | [✨ LLM](docs/6014afeccb256995.md) |
| `POST` | `/admin/declaration/projectElection/page` |  | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/22738f8be8c42e3b.md) |
| `GET` | `/admin/declaration/projectElection/resultPage` |  | `admin_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/4f55be167601070d.md) |
| `GET` | `/admin/declaration/projectElection/historyList` |  | `admin_required` | `COMPLEX` | `xhy_project_node_vote` | [✨ LLM](docs/17f889624d56df55.md) |
| `GET` | `/admin/declaration/projectElection/voters` |  | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/765a1a8b7bcfe98c.md) |
| `GET` | `/admin/declaration/projectElection/voterDetail` |  | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/5890b7e22592be47.md) |

## AdminProjectResultTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/resultType/list` | 评选结果类型列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/c62c2431fe6ef9b5.md) |
| `POST` | `/admin/declaration/resultType/addType` | 增加评选结果类型 | `admin_required` | `BRANCHED` | `xhy_project_declaration_result_type` | [✨ LLM](docs/0a7a835c32a5f360.md) |
| `POST` | `/admin/declaration/resultType/update` | 更新评选结果类型 | `admin_required` | `BRANCHED` | `xhy_project_declaration_result_type` | [✨ LLM](docs/8a99e5155a4bddc6.md) |
| `POST` | `/admin/declaration/resultType/delete` | 删除评选结果类型 | `admin_required` | `BRANCHED` | `xhy_project_declaration_result_type` | [✨ LLM](docs/9f362bd53cdc1c14.md) |

## AdminProjectTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/projectType/projectTypes` | 获取申报类型列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/805ec84012f0e368.md) |
| `POST` | `/admin/declaration/projectType/addType` | 新增申报类型 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/5a964bb863430533.md) |
| `POST` | `/admin/declaration/projectType/update` | 更新申报类型 | `admin_required` | `BRANCHED` | `xhy_project_declaration_type` | [✨ LLM](docs/9cec1f6a7fd51480.md) |
| `POST` | `/admin/declaration/projectType/delete` | 删除申报类型 | `admin_required` | `COMPLEX` | `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/aad891031912b1d9.md) |
| `GET` | `/admin/declaration/projectType/getFormId` | 获取当前流程节点对应的申报类型专家评审表单ID | `admin_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_process_form` | [✨ LLM](docs/5c32d8b1b7a1fa61.md) |
| `POST` | `/admin/declaration/projectType/formEnable` | 开启申报类型专属评审表单 | `admin_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_process_form` | [✨ LLM](docs/e38e17a3021affee.md) |
| `POST` | `/admin/declaration/projectType/formDisable` | 关闭申报类型专属评审表单 | `admin_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_process_form` | [✨ LLM](docs/92e447d897eefe4f.md) |
| `POST` | `/admin/declaration/projectType/changeType` | 修改申报记录的申报类型 | `admin_required` | `BRANCHED` | `xhy_project_declaration_type`, `xhy_project_declare_record` | [✨ LLM](docs/fa899017736b9d55.md) |

## AdminVoteRosterController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/declaration/voteRoster/info` | 本次投票名单：应投/已投/未投 + 人员状态 | `admin_required` | `COMPLEX` | `xhy_project_node_vote` | [✨ LLM](docs/ac7f48e28e4518de.md) |
| `POST` | `/admin/declaration/voteRoster/adjust` | 调整本次投票名单：补充 / 移出未投 / 替换 | `admin_required` | `COMPLEX` | `xhy_project_node_vote` | [✨ LLM](docs/411f917e6f9bf4bb.md) |

## MmsDeclarationDocTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/declaration/docTemplate/list` | 项目申报导出模板列表 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/265e10526a8c6007.md) |

## MmsDeclarationFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/form/nodeContext` | 获取当前审核节点表单能力 | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/33feb85b590377b6.md) |
| `POST` | `/mms/declaration/form/nodeTemplate` | 合并当前节点答案和已保存申报答案下载模板 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/262e9d611b79d7d7.md) |
| `GET` | `/mms/declaration/form/processDocuments` | 查看已上传的流程文档 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declare_record` | [✨ LLM](docs/ed86cba73fc6ab75.md) |
| `POST` | `/mms/declaration/form/pageWithAnswer` | 获取表单结构及答案 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/36d0fa5b0e8e1a45.md) |

## MmsDeclareCompanySummaryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/companySummary/config` | 取本单位在各单位审核环节的汇总表配置与提交状态 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` | [✨ LLM](docs/60c9fb38bb6ae494.md) |
| `GET` | `/mms/declaration/companySummary/download` | 按模版和当前数据生成汇总表并下载 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/804f76c3d1348146.md) |
| `POST` | `/mms/declaration/companySummary/submit` | 提交（覆盖）盖章汇总表 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_company_summary` | [✨ LLM](docs/fbd51970f6c8c2eb.md) |

## MmsExpertGroupController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/expertGroup/isLeader` | 是否是专家组组长 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_project_expert_group_user` | [✨ LLM](docs/b275a3268c7d145f.md) |
| `GET` | `/mms/declaration/expertGroup/data` | 项目申报专家组组长评审管理面板数据 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_expert_group_record` ... | [✨ LLM](docs/cf8ca4bb396d1721.md) |
| `GET` | `/mms/declaration/expertGroup/getDeclareRecords` | 获取分配给专家组的申报记录 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/323c6bfff373d813.md) |
| `GET` | `/mms/declaration/expertGroup/myGroups` | 当前专家在该申报下的工作组 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/aebbce3e48a7a407.md) |
| `GET` | `/mms/declaration/expertGroup/getDeclareRecordsForAssign` | 获取分配给专家组的申报记录 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declare_record` ... | [✨ LLM](docs/9c60702ed91e4142.md) |
| `GET` | `/mms/declaration/expertGroup/getGroupExperts` | 获取组内专家 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_group`, `xhy_project_expert_group_user` | [✨ LLM](docs/67317baf4412a722.md) |
| `POST` | `/mms/declaration/expertGroup/assignRoundGroup` | 分配专家 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declare_record` ... | [✨ LLM](docs/b4331b6568cb76d1.md) |
| `POST` | `/mms/declaration/expertGroup/finishExpertComment` | 结束专家评审 | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/c3b935bb9c983c67.md) |
| `POST` | `/mms/declaration/expertGroup/finishExpertSign` | 结束专家会审 | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/be5cc7f341c28fae.md) |
| `POST` | `/mms/declaration/expertGroup/endReviewShelve` | 会审搁置申报 | `bearer_token_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_expert_review_round` ... | [✨ LLM](docs/80c2bf7a70b56314.md) |
| `GET` | `/mms/declaration/expertGroup/commentResult` | 评审结果 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/7ba78399b2b87403.md) |
| `GET` | `/mms/declaration/expertGroup/scoreCategory` | 申报专家评审类别列表 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_score_category`, `xhy_project_process_form` | [✨ LLM](docs/40d6f1a5200d2f28.md) |

## MmsExpertReviewController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/expert/records` | 专家评审列表 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/49309e9d63525e44.md) |
| `GET` | `/mms/declaration/expert/exportRecords` | 导出专家评审列表 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/1466b3ca97fffcba.md) |
| `GET` | `/mms/declaration/expert/detail` | 专家评审详情（含申报记录、轮次状态、评审表单） | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/fc3304aa3bfa2efa.md) |
| `POST` | `/mms/declaration/expert/submit` | 提交专家评审 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/b18dbd712a24efe7.md) |
| `POST` | `/mms/declaration/expert/batchSubmit` | 批量提交专家评审 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/75691eca8925f5ff.md) |
| `POST` | `/mms/declaration/expert/rollbackSubmission` | 退回专家重新评审 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/e7d4404dc36b29dd.md) |
| `GET` | `/mms/declaration/expert/exportApplyDoc` | 导出专家评审申报表 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/85a1d7f05484d7e4.md) |
| `GET` | `/mms/declaration/expert/getLastCommentRound` | 获取上轮专家评审轮次 | `bearer_token_required` | `BRANCHED` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/0bfa71ae1e874513.md) |
| `POST` | `/mms/declaration/expert/batchAdjustScore` | 批量调整专家会审修正分 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/01368318faa59430.md) |
| `POST` | `/mms/declaration/expert/expertReview/updateRoundResult` | 更新专家会审轮次评审结果（不关闭轮次） | `bearer_token_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_expert_review_round` ... | [✨ LLM](docs/de2e9000ce7dffa3.md) |
| `GET` | `/mms/declaration/expert/scoreCategories` | 获取专家评审评分模块列表 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declare_record` ... | [✨ LLM](docs/44f47318003c49cb.md) |

## MmsProjectDecController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/dashboard` | 首页待办 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` | [✨ LLM](docs/07df6e6275727e8f.md) |
| `GET` | `/mms/declaration/list` | 项目申报列表 | `bearer_token_required` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/a36c790e9b912544.md) |
| `GET` | `/mms/declaration/detail` | 项目申报详情 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/978856d54b065d28.md) |
| `GET` | `/mms/declaration/auditRole/list` | 评审角色权限列表 | `bearer_token_required` | `COMPLEX` | `xhy_project_declare_audit_role` | [✨ LLM](docs/0493f98d1fb475e9.md) |
| `GET` | `/mms/declaration/recordList` | mms查看用户的某个项目申报的申报记录 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/8a3e5b9ab95dc9db.md) |
| `POST` | `/mms/declaration/exportDeclareRecords` | MMS 申报记录异步导出 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/490f1eb71c67e119.md) |
| `GET` | `/mms/declaration/recordDetail` | mms用户查看申报记录 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/b143775c05d14950.md) |
| `POST` | `/mms/declaration/revoke` | 撤回申报信息 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/314beeeaca4520fa.md) |
| `GET` | `/mms/declaration/getApplyDocByRecordId` | 获取申请表 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_doc_template`, `xhy_project_declaration_doc_template_node` ... | [✨ LLM](docs/a9b53b08b482ec4a.md) |
| `GET` | `/mms/declaration/getVoteRecordDetailInfo` | 按表决事项获取对应申报记录详情信息（终评议事表决） | `bearer_token_required` | `BRANCHED` | `xhy_declare_vote_record_ref` | [✨ LLM](docs/42d9afef809a2916.md) |
| `GET` | `/mms/declaration/finalVote/pageByGroup` | 议事表决：按表决分组获取申报记录评审结果 | `bearer_token_required` | `COMPLEX` | `xhy_declare_vote_record_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/394247e36dd6e65c.md) |
| `POST` | `/mms/declaration/getApplyDoc` | 获取填充后的申请表 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_declaration_doc_template` | [✨ LLM](docs/a113236765b8d079.md) |
| `POST` | `/mms/declaration/checkRepeatSubmit` | 校验能否多次提交 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/441bd002da7a3828.md) |
| `POST` | `/mms/declaration/copyRecord` | 复制提交记录 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/d0aa9ab879f60f70.md) |
| `POST` | `/mms/declaration/commit` | 提交申报信息 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/ace8ff68a83518a4.md) |
| `POST` | `/mms/declaration/commitDraft` | 提交申报信息草稿 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/02e3ed1cc65fe997.md) |
| `GET` | `/mms/declaration/getDeclareId` | 根据recordId查询declareId | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_project_declare_record` | [✨ LLM](docs/b0daacfdb6f65a1c.md) |
| `GET` | `/mms/declaration/companyAuditDeclares` | 单位审核列表，reviewStatus 不传表示待审+已审全部 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/b26d620db30636ef.md) |
| `POST` | `/mms/declaration/exportCompanyAuditDeclares` | 导出单位审核列表表单信息，含申报表附件（异步任务） | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/47d17fe33a278d69.md) |
| `GET` | `/mms/declaration/expertAcceptance` | 获取专家需知formId，如果返回0说明无需填写 | `bearer_token_required` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_expert_acceptance` | [✨ LLM](docs/b3f3e28baee3b70b.md) |
| `POST` | `/mms/declaration/expertAcceptanceCommit` | 提交专家需知表单 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_expert_acceptance` | [✨ LLM](docs/e30bbd383d469ac8.md) |
| `POST` | `/mms/declaration/deleteDraft` | 删除申报记录 | `bearer_token_required` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/7c85f218dfc6915b.md) |
| `GET` | `/mms/declaration/checkDeclarerDistinct` | 校验申报人员是否重复（手机号/身份证） | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/9fe5021f70825b0a.md) |
| `GET` | `/mms/declaration/getUploadApplyProcess` | 获取流程中的申报表数据 | `bearer_token_required` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declare_record` | [✨ LLM](docs/c2d4fc0d59c8f3ab.md) |
| `GET` | `/mms/declaration/getInquiryProcess` | 获取流程中的问询节点数据 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/6c8ba7be959d3051.md) |
| `POST` | `/mms/declaration/setDeclareResult` | 设置评审结果 | `bearer_token_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/fabbb9116caad02c.md) |
| `POST` | `/mms/declaration/materialVerify` | 申报材料审核 | `bearer_token_required` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/2507c912277c7af4.md) |

## MmsProjectElectionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/projectElection/byExecutor` |  | `bearer_token_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/620731532a603008.md) |
| `GET` | `/mms/declaration/projectElection/byExecutor` |  | `bearer_token_required` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/d974e2c03f823e02.md) |
| `POST` | `/mms/projectElection/commit` |  | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/0b39e9fd0bb63c0b.md) |
| `POST` | `/mms/declaration/projectElection/commit` |  | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/e226c5c39d5f738c.md) |

## MmsProjectResultTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/resultType/list` | 评选结果类型列表 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/817bfdd70fd0e90e.md) |

## MmsProjectTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/declaration/projectType/projectTypes` | 项目类型列表 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_project_declare_record` | [✨ LLM](docs/8d0adb81b6c8ded6.md) |

## PcProjectDeclarationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/declaration/searchDeclare` | 项目申报查询 type: 申报主体类型  1 单位 2 个人 | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/a6cc13f99e866066.md) |

## ServerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/declaration/server/bindingForm` |  | `public_ignore_path` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/f1e3778e3edf2da5.md) |
| `POST` | `/admin/declaration/server/bindingExpertCommonForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_project_declaration` | [✨ LLM](docs/76c255cfcc1c6260.md) |
| `GET` | `/admin/declaration/server/getNeedTrimMin` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/3cd82d109aff7080.md) |
| `GET` | `/admin/declaration/server/getExpertGroupByProcessId` |  | `public_ignore_path` | `COMPLEX` | `xhy_project_declare_record`, `xhy_project_expert_group`, `xhy_project_expert_group_record` | [✨ LLM](docs/528a191a2be7911a.md) |
| `POST` | `/admin/declaration/server/getExpertGroupByProcessIds` |  | `public_ignore_path` | `COMPLEX` | `xhy_project_declare_record`, `xhy_project_expert_group`, `xhy_project_expert_group_record` | [✨ LLM](docs/f190d65fc7c17fd6.md) |
| `POST` | `/admin/declaration/server/getExpertGroupByProcessIdsByPost` |  | `public_ignore_path` | `COMPLEX` | `xhy_project_declare_record`, `xhy_project_expert_group`, `xhy_project_expert_group_record` | [✨ LLM](docs/ed24824a2878ac82.md) |
| `POST` | `/admin/declaration/server/allocateDefaultGroup` | 尝试分配默认工作组 | `public_ignore_path` | `COMPLEX` | `xhy_project_declare_record`, `xhy_project_expert_group`, `xhy_project_expert_group_record` | [✨ LLM](docs/8b8c91c7872cff98.md) |
| `POST` | `/admin/declaration/server/modifyRecordStatus` | 修改申报记录的评审状态 | `public_ignore_path` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/a615a54efb5dbf89.md) |
| `GET` | `/admin/declaration/server/getApplySubject` | 获取申请主题 | `public_ignore_path` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/d66c872eeddc15c4.md) |
| `GET` | `/admin/declaration/server/getDeclareByIds` | 根据id批量获取申报标题 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration` | [✨ LLM](docs/050d9ba2a31be283.md) |
| `GET` | `/admin/declaration/server/searchApplySubject` | 按关键词搜索申报流程 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/4ccaa2950d715d5c.md) |
| `GET` | `/admin/declaration/server/certFillInfo` | 项目申报发证预填信息 | `public_ignore_path` | `COMPLEX` | `xhy_project_declaration_result_type`, `xhy_project_declare_record` | [✨ LLM](docs/2776657bbd216069.md) |
| `GET` | `/admin/declaration/server/recordDetail` | 申报详情 | `public_ignore_path` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/c6dc01a226dab49e.md) |
| `POST` | `/admin/declaration/server/getRecordInfo` | 获取record信息 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration` | [✨ LLM](docs/e56cc6632325ab9d.md) |
| `POST` | `/admin/declaration/server/getDeclareResultDisplayNamesByRecordIds` | 按申报记录批量取评审结果展示名（表决列表等） | `public_ignore_path` | `BRANCHED` | `xhy_project_declaration_result_log`, `xhy_project_declaration_result_type`, `xhy_project_declare_record` | [✨ LLM](docs/18b85f8f3f046361.md) |
| `GET` | `/admin/declaration/server/getRecordById` | 获取record信息 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/c34ca298e89c7df7.md) |
| `POST` | `/admin/declaration/server/updatePay` | 修改支付信息 | `public_ignore_path` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/43e5a4a36ab3ef31.md) |
| `GET` | `/admin/declaration/server/getDeclareFormId` |  | `public_ignore_path` | `BRANCHED` | `xhy_project_declaration` | [✨ LLM](docs/8a1a95edbd5e7708.md) |
| `GET` | `/admin/declaration/server/countByManageDept` | 统计归属指定管理部门的项目申报条数 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declaration` | [✨ LLM](docs/a2faee2d536963f0.md) |
| `POST` | `/admin/declaration/server/setDeclareResultByProcessId` | 根据流程id设置全局评审结果 | `public_ignore_path` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_project_declaration_result_type` ... | [✨ LLM](docs/28685e0fc3e74688.md) |
| `POST` | `/admin/declaration/server/bindRecordMcId` | 申报记录绑定已颁发证书 mcId | `public_ignore_path` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/ba83cc897e4d75e6.md) |
| `POST` | `/admin/declaration/server/clearRecordMcId` | 按 mcId 清空申报记录证书绑定 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_project_declare_record` | [✨ LLM](docs/48ceb9a08c65d92f.md) |
| `POST` | `/admin/declaration/server/getResultTypeByProcessIds` | 根据流程id获取评审结果 | `public_ignore_path` | `COMPLEX` | `xhy_project_declaration_result_log`, `xhy_project_declaration_result_type`, `xhy_project_declare_record` | [✨ LLM](docs/5f965ebc747a2683.md) |
| `GET` | `/admin/declaration/server/getNeedTrimMinByShId` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/80f252f0ec05a39a.md) |
| `POST` | `/admin/declaration/server/expertReviewMigration/applyRound` | 专家评审迁移单轮次写入 | `public_ignore_path` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission` | [✨ LLM](docs/1efbf54e3659817e.md) |
| `GET` | `/admin/declaration/server/expertReview/hasSubmitted` | 专家是否已在该节点提交 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_expert_review_round`, `xhy_expert_review_submission` | [✨ LLM](docs/7ec1c9a5e6ebef13.md) |
| `POST` | `/admin/declaration/server/expertReview/openRound` | 打开专家评审轮次 | `public_ignore_path` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/89924f0d60d5211e.md) |
| `POST` | `/admin/declaration/server/expertReview/closeRound` | 结束专家评审轮次 | `public_ignore_path` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_declare_vote_record_ref`, `xhy_expert_review_round` ... | [✨ LLM](docs/3d335450fc4d5a1a.md) |

## WxDeclarationFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/declaration/form/nodeContext` | 获取当前审核节点表单能力 | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/e020a113e56e25e8.md) |
| `POST` | `/mina/wx/declaration/form/nodeTemplate` | 合并当前节点答案和已保存申报答案下载模板 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/a9c2da783135c712.md) |
| `POST` | `/mina/wx/declaration/form/pageWithAnswer` | 获取表单结构及答案 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_project_declaration_type`, `xhy_project_declaration_type_page` | [✨ LLM](docs/e301ded53ae02e56.md) |

## WxProjectDeclarationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/declaration/list` | 项目申报列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declare_record` | [✨ LLM](docs/3bec5ec1dd4ea735.md) |
| `GET` | `/mina/wx/declaration/detail` | 项目申报详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/7bf449f4f8af9c28.md) |
| `GET` | `/mina/wx/declaration/auditRole/list` | 评审角色权限列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declare_audit_role` | [✨ LLM](docs/67b1ea1a64308360.md) |
| `GET` | `/mina/wx/declaration/recordList` | wx查看用户的某个项目申报的申报记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/75a6440c4b5ba633.md) |
| `GET` | `/mina/wx/declaration/recordDetail` | wx用户查看申报记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/0e090ce7d4a6a686.md) |
| `GET` | `/mina/wx/declaration/getDeclareId` | 根据recordId查询declareId | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_project_declare_record` | [✨ LLM](docs/8fce682f07fec4e5.md) |
| `POST` | `/mina/wx/declaration/revoke` | 撤回申报信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declare_record` | [✨ LLM](docs/dc1dc5d325528b0a.md) |
| `POST` | `/mina/wx/declaration/commitDraft` | 提交申报信息草稿 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_project_declaration`, `xhy_project_declaration_type`, `xhy_project_declaration_type_page` ... | [✨ LLM](docs/ddd71eb22859585b.md) |
| `POST` | `/mina/wx/declaration/getApplyDoc` | 获取填充后的申请表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_project_declaration`, `xhy_project_declaration_doc_template` | [✨ LLM](docs/8b26d816a6dcb803.md) |
| `POST` | `/mina/wx/declaration/commit` | 提交申报信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_expert_review_round`, `xhy_project_declaration`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/085b6056b185c945.md) |
| `GET` | `/mina/wx/declaration/getExpertRecords` | 获取分配给该用户专家身份的项目申报记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_expert_review_round`, `xhy_expert_review_submission`, `xhy_project_declaration` ... | [✨ LLM](docs/d5abe49b57c88cc5.md) |
| `GET` | `/mina/wx/declaration/getExpertDeclares` | 获取分配给专家的项目申报 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/17521b0bf02614cf.md) |
| `POST` | `/mina/wx/declaration/deleteDraft` | 删除申报记录 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_project_declare_record` | [✨ LLM](docs/a1e99dd1b371e36c.md) |

## WxProjectElectionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/projectElection/byExecutor` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/ccf0f991eec3ce39.md) |
| `GET` | `/mina/wx/declaration/projectElection/byExecutor` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_declare_election_subject_ref`, `xhy_expert_review_round`, `xhy_project_declaration_result_log` ... | [✨ LLM](docs/3b77564890700fe9.md) |
| `POST` | `/mina/wx/projectElection/commit` |  | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/e0a99565b12c9524.md) |
| `POST` | `/mina/wx/declaration/projectElection/commit` |  | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/b0e1b441006857b3.md) |

## WxProjectTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/declaration/projectType/projectTypes` | 项目类型列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_project_declare_record` | [✨ LLM](docs/cf473dcecb3e5348.md) |
