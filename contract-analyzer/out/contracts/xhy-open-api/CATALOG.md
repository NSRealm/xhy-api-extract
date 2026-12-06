# xhy-open-api 接口契约与行为目录

- 路由总数：**54** 条（其中含 LLM 行为说明：**54** 条）

## AiArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/ai/article/categories` | 获取栏目列表 | `public_ignore_path` | `BRANCHED` | `xhy_admin` | [✨ LLM](docs/95ea9ea15a862440.md) |
| `GET` | `/open/ai/article/getArticleByOldHtmlId` | 根据原始文章ID，判断文章是否已经爬取过 | `public_ignore_path` | `BRANCHED` | `xhy_admin` | [✨ LLM](docs/4299a8e51501ae3a.md) |
| `POST` | `/open/ai/article/pushArticle` | 推送新闻 | `public_ignore_path` | `COMPLEX` | `xhy_admin` | [✨ LLM](docs/8f78088709f83922.md) |
| `POST` | `/open/ai/article/updateArticle` | 编辑新闻 | `public_ignore_path` | `COMPLEX` | `xhy_admin` | [✨ LLM](docs/edcb65b24f056f28.md) |

## AiFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/open/ai/form/addForm` | 添加表单，返回formId | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/27ebc26cf728b307.md) |
| `GET` | `/open/ai/form/getFormInfo` | 获取表单信息 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/3fce840f5370a77b.md) |
| `POST` | `/open/ai/form/updateField` | 修改单个字段 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/95351353be396dee.md) |

## AiMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/ai/member/search` | 查询会员（通过姓名或单位名称） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/0171eae9bc2e4954.md) |
| `GET` | `/open/ai/member/detail` | 获取会员详情 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/9456072a772617a5.md) |
| `POST` | `/open/ai/member/updateMember` | 修改会员 | `public_ignore_path` | `COMPLEX` | `<unknown>`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/cccb6f78b51d4b7d.md) |

## AiProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/ai/process/getMyTodo` | 获取我的待办 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/c4b20ca06a5b6e54.md) |
| `GET` | `/open/ai/process/processDetail` | 待办流程详情 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/adf4aaec74dc1069.md) |
| `POST` | `/open/ai/process/audit` | 处理待办 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/9054f765215c6ab9.md) |

## AiProjectDeclareController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/open/ai/declare/bindingForm` | 绑定项目申报表单（指定项目申报） | `public_ignore_path` | `BRANCHED` | `xhy_admin` | [✨ LLM](docs/c5079e26e21115a0.md) |
| `POST` | `/open/ai/declare/bindingExpertCommonForm` | 绑定专家评审表单（指定项目申报的指定评审节点） | `public_ignore_path` | `BRANCHED` | `xhy_admin` | [✨ LLM](docs/8cb59ebadf1a050d.md) |

## AiQuestionnaireController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/open/ai/questionnaire/addQuestionnaire` | 添加问卷调查 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/4c30842c5adf34d1.md) |
| `POST` | `/open/ai/questionnaire/addInfoCollect` | 添加信息收集 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/b7357e597e1c6697.md) |
| `POST` | `/open/ai/questionnaire/bindingForm` | 绑定表单（formId 须为本协会在 open/ai/form/addForm 创建的表单） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/47b17d8534df545c.md) |

## AiSkillExamController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/ai/skillExam/list` | 拉取职业技能认定批次列表（按创建时间倒序，title 支持模糊搜索） | `public_ignore_path` | `BRANCHED` | `xhy_admin`, `xhy_skill_exam`, `xhy_skill_examiner` | [✨ LLM](docs/a03c532750b7ed82.md) |
| `POST` | `/open/ai/skillExam/bindingForm` | 绑定打分表单到指定认定批次（formId 为 addForm 返回的 useTo=3 打分表单 id） | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_admin`, `xhy_form` ... | [✨ LLM](docs/a8860797ca39685f.md) |

## AiStatController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/ai/stat/memberData` | 会员数据（分页明细：关键 id + 全部表单答案，敏感字段脱敏） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/76cf9081accd6dc8.md) |
| `GET` | `/open/ai/stat/feeData` | 会费数据（分页明细：已生效缴费记录原始字段） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_membership_payment` | [✨ LLM](docs/9ea116a75a4c8e60.md) |
| `GET` | `/open/ai/stat/dataVersion` | 数据版本（供 agent 客户端缓存校验，无数据返回） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/bf9c18570daa2422.md) |
| `GET` | `/open/ai/stat/memberYearStat` | 年度会员快照数据（zp_stat_member_fee 原始行） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/b3030c4fd1a857b1.md) |

## AiVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/open/ai/vote/addVotes` | 按已确定的分组名称批量创建普通议事表决事项 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/236e0f011f07767e.md) |

## MinaActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/agent/activity/getActivityList` | 获取活动列表（返回 {list,total}：list 为 DB 层截取的候选，total 为命中总数） | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_user` | [✨ LLM](docs/d988ba1d57176a11.md) |
| `GET` | `/open/agent/activity/getMyRegistration` | 获取我的报名记录（title=活动名称关键词，服务端过滤） | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/290df78e23114418.md) |

## MinaAiAgentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/agent/aiAgent/config` | 获取租户/用户身份（shId/userId，供agent对话记录落库） | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/125104a37f02f040.md) |

## MinaCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/agent/cert/applicable` | 可在线申请的证书模板（人员证书 + 企业证书，按 shId 隔离） | `public_ignore_path` | `COMPLEX` | `xhy_cert_audit`, `xhy_form`, `xhy_process_template` ... | [✨ LLM](docs/395250942e996dbf.md) |
| `GET` | `/open/agent/cert/applies` | 我的证书申请进度（审核中/已退回，含当前节点与退回原因） | `public_ignore_path` | `COMPLEX` | `xhy_member_cert_change`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/62bcb94f4481e571.md) |

## MinaMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/agent/member/status` | 用户会籍状态 + 在任任职（scope=self 只查本人；scope=company 才做单位会籍判定） | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/33cfefc93beecc91.md) |
| `GET` | `/open/agent/member/cert` | 会员证书（取最新一张，其余只回数量） | `public_ignore_path` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/c33d8cf7a90da4cd.md) |
| `GET` | `/open/agent/member/certs` | 我的证书：人员证书 + 企业资质（与小程序「我的证书」口径一致，欠费时返回拦截标记） | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/d75c5093dbb22ffc.md) |
| `GET` | `/open/agent/member/applies` | 我的入会/任职申请进度（进行中优先；无进行中时回最近已完成最多 5 条） | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_apply` ... | [✨ LLM](docs/2bf42701041febcd.md) |
| `GET` | `/open/agent/member/changeApplyConfig` | 会员变更配置（单位变更流程/联系人直接编辑/是否有可维护单位） | `public_ignore_path` | `COMPLEX` | `xhy_global_config`, `xhy_global_process_config`, `xhy_member` ... | [✨ LLM](docs/1b9c0102317bed8b.md) |

## MinaOrderController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/agent/order/orderList` | 获取订单列表（title=缴费项目名称关键词，服务端过滤） | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_membership_payment`, `xhy_process_node` ... | [✨ LLM](docs/9a1685e94325dae2.md) |
| `GET` | `/open/agent/order/pendingProofList` | 对公转账待补凭证订单（title=缴费项目名称、startTime/endTime=时间范围，均可选） | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_membership_payment`, `xhy_process_node` ... | [✨ LLM](docs/e18312d26694cc6e.md) |

## OpenActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/activity/getUserInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/a884887aefd2c5c1.md) |
| `POST` | `/open/activity/certAward` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/3efb86fb4cff2c83.md) |
| `POST` | `/open/activity/checkTicket` |  | `public_ignore_path` | `COMPLEX` | `xhy_sign_up_user`, `zp_open_account` | [✨ LLM](docs/173b0241a87acdea.md) |
| `GET` | `/open/activity/getActivityDetail` | 根据活动id 获取活动详情 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `zp_open_account` | [✨ LLM](docs/1c3a41d3a96b77e5.md) |
| `GET` | `/open/activity/getActivitySignUpUsers` | 根据活动id和组别id 获取该活动的报名人员信息 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/48e8f0827244ca14.md) |
| `POST` | `/open/activity/saveActivityRoundInfo` | 存储活动对阵表信息 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_activity_round_info`, `xhy_activity_round_table` ... | [✨ LLM](docs/0c4d3b75c43edefe.md) |
| `POST` | `/open/activity/updateActivityRoundResult` | 回传每整轮的比赛结果 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_activity_round_info`, `xhy_activity_round_table` ... | [✨ LLM](docs/71866ebd2aecb461.md) |

## OpenArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/article/categories` | 获取栏目列表 | `public_ignore_path` | `BRANCHED` | `zp_open_account` | [✨ LLM](docs/735b2880f7a4ebf1.md) |
| `GET` | `/open/article/getArticleByOldHtmlId` | 根据原始文章ID，判断文章是否已经爬取过 | `public_ignore_path` | `BRANCHED` | `zp_open_account` | [✨ LLM](docs/328ccf5a077c425d.md) |
| `POST` | `/open/article/pushArticle` | 推送新闻 | `public_ignore_path` | `COMPLEX` | `zp_open_account` | [✨ LLM](docs/6f375ba581d6c9c2.md) |

## OpenCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/cert/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/8747d05f04b62145.md) |
| `POST` | `/open/cert/certUpload` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/4ca58957a07e93fc.md) |
| `POST` | `/open/cert/certDelete` |  | `public_ignore_path` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` ... | [✨ LLM](docs/0e45780b58c8b760.md) |

## OpenMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/member/checkMember` | 校验单位名称和会员编号是否为会员 | `public_ignore_path` | `COMPLEX` | `xhy_member`, `zp_open_account` | [✨ LLM](docs/306b2ea0e33d82c0.md) |

## OpenSetupChecklistController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/setupChecklist/status` | 查询搭建清单提交状态 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_setup_checklist` | [✨ LLM](docs/bf8fb7d0156ff046.md) |
| `POST` | `/open/setupChecklist/submit` | 提交搭建清单 | `public_ignore_path` | `COMPLEX` | `xhy_setup_checklist` | [✨ LLM](docs/a4be5c9102556a5e.md) |

## OpenUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/open/user/baseInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_user`, `zp_login`, `zp_open_account` | [✨ LLM](docs/e2941d6fd54242fb.md) |
