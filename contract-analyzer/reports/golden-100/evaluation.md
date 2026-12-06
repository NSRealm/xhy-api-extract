# 100 个黄金接口分层验收与精确率/召回率报告

- **样本总数**：**100** 个（主验证集 `main`：**80**，独立留出验证集 `holdout`：**20**），覆盖全部 **7 个微服务**
- **标注独立性**：100 份 Ground Truth 均由独立只读 Agent 直接阅读 `xhy-5.11/xhy` 原始 Java 与 MyBatis XML 源码生成，严格隔离 `out/` 与 `reports/`，且全部通过 `verify_golden_gt.py` 源码行号存在性校验。
- **被测快照**：对外标准 HTTP 契约 `0.2.1`（`270584f48f457ef8...`）与内部契约/行为闭包 `xhy-contract/0.3`。

## 一、五维总体评测（100 黄金接口）

### 1.1 内部契约与行为闭包（`out/contracts`, `xhy-contract/0.3`）

| 维度 / 指标 | 分母 (GT) | TP | FP (错报) | FN (漏报) | 未解析路由数 | Precision | Recall |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 路由（Method + Path） | 100 | 100 | 0 | 0 | 17 | **100.0%** | **100.0%** |
| 输入（wireName + in + required） | 290 | 290 | 0 | 0 | 2 | **100.0%** | **100.0%** |
| 输入（仅参数名 wireName） | 290 | 290 | 0 | 0 | 2 | **100.0%** | **100.0%** |
| 响应（主正文类型 bodyKind） | 100 | 99 | 1 | 1 | 36 | **99.0%** | **99.0%** |
| 响应（业务码 errno 集合） | 349 | 283 | 26 | 66 | 91 | **91.6%** | **81.1%** |
| 响应（成功态 data 字段存在性） | 90 | 82 | 8 | 8 | 0 | **91.1%** | **91.1%** |
| 副作用：数据库读表（tablesRead） | 622 | 517 | 141 | 105 | 37 | **78.6%** | **83.1%** |
| 副作用：数据库写表（tablesWritten） | 205 | 167 | 41 | 38 | 7 | **80.3%** | **81.5%** |
| 副作用：跨服务 Feign 远调 | 163 | 149 | 12 | 14 | 29 | **92.5%** | **91.4%** |
| 条件/异常：显式业务异常抛出 | 60 | 58 | 4 | 2 | 0 | **93.5%** | **96.7%** |
| 条件/事务：@Transactional 识别 | 41 | 35 | 0 | 6 | 36 | **100.0%** | **85.4%** |
| 策略：关键横切注解命中 | 50 | 50 | 0 | 0 | 100 | **100.0%** | **100.0%** |

### 1.2 对外标准 HTTP 契约导出层（`out/http-contracts`, `0.2.1`）

| 维度 / 指标 | 分母 (GT) | TP | FP (错报) | FN (漏报) | 未解析路由数 | Precision | Recall |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 路由（Method + Path） | 100 | 100 | 0 | 0 | 17 | **100.0%** | **100.0%** |
| 输入（wireName + in + required） | 290 | 289 | 1 | 1 | 2 | **99.7%** | **99.7%** |
| 响应（主正文类型 bodyKind） | 100 | 99 | 1 | 1 | 36 | **99.0%** | **99.0%** |
| 响应（业务码 errno 集合） | 349 | 283 | 26 | 66 | 91 | **91.6%** | **81.1%** |
| 副作用：数据库读表（behavior read） | 622 | 517 | 141 | 105 | 37 | **78.6%** | **83.1%** |
| 副作用：数据库写表（behavior write） | 205 | 167 | 41 | 38 | 7 | **80.3%** | **81.5%** |
| 副作用：跨服务 Feign（outbound） | 163 | 149 | 12 | 14 | 29 | **92.5%** | **91.4%** |
| 条件/异常：业务异常（behavior throw） | 60 | 53 | 4 | 7 | 0 | **93.0%** | **88.3%** |

### 1.3 证据位置覆盖率（Evidence Spans）

| 产物 | 证据类别 | 分母 (GT Spans) | 行级精确命中 (±2行) | 方法范围命中 | 精确召回率 | 范围召回率 | 产物源码合法率 |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| `out/contracts` (0.3) | 全部证据 | 505 | 442 | 468 | **87.5%** | **92.7%** | 100.0% |
| `out/contracts` (0.3) | 控制器入口 | 100 | 100 | 100 | **100.0%** | **100.0%** | 100.0% |
| `out/contracts` (0.3) | 读写/Feign/异常/事务 | 405 | 342 | 368 | **84.4%** | **90.9%** | 100.0% |
| `out/http-contracts` (0.2.1) | 全部证据 | 505 | 430 | 422 | **85.2%** | **83.6%** | 100.0% |
| `out/http-contracts` (0.2.1) | 控制器入口 | 100 | 100 | 100 | **100.0%** | **100.0%** | 100.0% |
| `out/http-contracts` (0.2.1) | 读写/Feign/异常/事务 | 405 | 330 | 322 | **81.5%** | **79.5%** | 100.0% |

## 二、主验证集（80） vs 独立留出集（20）对比

| 维度 | Main (80) P / R | Holdout (20) P / R |
| --- | --- | --- |
| 路由 | 100.0% / 100.0% (n=80) | 100.0% / 100.0% (n=20) |
| 输入 | 100.0% / 100.0% (n=245) | 100.0% / 100.0% (n=45) |
| 响应 bodyKind | 98.8% / 98.8% (n=80) | 100.0% / 100.0% (n=20) |
| 响应业务码 | 92.0% / 84.2% (n=272) | 90.0% / 70.1% (n=77) |
| 数据库读表 | 84.3% / 81.1% (n=423) | 69.3% / 87.4% (n=199) |
| 数据库写表 | 86.8% / 79.0% (n=133) | 71.3% / 86.1% (n=72) |
| Feign 远调 | 93.7% / 93.7% (n=126) | 88.6% / 83.8% (n=37) |
| 横切注解 | 100.0% / 100.0% (n=39) | 100.0% / 100.0% (n=11) |

## 三、按微服务分层结果（含每服务样本数）

| 微服务 | 样本数 | 路由 P/R | 输入 P/R | 读表 P/R | 写表 P/R | Feign P/R | 证据范围召回 |
| --- | ---: | --- | --- | --- | --- | --- | ---: |
| `xhy-api` | 37 | 100.0%/100.0% | 100.0%/100.0% | 78.6%/81.8% | 82.6%/75.6% | 0.0%/0.0% | 91.1% |
| `xhy-declare-service` | 16 | 100.0%/100.0% | 100.0%/100.0% | 94.5%/86.9% | 100.0%/100.0% | 95.0%/99.1% | 98.9% |
| `xhy-info-service` | 14 | 100.0%/100.0% | 100.0%/100.0% | 100.0%/65.2% | 100.0%/94.1% | 93.3%/96.5% | 89.1% |
| `xhy-super-admin` | 14 | 100.0%/100.0% | 100.0%/100.0% | 86.7%/90.7% | 77.8%/70.0% | 100.0%/60.0% | 89.7% |
| `xhy-open-api` | 10 | 100.0%/100.0% | 100.0%/100.0% | 60.5%/85.7% | 58.1%/92.6% | 50.0%/33.3% | 95.8% |
| `xhy-resource-service` | 6 | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 87.5% |
| `xhy-es` | 3 | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 100.0%/100.0% | 100.0% |

## 四、未解析项与阻塞诊断分布（100 黄金接口，`0.2.1` 导出层）

| 诊断代码 | 涉及样本路由数 | 累计诊断条数 |
| --- | ---: | ---: |
| `POLICY_UNRESOLVED` | 100 / 100 | 428 |
| `POLICY_RESPONSES_PARTIAL` | 91 / 100 | 91 |
| `EFFECT_FLOW_PARTIAL` | 89 / 100 | 89 |
| `SLICE_TRUNCATED` | 39 / 100 | 39 |
| `DYNAMIC_SQL_PARTIAL` | 37 / 100 | 37 |
| `TRANSACTION_FLOW_PARTIAL` | 36 / 100 | 36 |
| `WIRE_SCHEMA_PARTIAL` | 36 / 100 | 62 |
| `FEIGN_RESPONSE_UNRESOLVED` | 29 / 100 | 185 |
| `CONFIG_UNRESOLVED` | 17 / 100 | 17 |
| `REQUEST_OVERRIDE_PARTIAL` | 11 / 100 | 11 |
| `CLOSURE_TRUNCATED` | 5 / 100 | 5 |
| `REQUEST_BINDING_UNRESOLVED` | 2 / 100 | 2 |
| `SQL_WRITE_TARGET_UNRESOLVED` | 2 / 100 | 2 |
| `TABLE_UNRESOLVED` | 2 / 100 | 2 |

## 五、错报（FP）与漏报（FN）可追踪明细汇总

完整逐条错报/漏报账本见 [evaluation.json](evaluation.json)（`internal` 共 172 条差异事件，`http` 共 219 条差异事件）。按维度分布：`{"tablesRead": 47, "tablesWritten": 20, "respCodes": 53, "evidence": 37, "outboundFeign": 14, "respBodyKind": 1}`。

### 差异明细：`respBodyKind`（共 1 条）

- `G-099` `xhy-super-admin` `/superAdmin/{appId}/wx_msg_notice` — expected: `text` | pred: `json`

### 差异明细：`tablesWritten`（共 20 条）

- `G-001` `xhy-api` `/admin/activity/update` — FN(漏): `[]` | FP(多): `['xhy_sign_up_user']`
- `G-011` `xhy-api` `/admin/memberShip/importRecordList` — FN(漏): `['xhy_form_answer', 'xhy_member', 'xhy_membership_payment', 'zp_pay_notify']` | FP(多): `[]`
- `G-012` `xhy-api` `/admin/pay_notify/batchAuditOfflinePay` — FN(漏): `['xhy_cert_apply', 'xhy_change_apply', 'xhy_check_record', 'xhy_examination_resit', 'xhy_form_answer', 'xhy_member', 'xhy_member_apply', 'xhy_membership_payment', 'xhy_process', 'xhy_process_cc', 'xhy_process_log', 'xhy_sign_up_request', 'xhy_sign_up_user', 'xhy_user_attend', 'zp_member_cert']` | FP(多): `['xhy_user_message']`
- `G-013` `xhy-api` `/admin/signUp/importFieldInfo` — FN(漏): `['zp_chamber', 'zp_sms_record']` | FP(多): `[]`
- `G-014` `xhy-api` `/admin/skillExam/candidate/import` — FN(漏): `['xhy_sign_user_tag']` | FP(多): `['xhy_user_attend', 'zp_invoice_record']`
- `G-019` `xhy-api` `/mms/cert/createMemberCert` — FN(漏): `['xhy_member', 'xhy_member_offer', 'xhy_sign_up_user', 'zp_activity_agenda_user', 'zp_expert_info']` | FP(多): `['xhy_no_job_level_config']`
- `G-020` `xhy-api` `/mms/signUp/signUpCommit` — FN(漏): `['xhy_sign_user_tag', 'zp_activity_agenda_user']` | FP(多): `['zp_company_content', 'zp_member_industry']`
- `G-034` `xhy-api` `/${minaCp.name}/practitioner/submitRegisterApply` — FN(漏): `[]` | FP(多): `['xhy_actor_type_ref', 'xhy_company', 'xhy_no_job_level_config', 'xhy_no_rule', 'xhy_practitioner', 'xhy_practitioner_equipment', 'xhy_practitioner_registration', 'xhy_user', 'zp_company_content', 'zp_member_industry']`
- `G-035` `xhy-api` `/${minaCp.name}/wx/signUp/signUpCommit` — FN(漏): `[]` | FP(多): `['zp_company_content', 'zp_member_industry']`
- `G-060` `xhy-info-service` `/admin/${application.prefix}/infoQuery/importInfo` — FN(漏): `['xhy_info_set']` | FP(多): `[]`
- `G-072` `xhy-open-api` `/open/ai/form/updateField` — FN(漏): `[]` | FP(多): `['xhy_form']`
- `G-074` `xhy-open-api` `/open/ai/process/audit` — FN(漏): `['xhy_process_cc']` | FP(多): `['xhy_form_answer']`
- `G-075` `xhy-open-api` `/open/ai/questionnaire/addInfoCollect` — FN(漏): `[]` | FP(多): `['xhy_form_field', 'xhy_form_page']`
- `G-076` `xhy-open-api` `/open/ai/vote/addVotes` — FN(漏): `[]` | FP(多): `['xhy_task', 'xhy_task_executor']`
- `G-077` `xhy-open-api` `/open/activity/certAward` — FN(漏): `['xhy_sign_up_user']` | FP(多): `['xhy_cert_change_result', 'xhy_member_cert_change', 'xhy_member_class_hour', 'xhy_no_job_level_config', 'xhy_process', 'xhy_process_log']`
- ...（其余 5 条见 `evaluation.json`）

### 差异明细：`outboundFeign`（共 14 条）

- `G-012` `xhy-api` `/admin/pay_notify/batchAuditOfflinePay` — FN(漏): `['DeclareClient.closeExpertReviewRound', 'DeclareClient.getRecordById', 'DeclareClient.modifyRecordStatus', 'DeclareClient.openExpertReviewRound', 'DeclareClient.updatePay']` | FP(多): `[]`
- `G-019` `xhy-api` `/mms/cert/createMemberCert` — FN(漏): `['DeclareClient.bindRecordMcId']` | FP(多): `['DeclareClient.getRecordById']`
- `G-034` `xhy-api` `/${minaCp.name}/practitioner/submitRegisterApply` — FN(漏): `[]` | FP(多): `['DeclareClient.getRecordById']`
- `G-038` `xhy-declare-service` `/admin/declaration/process/updateProcessNode` — FN(漏): `[]` | FP(多): `['ProcessClient.addProcessNode']`
- `G-043` `xhy-declare-service` `/admin/declaration/commit` — FN(漏): `[]` | FP(多): `['MessagePushClient.pushSubscribeTemplate']`
- `G-046` `xhy-declare-service` `/mms/declaration/expert/submit` — FN(漏): `[]` | FP(多): `['FormClient.getPageList', 'ProcessClient.getNodeByNodeId']`
- `G-047` `xhy-declare-service` `/mms/declaration/commit` — FN(漏): `[]` | FP(多): `['MessagePushClient.pushSubscribeTemplate']`
- `G-052` `xhy-declare-service` `/${minaCp.name}/wx/declaration/commit` — FN(漏): `['ApiClient.genRecordNo']` | FP(多): `['MessagePushClient.pushSubscribeTemplate']`
- `G-060` `xhy-info-service` `/admin/${application.prefix}/infoQuery/importInfo` — FN(漏): `['FormClient.getFields']` | FP(多): `[]`
- `G-068` `xhy-info-service` `/${minaCp.name}/wx/${application.prefix}/news_events/{id}/detail_v2` — FN(漏): `[]` | FP(多): `['MemberClient.checkUserIdIsMember', 'ProcessClient.getCurOperateUserInfoByProcessId']`
- `G-074` `xhy-open-api` `/open/ai/process/audit` — FN(漏): `['DeclareClient.closeExpertReviewRound', 'DeclareClient.modifyRecordStatus', 'DeclareClient.openExpertReviewRound', 'InfoAuditClient.auditArticle']` | FP(多): `[]`
- `G-077` `xhy-open-api` `/open/activity/certAward` — FN(漏): `[]` | FP(多): `['DeclareClient.getRecordById']`
- `G-078` `xhy-open-api` `/open/cert/certUpload` — FN(漏): `[]` | FP(多): `['DeclareClient.getRecordById']`
- `G-099` `xhy-super-admin` `/superAdmin/{appId}/wx_msg_notice` — FN(漏): `['WxMaterialClient.getMenuByKey', 'WxMaterialClient.updateMassSyncResult']` | FP(多): `[]`

### 差异明细：`tablesRead`（共 47 条）

- `G-001` `xhy-api` `/admin/activity/update` — FN(漏): `[]` | FP(多): `['xhy_continue_education', 'xhy_fee_type', 'xhy_sign_up_fee', 'zp_examination', 'zp_training_course']`
- `G-002` `xhy-api` `/admin/chamber_audit/addUser` — FN(漏): `[]` | FP(多): `['zp_chamber']`
- `G-003` `xhy-api` `/admin/continueEducation/signUserList` — FN(漏): `['xhy_company']` | FP(多): `['xhy_activity', 'xhy_point_relation', 'zp_cert_page', 'zp_cert_page_content']`
- `G-005` `xhy-api` `/admin/examination/examinationUsers` — FN(漏): `['xhy_company']` | FP(多): `['xhy_activity', 'xhy_sign_user_tag', 'zp_cert_page', 'zp_cert_page_content']`
- `G-008` `xhy-api` `/admin/import_exl/offerPreview` — FN(漏): `['xhy_company', 'xhy_form_field', 'xhy_form_page', 'xhy_global_form_config', 'xhy_user']` | FP(多): `[]`
- `G-009` `xhy-api` `/admin/user/createMember` — FN(漏): `[]` | FP(多): `['zp_chamber']`
- `G-011` `xhy-api` `/admin/memberShip/importRecordList` — FN(漏): `['xhy_company', 'xhy_form_answer', 'xhy_form_field', 'xhy_global_form_config', 'xhy_member', 'xhy_member_offer', 'xhy_member_user', 'xhy_user', 'zp_chamber_branch', 'zp_job']` | FP(多): `[]`
- `G-012` `xhy-api` `/admin/pay_notify/batchAuditOfflinePay` — FN(漏): `['xhy_activity', 'xhy_admin', 'xhy_change_apply', 'xhy_company', 'xhy_form_answer', 'xhy_form_field', 'xhy_global_form_config', 'xhy_global_process_config', 'xhy_member', 'xhy_member_apply', 'xhy_member_offer', 'xhy_member_user', 'xhy_membership_payment', 'xhy_process', 'xhy_process_group_user', 'xhy_process_log', 'xhy_process_node', 'xhy_process_node_user', 'xhy_process_template', 'xhy_sign_up_code', 'xhy_sign_up_info', 'xhy_sign_up_request', 'xhy_sign_up_user', 'xhy_user_attend', 'zp_cert', 'zp_chamber_branch', 'zp_examination', 'zp_job', 'zp_member_cert', 'zp_message_config', 'zp_role', 'zp_training_course']` | FP(多): `['zp_subscribe_template', 'zp_wx_mp_authorize', 'zp_wx_open_fans']`
- `G-013` `xhy-api` `/admin/signUp/importFieldInfo` — FN(漏): `['xhy_form_answer', 'xhy_global_config']` | FP(多): `['xhy_activity', 'xhy_meeting_seat', 'xhy_meeting_seat_layout', 'xhy_member', 'xhy_member_offer', 'xhy_member_user', 'zp_activity_resource', 'zp_chamber_branch', 'zp_job']`
- `G-014` `xhy-api` `/admin/skillExam/candidate/import` — FN(漏): `['xhy_sign_up_group', 'xhy_sign_user_tag', 'zp_chamber_branch', 'zp_job']` | FP(多): `['xhy_activity', 'xhy_cert_audit', 'xhy_company_employee_permission', 'xhy_continue_education', 'xhy_fee_type', 'xhy_point_relation', 'xhy_sign_up_fee', 'xhy_user_attend', 'xhy_voucher', 'zp_activity_tag', 'zp_cert_page', 'zp_cert_page_content', 'zp_chamber_discount', 'zp_examination', 'zp_expert_info', 'zp_member_cert', 'zp_pay_invoice_setting', 'zp_training_course']`
- `G-015` `xhy-api` `/admin/sms/foreach_notice` — FN(漏): `['xhy_company', 'xhy_form_answer', 'xhy_user', 'zp_activity_resource_group', 'zp_activity_resource_user']` | FP(多): `[]`
- `G-017` `xhy-api` `/minaAdmin/user/list` — FN(漏): `[]` | FP(多): `['zp_cert_page', 'zp_cert_page_content']`
- `G-019` `xhy-api` `/mms/cert/createMemberCert` — FN(漏): `[]` | FP(多): `['xhy_admin', 'xhy_admin_user_role', 'xhy_form', 'xhy_form_page', 'xhy_no_job_level_config', 'xhy_oa_apply', 'xhy_process', 'zp_cert_page', 'zp_cert_page_content', 'zp_chamber_branch', 'zp_job']`
- `G-020` `xhy-api` `/mms/signUp/signUpCommit` — FN(漏): `['xhy_sign_user_tag', 'xhy_user_attend']` | FP(多): `['xhy_cert_audit', 'xhy_company_employee_permission', 'xhy_continue_education', 'xhy_member_user', 'xhy_point_relation', 'zp_activity_tag', 'zp_cert', 'zp_cert_page', 'zp_expert_info', 'zp_organization_job', 'zp_training_course']`
- `G-028` `xhy-api` `/${minaCp.name}/comment/list` — FN(漏): `['xhy_user']` | FP(多): `[]`
- ...（其余 32 条见 `evaluation.json`）

## 六、L2 关键触发条件与执行顺序

覆盖 **30** 个黄金接口、**54** 条断言。主验证集 22 个，留出集 8 个。现有行为说明覆盖 30 个接口。 [源码标注](../../benchmark/golden-100/behavior-assertions.json) · [逐项结果](evaluation.json)

静态层按调用证据、守卫原文和前驱关系核验。说明层按同一调用的源码证据、触发条件和步骤顺序核验。精确率以可判定的断言为分母，覆盖率以全部断言为分母。召回率以正确断言数除以全部断言数。说明另报已有说明的召回率，便于查看内容本身的表现。

| 产物与维度 | 断言数 | 正确 | 错报 | 未证或待解析 | 缺说明 | 精确率 | 覆盖率 | 召回率 | 已有说明召回率 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 静态契约 · 触发条件 | 33 | 17 | 0 | 16 | 0 | 100.0% | 51.5% | 51.5% | — |
| 静态契约 · 执行顺序 | 21 | 4 | 0 | 17 | 0 | 100.0% | 19.0% | 19.0% | — |
| 静态契约 · 合计 | 54 | 21 | 0 | 33 | 0 | 100.0% | 38.9% | 38.9% | — |
| 行为说明 · 触发条件 | 33 | 24 | 0 | 9 | 0 | 100.0% | 72.7% | 72.7% | 72.7% |
| 行为说明 · 执行顺序 | 21 | 16 | 0 | 5 | 0 | 100.0% | 76.2% | 76.2% | 76.2% |
| 行为说明 · 合计 | 54 | 40 | 0 | 14 | 0 | 100.0% | 74.1% | 74.1% | 74.1% |

