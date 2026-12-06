# xhy-api 接口契约与行为目录

- 路由总数：**3383** 条（其中含 LLM 行为说明：**3383** 条）

## ActivityServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/activity/getByCategorySnForHomeSlide` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/d46e6e3f0b1ea171.md) |
| `GET` | `/server/activity/getNoAccessActivity` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/32a60b108cf30b87.md) |

## AdminActivityAgendaController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity/agenda_list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_agenda` | [✨ LLM](docs/9d823c2b55f54766.md) |
| `GET` | `/admin/activity/needChosenAgenda` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_agenda` | [✨ LLM](docs/cd0931a2fb8a6521.md) |
| `POST` | `/admin/activity/agenda_add` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_agenda` | [✨ LLM](docs/eff05eeab1d2fb15.md) |
| `POST` | `/admin/activity/agenda_update` |  | `admin_required` | `BRANCHED` | `xhy_activity`, `zp_activity_agenda` | [✨ LLM](docs/2338ffd33c32d101.md) |
| `POST` | `/admin/activity/agenda_delete` |  | `admin_required` | `COMPLEX` | `zp_activity_agenda` | [✨ LLM](docs/cba5f135950daedb.md) |
| `POST` | `/admin/activity/agenda_moveUp` |  | `admin_required` | `COMPLEX` | `zp_activity_agenda` | [✨ LLM](docs/088471556d822fed.md) |
| `POST` | `/admin/activity/agenda_moveDown` |  | `admin_required` | `COMPLEX` | `zp_activity_agenda` | [✨ LLM](docs/5028247a0112e590.md) |
| `POST` | `/admin/activity/agenda_sortByTime` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_agenda` | [✨ LLM](docs/3e614f139aef3615.md) |
| `GET` | `/admin/activity/agendaUsers` | 赛事成绩列表 | `admin_required` | `COMPLEX` | `xhy_activity_round_info`, `xhy_activity_round_table`, `xhy_activity_round_table_user` ... | [✨ LLM](docs/75039ecaf464578c.md) |
| `POST` | `/admin/activity/updateAgendaUser` | 编辑赛事成绩 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_agenda`, `zp_activity_agenda_user` | [✨ LLM](docs/c38bd658e2313490.md) |
| `GET` | `/admin/activity/getActivityRoundInfoList` | 获取活动赛事某个分组的轮次信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity_round_info` | [✨ LLM](docs/13e6af8b80b4a71b.md) |
| `GET` | `/admin/activity/getActivityMatchTableList` | 获取活动赛事对阵表列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity_round_info`, `xhy_activity_round_table`, `xhy_activity_round_table_user` | [✨ LLM](docs/d2373597bfdd5140.md) |
| `POST` | `/admin/activity/importMatchTable` | 导入对阵表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_round_info`, `xhy_activity_round_table` ... | [✨ LLM](docs/ebd5941e9e0bce3c.md) |

## AdminActivityBanquetController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/banquet/resourceList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_resource` | [✨ LLM](docs/7609d6db00918359.md) |
| `POST` | `/admin/banquet/updateResource` |  | `admin_required` | `BRANCHED` | `xhy_activity`, `zp_activity_resource` | [✨ LLM](docs/becaf324caa9808c.md) |
| `GET` | `/admin/banquet/resourceDetail` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/a044fd63457a7e3b.md) |
| `POST` | `/admin/banquet/updateUnallocatedSeat` |  | `admin_required` | `BRANCHED` | `zp_activity_resource` | [✨ LLM](docs/44abb7f96977940c.md) |
| `POST` | `/admin/banquet/createResource` |  | `admin_required` | `BRANCHED` | `xhy_activity`, `zp_activity_resource` | [✨ LLM](docs/7e43d9156d327022.md) |
| `GET` | `/admin/banquet/customerList` | 宾客列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/c4e0252652611338.md) |
| `POST` | `/admin/banquet/createTable` | 新增资源组 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_resource`, `zp_activity_resource_group` | [✨ LLM](docs/2604be81e3936968.md) |
| `POST` | `/admin/banquet/updateTable` | 修改资源组类型/人数 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_sign_up_user` ... | [✨ LLM](docs/e1ac89dbe0dfef15.md) |
| `GET` | `/admin/banquet/tableList` | 资源组列表（含宾客） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_user`, `xhy_sign_user_tag` ... | [✨ LLM](docs/f712fa8e77ad97b8.md) |
| `GET` | `/admin/banquet/table/users` | 获取单资源组宾客列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_sign_up_user` ... | [✨ LLM](docs/30574e24883544fc.md) |
| `POST` | `/admin/banquet/seat` | 排座/取消排座 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_resource`, `zp_activity_resource_group` ... | [✨ LLM](docs/476e0a29a8f9aea7.md) |
| `POST` | `/admin/banquet/autoSeat` | 自动排座 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/fcf40baed1dcf601.md) |
| `POST` | `/admin/banquet/updateGroupNo` | 修改排座号 | `admin_required` | `BRANCHED` | `zp_activity_resource_user` | [✨ LLM](docs/b89d0412d1cc1f8d.md) |
| `POST` | `/admin/banquet/user/move` | 上下移动调整座位号 | `admin_required` | `COMPLEX` | `zp_activity_resource_user` | [✨ LLM](docs/f64e57c9c447f4fe.md) |
| `POST` | `/admin/banquet/table/move` | 调整资源组号 | `admin_required` | `COMPLEX` | `zp_activity_resource_group` | [✨ LLM](docs/d43a36fce557246d.md) |
| `GET` | `/admin/banquet/exportToExcel` | 导出到excel | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_user`, `xhy_sign_user_tag` ... | [✨ LLM](docs/b62eec5675445b03.md) |
| `POST` | `/admin/banquet/importResourceUser` | 资源组用户导入 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/a945fe6b86cbab50.md) |
| `POST` | `/admin/banquet/sendNotice` | 发送资源分配结果通知 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/17d4ed65f0a6faa5.md) |
| `GET` | `/admin/banquet/signUserAllocateResource` | 获取报名人员分配的资源信息 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_resource`, `zp_activity_resource_group` ... | [✨ LLM](docs/701ec9ad520b57f4.md) |

## AdminActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity/list` | 活动列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/3a50866f0ab4e608.md) |
| `GET` | `/admin/activity/{id}/detailV3` | 活动详情（双轨 VO） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_point_relation` ... | [✨ LLM](docs/675ee4dc9551bc39.md) |
| `POST` | `/admin/activity/{id}/onTop` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/28aa6e548a407e46.md) |
| `POST` | `/admin/activity/{id}/onHot` | 上/下热门 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_request_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/e9d5310ffe950c76.md) |
| `POST` | `/admin/activity/{id}/delete` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/3f48c1f5271827ce.md) |
| `POST` | `/admin/activity/{id}/cancel` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/af6071f99e67edcb.md) |
| `POST` | `/admin/activity/{id}/notCancel` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/899dfb9d4d86cc96.md) |
| `POST` | `/admin/activity/add_v3` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_activity_setting_template` ... | [✨ LLM](docs/ddaef6bf3c372fad.md) |
| `GET` | `/admin/activity/auditList` | 文章审核列表分页查询 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_audit_record`, `xhy_classification` ... | [✨ LLM](docs/0bf6500fcfcd8c73.md) |
| `POST` | `/admin/activity/audit` |  | `admin_required` | `BRANCHED` | `xhy_activity` | [✨ LLM](docs/32bd9b9c3ae827bb.md) |
| `GET` | `/admin/activity/groupList` | 赛事分组列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_group` | [✨ LLM](docs/0e326d6310125a82.md) |
| `POST` | `/admin/activity/group/create` | 创建赛事分组 | `admin_required` | `COMPLEX` | `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/6901941bd9452249.md) |
| `POST` | `/admin/activity/group/update` | 编辑赛事分组 | `admin_required` | `BRANCHED` | `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/e12005201a26b323.md) |
| `POST` | `/admin/activity/group/delete` | 删除赛事分组 | `admin_required` | `BRANCHED` | `xhy_sign_up_group` | [✨ LLM](docs/ebef32358284a747.md) |
| `POST` | `/admin/activity/update` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_continue_education` ... | [✨ LLM](docs/9a3c307c9503ba6a.md) |
| `POST` | `/admin/activity/batchUpdateManage` |  | `admin_required` | `COMPLEX` | `xhy_activity` | [✨ LLM](docs/5a5be94ec5a21e03.md) |
| `POST` | `/admin/activity/live/updatePhotoTime` |  | `admin_required` | `BRANCHED` | `xhy_activity` | [✨ LLM](docs/6b50496e116292d7.md) |
| `POST` | `/admin/activity/live/updateVoteGroup` | 修改表决分组 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/1398813a02ed1b48.md) |
| `GET` | `/admin/activity/live/voteList` | 现场表决列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_vote_group`, `zp_vote` ... | [✨ LLM](docs/f077611b5260858f.md) |
| `GET` | `/admin/activity/live/voteCode` | 现场表决列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_vote_group`, `zp_chamber` | [✨ LLM](docs/dc8fd72f61dbc240.md) |
| `GET` | `/admin/activity/getLiveImg` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/517139e04f2def27.md) |
| `POST` | `/admin/activity/online` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_group` ... | [✨ LLM](docs/8b72e43a7d6d3c5c.md) |
| `POST` | `/admin/activity/updateSignUpCardConfig` |  | `admin_required` | `BRANCHED` | `xhy_activity` | [✨ LLM](docs/d7d3ebd8dff9375e.md) |
| `GET` | `/admin/activity/photoShow` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_activity`, `zp_album`, `zp_album_photo` | [✨ LLM](docs/2fb78404d02c2ac7.md) |
| `POST` | `/admin/activity/updateActivityViewDisplay` |  | `admin_required` | `BRANCHED` | `zp_article_interactive` | [✨ LLM](docs/89263cc1d205d39e.md) |
| `GET` | `/admin/activity/copyActivity` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_activity_setting_template` ... | [✨ LLM](docs/e3a02f495d574111.md) |
| `POST` | `/admin/activity/importRaceResults` | 导入赛事成绩预检 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_round_info`, `xhy_activity_round_table` ... | [✨ LLM](docs/c3ed718e4d66371d.md) |
| `POST` | `/admin/activity/importRaceResultsData` | 导入赛事成绩数据 | `admin_required` | `BRANCHED` | `zp_activity_agenda_user` | [✨ LLM](docs/75b7bed6b212a995.md) |
| `GET` | `/admin/activity/getSignUpCode` | 获取报名二维码 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_wxacode`, `zp_chamber` | [✨ LLM](docs/23dbd6501f312d42.md) |
| `GET` | `/admin/activity/getPrinterSetting` | 获取活动打印配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity_printer_setting` | [✨ LLM](docs/2bdc190c33aaa10d.md) |
| `POST` | `/admin/activity/savePrinterSetting` | 保存活动打印配置 | `admin_required` | `BRANCHED` | `xhy_activity`, `xhy_activity_printer_setting` | [✨ LLM](docs/30577cdac909d2c4.md) |
| `GET` | `/admin/activity/board/signUp` | 活动看板-报名请求 | `admin_required` | `COMPLEX` | `xhy_sign_request_fee`, `xhy_sign_up_code`, `xhy_sign_up_fee` ... | [✨ LLM](docs/75e619bd37060475.md) |
| `GET` | `/admin/activity/board/pay` | 活动看板-报名缴费 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_request`, `zp_invoice_record` ... | [✨ LLM](docs/a5a2ccc54503e600.md) |
| `GET` | `/admin/activity/board/payOrders` | 活动看板-报名缴费订单列表 | `admin_required` | `COMPLEX` | `xhy_sign_request_fee`, `xhy_sign_up_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/b2f5348c4dfa0932.md) |
| `GET` | `/admin/activity/board/attendee` | 活动看板-参会人员 | `admin_required` | `BRANCHED` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/05bcd73478271eba.md) |

## AdminActivityDonateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity_donate/list` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user`, `zp_activity_donate` | [✨ LLM](docs/36162d06dc206dc7.md) |
| `POST` | `/admin/activity_donate/delete` |  | `admin_required` | `BRANCHED` | `zp_activity_donate` | [✨ LLM](docs/3b26a582bd837357.md) |
| `POST` | `/admin/activity_donate/update` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/9d238f60c53c39e8.md) |
| `POST` | `/admin/activity_donate/add` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/b7d63e66b4ebec18.md) |
| `GET` | `/admin/activity_donate/export` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/fd5ff31c6981abb4.md) |

## AdminActivityLiveController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activityLive/getDataByType` | 根据type获取不同的数据 1-签到列表 2-弹幕 3-表决结果 4-表决状态。其中签到列表获取的是上次请求与本次请求之间的增量数据，其他三种获取的为实时的全量数据。 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/815172ec15d2c83d.md) |

## AdminActivityPrizeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity_prize/list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_prize` | [✨ LLM](docs/94774688789bfb6f.md) |
| `POST` | `/admin/activity_prize/add` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_prize` | [✨ LLM](docs/a762b54e2c787aae.md) |
| `POST` | `/admin/activity_prize/update` |  | `admin_required` | `BRANCHED` | `xhy_activity`, `zp_activity_prize` | [✨ LLM](docs/6dcddca6c26de681.md) |
| `POST` | `/admin/activity_prize/delete` |  | `admin_required` | `COMPLEX` | `zp_activity_prize`, `zp_activity_prize_reduser`, `zp_activity_prize_user` | [✨ LLM](docs/2a99e8ab9b9b40e8.md) |
| `POST` | `/admin/activity_prize/move` |  | `admin_required` | `BRANCHED` | `zp_activity_prize` | [✨ LLM](docs/cbbf3929bb434c2d.md) |

## AdminActivityPrizeReduserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity_prize_red/list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_prize_reduser` | [✨ LLM](docs/39e3d46c3ea24503.md) |
| `POST` | `/admin/activity_prize_red/add` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_prize`, `zp_activity_prize_reduser` ... | [✨ LLM](docs/cf2e408f97a86b6f.md) |
| `POST` | `/admin/activity_prize_red/delete` |  | `admin_required` | `BRANCHED` | `zp_activity_prize_reduser` | [✨ LLM](docs/45927c69b2ba49bc.md) |

## AdminActivityPrizeUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/prize_user/list` | 某个奖项的中奖名单 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_activity_prize_user` | [✨ LLM](docs/225e8c30593ea017.md) |
| `GET` | `/admin/prize_user/all_list` | 所有奖项的中奖名单 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_activity_prize_user` | [✨ LLM](docs/598379ac4ef6bd55.md) |
| `POST` | `/admin/prize_user/delete` | 删除中奖记录 | `admin_required` | `BRANCHED` | `zp_activity_prize_user` | [✨ LLM](docs/56d881958d1955df.md) |
| `GET` | `/admin/prize_user/getPrizeUserByCheckListV2` | 批量抽奖 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/dadaa64e3725d1db.md) |
| `GET` | `/admin/prize_user/result` | 中奖结果统计 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/ed3633302d7cca25.md) |
| `GET` | `/admin/prize_user/resultList` | 中奖人员 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_user`, `xhy_user` ... | [✨ LLM](docs/9680e3cb1c080f99.md) |
| `GET` | `/admin/prize_user/exportResult` | 中奖人员导出 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_user`, `xhy_user` ... | [✨ LLM](docs/62d50b5fbeeceef1.md) |

## AdminActivitySettingTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activitySettingTemplate/defaults` | 平台默认活动设置 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/3d0f04f5807262c2.md) |
| `GET` | `/admin/activitySettingTemplate/list` | 活动设置模板列表 | `admin_required` | `BRANCHED` | `xhy_activity_setting_template` | [✨ LLM](docs/2f8ef2729d0e0a4d.md) |
| `GET` | `/admin/activitySettingTemplate/{id}` | 活动设置模板详情 | `admin_required` | `COMPLEX` | `xhy_activity_setting_template` | [✨ LLM](docs/cf3af1ddce7dabb3.md) |
| `POST` | `/admin/activitySettingTemplate/add` | 新增活动设置模板 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_activity_setting_template` ... | [✨ LLM](docs/e4ae4059779e3352.md) |
| `POST` | `/admin/activitySettingTemplate/{id}/update` | 更新模板名称/所属 | `admin_required` | `COMPLEX` | `xhy_activity_setting_template` | [✨ LLM](docs/ffb177ccc521cd26.md) |
| `POST` | `/admin/activitySettingTemplate/{id}/saveSettings` | 保存模板设置快照 | `admin_required` | `COMPLEX` | `xhy_activity_setting_template` | [✨ LLM](docs/79499bab9636fff5.md) |
| `POST` | `/admin/activitySettingTemplate/{id}/delete` | 删除活动设置模板 | `admin_required` | `COMPLEX` | `xhy_activity_setting_template`, `xhy_home_icon` | [✨ LLM](docs/a15b0ee8cba89c0c.md) |

## AdminActivityTagController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activityTag/list` | 活动标签列表 type 1-活动标签 2-活动身份 3-赛事身份 | `admin_required` | `BRANCHED` | `xhy_activity`, `zp_activity_tag` | [✨ LLM](docs/71d32ec50b451a1d.md) |
| `POST` | `/admin/activityTag/updateTagById` |  | `admin_required` | `BRANCHED` | `zp_activity_tag` | [✨ LLM](docs/6e28300b4cb7947a.md) |
| `POST` | `/admin/activityTag/addTag` |  | `admin_required` | `BRANCHED` | `zp_activity_tag` | [✨ LLM](docs/62fa55b2e39bfce2.md) |
| `POST` | `/admin/activityTag/deleteTag` |  | `admin_required` | `BRANCHED` | `zp_activity_tag` | [✨ LLM](docs/84887547ac296cd2.md) |
| `GET` | `/admin/activityTag/syncJob` | 自动根据职务生成标签 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_tag`, `zp_chamber_branch` ... | [✨ LLM](docs/b8d940ee22b97bee.md) |
| `POST` | `/admin/activityTag/saveTagSort` | 标签排序保存 | `admin_required` | `BRANCHED` | `zp_activity_tag` | [✨ LLM](docs/93bed90ca996f992.md) |
| `POST` | `/admin/activityTag/batchAddTags` | 批量给主体添加标签 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `xhy_sign_user_tag`, `zp_activity_tag` | [✨ LLM](docs/bc3f6d835c3db2fe.md) |
| `POST` | `/admin/activityTag/batchDeleteTags` | 批量删除主体标签 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `xhy_sign_user_tag`, `zp_activity_tag` | [✨ LLM](docs/427bd55fd2e9057d.md) |
| `GET` | `/admin/activityTag/getCommonTags` | 批量获取公共标签信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_user_tag` | [✨ LLM](docs/3f68a1b60b6673cf.md) |

## AdminActivityUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/activity_user/list` | 获取活动报名列表 | `admin_required` | `COMPLEX` | `xhy_check_record`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/6705b5093865b658.md) |
| `GET` | `/admin/activity_user/companyMembers` | 单位会员报名统计 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/eb33296a4eaf65aa.md) |
| `GET` | `/admin/activity_user/companySignStat` | 参会者列表单位视图：按报名单位统计 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/f1cd17395ed88098.md) |
| `GET` | `/admin/activity_user/exportCompanySignStat` | 参会者列表单位视图导出（与列表同筛选） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/6c5e75abda2e941d.md) |
| `POST` | `/admin/activity_user/updateCompanyDelegateSignUp` | 设置/取消单位参会代表（投票人） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/12b4278aba92c9c6.md) |
| `GET` | `/admin/activity_user/companyMemberNotifyList` | 单位会员报名通知列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/0e3eaedecc852dbf.md) |
| `POST` | `/admin/activity_user/addToAgenda` |  | `admin_required` | `COMPLEX` | `zp_activity_agenda_user` | [✨ LLM](docs/a13ced7f298219c2.md) |
| `GET` | `/admin/activity_user/increase` |  | `admin_required` | `BRANCHED` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/b607017598794d3d.md) |
| `GET` | `/admin/activity_user/number` |  | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/9c6f0bcaa0c5acf3.md) |
| `GET` | `/admin/activity_user/check_list` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/432bd8416e0e0b86.md) |
| `POST` | `/admin/activity_user/update` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/23b5c9e00e4a7478.md) |
| `POST` | `/admin/activity_user/updateUserTag` |  | `admin_required` | `COMPLEX` | `xhy_sign_user_tag`, `zp_activity_tag` | [✨ LLM](docs/5feb17dd21a5fc0c.md) |
| `POST` | `/admin/activity_user/updateReminder` |  | `admin_required` | `BRANCHED` | `xhy_sign_up_user` | [✨ LLM](docs/768de22776d71d9a.md) |
| `POST` | `/admin/activity_user/updateCheckStatus` | 修改签到状态 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/9e0cd80186126cde.md) |
| `POST` | `/admin/activity_user/updateCheckTime` | 修改签到时间 | `admin_required` | `COMPLEX` | `xhy_check_record`, `xhy_sign_up_user` | [✨ LLM](docs/fffddc8fd66fecd3.md) |
| `POST` | `/admin/activity_user/markNameCardPrinted` | 标记胸卡已打印 | `admin_required` | `COMPLEX` | `xhy_sign_up_user` | [✨ LLM](docs/b60f3ce69148b427.md) |
| `POST` | `/admin/activity_user/updateNote` |  | `admin_required` | `COMPLEX` | `xhy_sign_up_user` | [✨ LLM](docs/b403ee22374ccb35.md) |
| `POST` | `/admin/activity_user/batchUpdateNote` | 批量备注 | `admin_required` | `BRANCHED` | `xhy_sign_up_user` | [✨ LLM](docs/dbdd7667bbef4516.md) |
| `POST` | `/admin/activity_user/delete` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/56e620278ca901bf.md) |
| `GET` | `/admin/activity_user/report` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/254a7a4dcfd012e0.md) |
| `GET` | `/admin/activity_user/statActivityFeeCount` | 根据活动id 和商会id 查询报名缴费记录 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/fea2c54e6ff30053.md) |
| `POST` | `/admin/activity_user/exportActivityUserList` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/862f557c27194e9d.md) |
| `POST` | `/admin/activity_user/scanCode` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_form_field` ... | [✨ LLM](docs/57bce7b40e57c0f7.md) |
| `POST` | `/admin/activity_user/confirmLivePay` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_continue_education` ... | [✨ LLM](docs/cc087a39a97d85a1.md) |
| `POST` | `/admin/activity_user/updateTicketsRemark` |  | `admin_required` | `BRANCHED` | `xhy_sign_up_request` | [✨ LLM](docs/d2235abaf95849ba.md) |
| `GET` | `/admin/activity_user/isMember` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/aef9bda4b644030a.md) |
| `GET` | `/admin/activity_user/listIntendedUser` | 查询意向报名用户 | `admin_required` | `SIMPLE_CRUD` | `zp_intended_user` | [✨ LLM](docs/bd0904364c897a06.md) |
| `POST` | `/admin/activity_user/batchUpdateCheckStatus` | 批量签到 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/8035c550146f11ef.md) |
| `POST` | `/admin/activity_user/batchDelete` | 批量删除 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/7a81a78cc8d9d89c.md) |
| `POST` | `/admin/activity_user/batchCreateCert` | 批量发证 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_auto_gen_record`, `xhy_company` ... | [✨ LLM](docs/db41ca7cdea71595.md) |
| `GET` | `/admin/activity_user/getUnSignUpMemberNum` | 导出确认前 返回的导出数量 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/7e25aad4eafec8c9.md) |
| `GET` | `/admin/activity_user/exportSignUpMember` | 导出会员报名信息 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/14bdbd16358fca08.md) |
| `GET` | `/admin/activity_user/getActivityPrintInfo` | 获取打印流程单所需的数据 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_sign_up_fee` ... | [✨ LLM](docs/8fc77c84a4846e2f.md) |
| `GET` | `/admin/activity_user/getPrintFields` | 获取报名表单可打印字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_sign_up_info` | [✨ LLM](docs/53f81a4f1c660da7.md) |
| `GET` | `/admin/activity_user/pass` | 获取通行证 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/541c9359a58a7da8.md) |

## AdminActivityVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activityVote/list` | 活动表决任务列表 | `admin_required` | `BRANCHED` | `xhy_activity_task`, `xhy_task` | [✨ LLM](docs/20eb1ca6e0add964.md) |
| `GET` | `/admin/activityVote/groupOptions` | 活动表决可选分组 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_task`, `xhy_vote_group` ... | [✨ LLM](docs/22fe158a9c7eadd9.md) |
| `POST` | `/admin/activityVote/launch` | 发起表决任务 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_meeting_seat` ... | [✨ LLM](docs/3487a6d7b1d390e2.md) |
| `POST` | `/admin/activityVote/sync` | 同步参会代表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/9b5e1270c95a6483.md) |
| `GET` | `/admin/activityVote/executors` | 活动表决任务执行人列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_member` ... | [✨ LLM](docs/d309e9a6311785d9.md) |

## AdminActorTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/actorType/typeList` | 类型列表（只含类型自身，全部类型）, subjectType 1人员 2单位 | `admin_required` | `SIMPLE_CRUD` | `xhy_actor_type` | [✨ LLM](docs/24dfe64a447fe9e4.md) |
| `POST` | `/admin/actorType/createType` | 创建类型（不含从业配置，新类型默认不开登记） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/e847ea7636a124f9.md) |
| `POST` | `/admin/actorType/updateType` | 类型改名（只改名称） | `admin_required` | `COMPLEX` | `xhy_actor_type` | [✨ LLM](docs/fa6ed5f38bf06a32.md) |
| `POST` | `/admin/actorType/deleteType` | 删除类型（软删；该类型下还有人员/单位时不允许删） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref` | [✨ LLM](docs/b7239c024f14d22a.md) |

## AdminAdSpaceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/adSpace/list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_ad_space` | [✨ LLM](docs/534786af04d4b964.md) |
| `POST` | `/admin/adSpace/create` |  | `admin_required` | `COMPLEX` | `zp_ad_space` | [✨ LLM](docs/d288c2974e7fc697.md) |
| `POST` | `/admin/adSpace/update` |  | `admin_required` | `COMPLEX` | `zp_ad_space` | [✨ LLM](docs/5cac8cb46e677434.md) |
| `GET` | `/admin/adSpace/detail` |  | `admin_required` | `SIMPLE_CRUD` | `zp_ad_space` | [✨ LLM](docs/8297c9f2fdbbbf4d.md) |
| `POST` | `/admin/adSpace/move` |  | `admin_required` | `COMPLEX` | `zp_ad_space` | [✨ LLM](docs/26aa5b051635c22b.md) |

## AdminAlbumController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/album/list` |  | `admin_required` | `COMPLEX` | `xhy_classification`, `zp_album` | [✨ LLM](docs/29eac5040cdb7d2b.md) |
| `POST` | `/admin/album/updateTerm` |  | `admin_required` | `BRANCHED` | `zp_album` | [✨ LLM](docs/a2b9af0264712184.md) |
| `GET` | `/admin/album/{id}/detail` |  | `admin_required` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/5bf35f99f3d48f14.md) |
| `POST` | `/admin/album/{id}/delete` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/dbf5b6bfedb5f9a2.md) |
| `POST` | `/admin/album/addV2` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/c2c5c7498f2f25f4.md) |
| `POST` | `/admin/album/updateV2` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/88a30ca848098fc9.md) |
| `POST` | `/admin/album/publish` |  | `admin_required` | `BRANCHED` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/1ed6b22cc29801e5.md) |
| `GET` | `/admin/album/all` |  | `admin_required` | `BRANCHED` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/8c60306f304bc0b0.md) |
| `POST` | `/admin/album/ToMinaHome` |  | `admin_required` | `BRANCHED` | `zp_album` | [✨ LLM](docs/a3b9fe961b233ee5.md) |
| `GET` | `/admin/album/videos` |  | `admin_required` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/51dd6ae281f023fe.md) |

## AdminAlbumPhotoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/album_photo/list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_album_photo` | [✨ LLM](docs/8a35b35836fedeaf.md) |
| `POST` | `/admin/album_photo/updateSort` |  | `admin_required` | `BRANCHED` | `zp_album_photo` | [✨ LLM](docs/4b670f23946d3b2f.md) |
| `POST` | `/admin/album_photo/delete` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/d7339af19a761a27.md) |
| `POST` | `/admin/album_photo/online` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/13139b5e53119d64.md) |
| `POST` | `/admin/album_photo/update` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/9a02c7ce1cfc31eb.md) |
| `POST` | `/admin/album_photo/add` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/6731d24f23dbd568.md) |

## AdminApplyTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/apply/template/list` | 申请中心模板列表 | `admin_required` | `COMPLEX` | `xhy_apply_template`, `xhy_oa_template`, `xhy_process_template` ... | [✨ LLM](docs/c9701c383671f261.md) |
| `POST` | `/admin/apply/template/save` | 新增或编辑申请中心模板 | `admin_required` | `COMPLEX` | `xhy_apply_template` | [✨ LLM](docs/0e9f84041525f9d4.md) |
| `POST` | `/admin/apply/template/online` | 启用/停用申请中心模板 | `admin_required` | `BRANCHED` | `xhy_apply_template` | [✨ LLM](docs/2b504229622739e3.md) |
| `POST` | `/admin/apply/template/delete` | 删除申请中心模板 | `admin_required` | `BRANCHED` | `xhy_apply_template` | [✨ LLM](docs/336a68bd0205b0d8.md) |
| `POST` | `/admin/apply/template/move` | 申请中心模板排序 | `admin_required` | `COMPLEX` | `xhy_apply_template`, `xhy_oa_template`, `xhy_process_template` ... | [✨ LLM](docs/275b352b9825d9a2.md) |
| `GET` | `/admin/apply/template/applyEnableTemplates` | 获取可申请的模板 | `admin_required` | `SIMPLE_CRUD` | `xhy_apply_template` | [✨ LLM](docs/aeadf6167c04902e.md) |

## AdminBackupController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/backup/allBackUp` | 全量数据备份 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/522de4d52359973c.md) |
| `POST` | `/admin/backup/backUpDataNum` | 获取待导出的数据量 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `xhy_user` | [✨ LLM](docs/ec87ae97ea684291.md) |

## AdminCdnDomainController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/cdnDomain/getAvailableDomain` |  | `public_ignore_path` | `BRANCHED` | `zp_cdn_domain` | [✨ LLM](docs/65795138dbe37d37.md) |

## AdminCertAuditController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/certAudit/list` |  | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_form`, `xhy_process_template` ... | [✨ LLM](docs/5728804a7ccfaad8.md) |
| `GET` | `/admin/certAudit/getByCertId` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_cert_audit` | [✨ LLM](docs/6fee5749a46dbce4.md) |
| `POST` | `/admin/certAudit/create` |  | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_point_relation` | [✨ LLM](docs/f00fc819a98f0762.md) |
| `POST` | `/admin/certAudit/update` |  | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_point_relation` | [✨ LLM](docs/6547d52db154b71a.md) |
| `POST` | `/admin/certAudit/delete` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_cert_audit` | [✨ LLM](docs/2364d05b779d1077.md) |

## AdminCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/cert/certList` | 证书模板列表 | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_point_relation`, `zp_cert` | [✨ LLM](docs/f8f4da8f6e2fde8c.md) |
| `GET` | `/admin/cert/certListWithPageImg` | 获取有底板的证书列表，用于批量出证 | `admin_required` | `SIMPLE_CRUD` | `zp_cert`, `zp_cert_page` | [✨ LLM](docs/5b5854eab2cf3ccb.md) |
| `POST` | `/admin/cert/updateMemberCertImg` | 修改会员证书的证书图片，批量出证调用 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/4590f27fbf704dc2.md) |
| `GET` | `/admin/cert/getMemberCertsByCertId` | 根据shId 和 certId 查询某一类会员证书，用于批量出证 | `admin_required` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/be3f5f6af5f29d11.md) |
| `GET` | `/admin/cert/certAutoImg/generate` | 根据证书类型批量出证 | `admin_required` | `COMPLEX` | `xhy_cert_auto_gen_record`, `zp_member_cert` | [✨ LLM](docs/df94cbbc0453f69d.md) |
| `GET` | `/admin/cert/certAutoImg/generateById` | 根据证书id批量出证（当前仅支持同种类证书批量） | `admin_required` | `COMPLEX` | `xhy_cert_auto_gen_record`, `zp_member_cert` | [✨ LLM](docs/10695b31b90f0fee.md) |
| `GET` | `/admin/cert/certAutoImg/record` | 批量出证记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_cert_auto_gen_record`, `zp_cert` | [✨ LLM](docs/26f9673818ea6714.md) |
| `GET` | `/admin/cert/certListWithLevel` | 带有等级的人员证书列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field`, `zp_cert` | [✨ LLM](docs/f827812cdefa824a.md) |
| `GET` | `/admin/cert/templateDetail` | 证书模板详情 | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/908cc66cd372b93e.md) |
| `POST` | `/admin/cert/createCert` | 创建证书模板 | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/91b8f63ac94af4bd.md) |
| `POST` | `/admin/cert/updateCert` | 编辑证书模板 | `admin_required` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` ... | [✨ LLM](docs/6486a14d0a3d3e58.md) |
| `POST` | `/admin/cert/updateCertDirectoryShow` | 修改模板是否展示在名录 | `admin_required` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` | [✨ LLM](docs/086a881140faef1f.md) |
| `POST` | `/admin/cert/updateCertSearchShow` | 修改模板是否可对外查询（官网/小程序证书查询总开关） | `admin_required` | `BRANCHED` | `zp_cert` | [✨ LLM](docs/3053def9f1725356.md) |
| `GET` | `/admin/cert/classificationFieldCandidates` | 证书分类可配置的列表字段（分类下各模板字段的交集） | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field`, `zp_cert` | [✨ LLM](docs/9614f720741527e1.md) |
| `GET` | `/admin/cert/classificationFields` | 证书分类已配置的列表字段 | `admin_required` | `SIMPLE_CRUD` | `xhy_cert_classification_field` | [✨ LLM](docs/bff05728c661144e.md) |
| `POST` | `/admin/cert/classificationFields` | 保存证书分类列表字段配置（覆盖式） | `admin_required` | `COMPLEX` | `xhy_cert_classification_field`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/a5b40e5b0c45668a.md) |
| `POST` | `/admin/cert/copyCert` | 复制证书模板 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/4a2e63e3f3760439.md) |
| `POST` | `/admin/cert/deleteCert` | 删除证书模板 | `admin_required` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` ... | [✨ LLM](docs/375516fb4d130f7c.md) |
| `GET` | `/admin/cert/judgeCertIsRedundant` |  | `admin_required` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/fce0c6688fb39b49.md) |
| `GET` | `/admin/cert/staticFields` | 可添加的默认字段列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/7fc9d17ab78b88c1.md) |
| `GET` | `/admin/cert/permitListWithMemberInfo` | 获取证书字段，包含会员信息结果集映射（memberId 与 offerId 二选一，任职证书传 offerId） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/bb960406a0beea2c.md) |
| `GET` | `/admin/cert/permitListWithDeclareInfo` | 获取证书字段，包含项目申报预填（会员答案 + 申报特殊字段 + 提交人所属） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/1d81461131957eb1.md) |
| `POST` | `/admin/cert/batchGenCertQrCode` | 批量生成证书二维码 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_member_cert` | [✨ LLM](docs/87802f0cebad6973.md) |
| `POST` | `/admin/cert/createMemberCert` | 添加证书 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/47cf3fccda255804.md) |
| `GET` | `/admin/cert/getCertQrCode` |  | `admin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/bcb05ca2a7e28dfd.md) |
| `POST` | `/admin/cert/updateMemberCert` | 修改会员证书 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/68b3d60d891b3b8b.md) |
| `POST` | `/admin/cert/memberCertOnline` | 证书上下线 | `admin_required` | `BRANCHED` | `zp_member_cert` | [✨ LLM](docs/70236aea12e43258.md) |
| `GET` | `/admin/cert/genCertQrCode` |  | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_member_cert` | [✨ LLM](docs/fd59c92a8a64946b.md) |
| `POST` | `/admin/cert/deleteMemberCert` | 删除证书 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/76a3c132fb5f3677.md) |
| `POST` | `/admin/cert/deleteMemberCerts` | 批量删除证书 | `admin_required` | `COMPLEX` | `zp_member_cert` | [✨ LLM](docs/f164f0ea6b0a60ec.md) |
| `POST` | `/admin/cert/batchDeleteMemberCertImg` | 批量删除会员证书图片 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/6a1b3676571011c2.md) |
| `POST` | `/admin/cert/batchOnlineMemberCert` | 证书批量上下线 | `admin_required` | `SIMPLE_CRUD` | `zp_member_cert` | [✨ LLM](docs/320eade0359ac752.md) |
| `POST` | `/admin/cert/batchInvalidMemberCert` | 证书批量作废 | `admin_required` | `SIMPLE_CRUD` | `zp_member_cert` | [✨ LLM](docs/12807bf6c05b8d72.md) |
| `POST` | `/admin/cert/batchNoticeRecipients` | 批量通知接收人 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/9d7eed2773ac5c7c.md) |
| `GET` | `/admin/cert/genUserCardInfoQrCode` | 获取名片小程序码（memberId 与 offerId 二选一，任职场景传 offerId） | `admin_required` | `COMPLEX` | `xhy_member_offer`, `xhy_user`, `zp_chamber` ... | [✨ LLM](docs/4ee7271b5ef65f45.md) |
| `POST` | `/admin/cert/batchGenNo` | 批量生成证书编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/0196c8b32ab23fb9.md) |
| `GET` | `/admin/cert/getCardQrCode` | 获取名片小程序码 | `admin_required` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` ... | [✨ LLM](docs/db3d5bc03b9e5e23.md) |
| `GET` | `/admin/cert/memberCerts` | 会员证书列表 | `admin_required` | `COMPLEX` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/5d287469a5584362.md) |
| `GET` | `/admin/cert/memberViewCerts` | 会员视图-会员关联证书列表（单位/个人 tab，按证书所属） | `admin_required` | `COMPLEX` | `xhy_member`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/b2ef063ac31f4169.md) |
| `GET` | `/admin/cert/memberViewCertDetail` | 会员视图-会员关联证书只读详情（归属与列表一致） | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/4ad4953cd86b7421.md) |
| `POST` | `/admin/cert/searchMemberCerts` | 证书列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/d97de5a47cc2cbdd.md) |
| `POST` | `/admin/cert/syncMemberExpireTime` | 更新会员证到期时间 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_member` ... | [✨ LLM](docs/786c453c7ee0277d.md) |
| `GET` | `/admin/cert/getCertLevelsByCertId` | 根据证书id获取证书的所有等级 | `admin_required` | `BRANCHED` | `xhy_form_field`, `zp_cert` | [✨ LLM](docs/05cdca5acff5142e.md) |
| `POST` | `/admin/cert/updateCertFee` | 更新证书费用 | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_cert` | [✨ LLM](docs/b6666b06063e1f0a.md) |
| `GET` | `/admin/cert/certDetail` | 证书详情带答案 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/3169d4dc5510e3bd.md) |
| `GET` | `/admin/cert/certMultiTypes` | 多模板类型 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/b486a2e8977fa31d.md) |
| `GET` | `/admin/cert/noticeList` | 首页待办，资质过期提醒列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/6f3a27ae1bdebf99.md) |
| `POST` | `/admin/cert/importMemberCertPreview` |  | `admin_required` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` | [✨ LLM](docs/780b6f2e1a409568.md) |
| `POST` | `/admin/cert/importExcelData` |  | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a0bf81f2c2ff8613.md) |
| `GET` | `/admin/cert/getCertExcel` |  | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/c9660c85aad0b211.md) |
| `GET` | `/admin/cert/ownerList` | 证书所属列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/7d085a284691c5cd.md) |
| `GET` | `/admin/cert/receiverList` | 证书接收人列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/6fd382d883f7b47f.md) |
| `GET` | `/admin/cert/auditList` | 证书审核列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member_cert_change`, `xhy_process` ... | [✨ LLM](docs/1bf6fab851adcb11.md) |
| `POST` | `/admin/cert/certAudit` | 审核证书 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/4736652af15d3661.md) |
| `POST` | `/admin/cert/batchAudit` | 批量审核证书 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/aa45af5e97bc412b.md) |
| `GET` | `/admin/cert/auditDetail` | 证书审核详情 | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_cert_change_result`, `xhy_form_field` ... | [✨ LLM](docs/49fbe5e511c54aa9.md) |
| `GET` | `/admin/cert/getDefaultCert` |  | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/9452ecf5263f9a95.md) |
| `POST` | `/admin/cert/updateDefaultCert` |  | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_member_cert` | [✨ LLM](docs/771d0e4212ec259d.md) |
| `GET` | `/admin/cert/exportMemberCert` | 证书导出 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `zp_cert` ... | [✨ LLM](docs/648d87d664451bfd.md) |
| `POST` | `/admin/cert/updatePermitLevels` | 修改证书等级信息 | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_cert` | [✨ LLM](docs/0625c2341ffe5bb7.md) |
| `GET` | `/admin/cert/getCertLevelPages` | 获取证书等级对应的page | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/76e45f2a31c703c7.md) |
| `GET` | `/admin/cert/getMemberByMcId` | 根据证书id获取对应会员的信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/523c024c9f290f71.md) |
| `POST` | `/admin/cert/exportCertImage` | 导出证书图片 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/fd5aa563e26d10da.md) |
| `POST` | `/admin/cert/batchCreateMemberCert` | 批量生成会员证 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/5521618c4f4f4d99.md) |
| `GET` | `/admin/cert/applyRecords` | 证书申领记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_cert_apply`, `xhy_ship_address`, `zp_member_cert` | [✨ LLM](docs/cf520cca537f926a.md) |
| `POST` | `/admin/cert/updateExpressNo` | 发货，更新快递单号 | `admin_required` | `BRANCHED` | `xhy_cert_apply` | [✨ LLM](docs/0088f614b4bd424b.md) |
| `GET` | `/admin/cert/certPdf` | 获取证书pdf版 | `admin_required` | `COMPLEX` | `zp_member_cert` | [✨ LLM](docs/0611324d77cc76a4.md) |
| `POST` | `/admin/cert/batchUpdateCertFields` | 批量修改证书的字段内容（超管、技术支持可用） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/b9da3af86779a60f.md) |

## AdminChamberAdminController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/chamber_admin/saveCache` |  | `admin_required` | `COMPLEX` | `xhy_cache` | [✨ LLM](docs/c53e844fdba03c27.md) |
| `GET` | `/admin/chamber_admin/searchCache` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/df79078cab5418b8.md) |
| `POST` | `/admin/chamber_admin/removeCache` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/9e133b58fd66e652.md) |
| `POST` | `/admin/chamber_admin/checkMobile` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_user`, `zp_chamber` | [✨ LLM](docs/842eeb871f09ace8.md) |
| `POST` | `/admin/chamber_admin/logout` |  | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/16958fa8580fb8f7.md) |
| `POST` | `/admin/chamber_admin/loginByVerifyCode` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/b7f518fa2c39b9ff.md) |
| `POST` | `/admin/chamber_admin/login` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/f2da485a88561e03.md) |
| `GET` | `/admin/chamber_admin/opLogs` |  | `admin_required` | `SIMPLE_CRUD` | `zp_admin_op_log` | [✨ LLM](docs/cbf61c8dd9bb426a.md) |
| `GET` | `/admin/chamber_admin/getAdminByUserId` | 获取当前人员的管理员信息 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/2784808ff8316073.md) |
| `POST` | `/admin/chamber_admin/switchIdentity` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/8e00af947d6d0ba9.md) |
| `GET` | `/admin/chamber_admin/adminList` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/d09b491399c73a76.md) |
| `POST` | `/admin/chamber_admin/updateAdmin` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/1a44391442837291.md) |
| `POST` | `/admin/chamber_admin/refreshAppKey` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_user` | [✨ LLM](docs/79be26940f450621.md) |

## AdminChamberAuditController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/chamber_audit/GetChamberAuditList` | 获取审核列表 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_audit` | [✨ LLM](docs/07a34cb1e2b81182.md) |
| `GET` | `/admin/chamber_audit/audit` | 审核status -1未通过 0未审核 1审核通过 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/899e250f80305fe4.md) |
| `GET` | `/admin/chamber_audit/detail` | 获取审核详情 | `admin_required` | `BRANCHED` | `zp_chamber_audit` | [✨ LLM](docs/8f6e798ea66f476e.md) |
| `GET` | `/admin/chamber_audit/userList` | 获取入驻企业列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/c1ef769e90b6a88e.md) |
| `POST` | `/admin/chamber_audit/import` | 导入入驻企业 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/e2efba90c604f2ba.md) |
| `POST` | `/admin/chamber_audit/import_preview` | 预览导入入驻企业 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_classification`, `xhy_global_config` ... | [✨ LLM](docs/77d2dbb9764ad04c.md) |
| `POST` | `/admin/chamber_audit/addUser` | 添加入驻企业 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/ba6f029fecebad11.md) |
| `POST` | `/admin/chamber_audit/updateUser` | 修改入驻企业 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/e84b932dcb8bf8ae.md) |

## AdminChamberBranchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/chamber_branch/list` | 获取分支机构列表，无分页 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification`, `zp_chamber_branch` | [✨ LLM](docs/cb8bc0be942ca277.md) |
| `GET` | `/admin/chamber_branch/listWithOutSettledChamber` | 获取不包含入驻商会的分支机构列表，分页 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification`, `zp_chamber_branch` | [✨ LLM](docs/d775c2ed93baaefe.md) |
| `GET` | `/admin/chamber_branch/settleList` | 获取入驻商会的列表，分页 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/2fe77e2b7a99344c.md) |
| `POST` | `/admin/chamber_branch/update` | 修改分支机构 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_form_answer`, `xhy_global_form_config` ... | [✨ LLM](docs/6e382d9f1b0efb40.md) |
| `GET` | `/admin/chamber_branch/detail` | 获取分支机构详情 | `admin_required` | `COMPLEX` | `xhy_classification`, `zp_chamber_branch`, `zp_supply_demand_tag` | [✨ LLM](docs/fc364ae31919fa44.md) |
| `GET` | `/admin/chamber_branch/committeeHomeCode` | 生成专委会主页码，扫码打开该专委会小程序主页 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/e3dc4357309ccf3f.md) |
| `POST` | `/admin/chamber_branch/add` | 添加分支机构 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_chamber_branch`, `zp_supply_demand_tag` | [✨ LLM](docs/ae0e400525f4d6bf.md) |
| `POST` | `/admin/chamber_branch/delete` | 删除分支机构 | `admin_required` | `COMPLEX` | `xhy_member`, `zp_chamber`, `zp_chamber_branch` ... | [✨ LLM](docs/25231deca98a6019.md) |
| `POST` | `/admin/chamber_branch/move` | 上下移 | `admin_required` | `COMPLEX` | `zp_chamber_branch` | [✨ LLM](docs/10004f5236d07742.md) |
| `POST` | `/admin/chamber_branch/upline` | 分支机构上/下线（撤销对外展示/恢复） | `admin_required` | `COMPLEX` | `zp_chamber_branch` | [✨ LLM](docs/bb020ccaf21aa890.md) |

## AdminChamberConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/chamberConfig/globalConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/c74ce41a7914b00e.md) |
| `GET` | `/admin/chamberConfig/formConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/2d634e51ae806676.md) |
| `GET` | `/admin/chamberConfig/processConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_process_config` | [✨ LLM](docs/ad8f3c0be9ca4e8b.md) |
| `POST` | `/admin/chamberConfig/updateProcessConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_process_config` | [✨ LLM](docs/e4913bd5707d6ed7.md) |
| `POST` | `/admin/chamberConfig/updateGlobalConfig` |  | `admin_required` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/e179183d22b6b711.md) |
| `GET` | `/admin/chamberConfig/scoreConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_score_config` | [✨ LLM](docs/9b82a8fae0825045.md) |
| `POST` | `/admin/chamberConfig/updateScoreConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_score_config` | [✨ LLM](docs/cbb801480a2d4da2.md) |
| `GET` | `/admin/chamberConfig/minaStyleConfig` | 获取小程序配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_mina_style_config` | [✨ LLM](docs/f7291420f7fccfe2.md) |
| `POST` | `/admin/chamberConfig/updateMinaStyleConfig` | 更新小程序配置 | `admin_required` | `BRANCHED` | `xhy_mina_style_config` | [✨ LLM](docs/3d11114767813235.md) |
| `GET` | `/admin/chamberConfig/phoneListConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_phone_list_config` | [✨ LLM](docs/43e7198661047480.md) |
| `POST` | `/admin/chamberConfig/updatePhoneListConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_phone_list_config` | [✨ LLM](docs/190b2087f1227b72.md) |
| `GET` | `/admin/chamberConfig/offerApplyBranchConfig` | 申请所属/机构可选范围配置 | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_chamber_branch` | [✨ LLM](docs/d2cb79f275892dc7.md) |
| `POST` | `/admin/chamberConfig/updateOfferApplyBranchConfig` | 更新申请所属/机构可选范围配置 | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_chamber_branch` | [✨ LLM](docs/a14bb8dfea4af752.md) |
| `POST` | `/admin/chamberConfig/updateOfferApplyPayedTo` | 更新任职申请的会籍缴费限制（payedTo 为空表示清除限制） | `admin_required` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/643d28b6ddb40708.md) |

## AdminChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/chamber/detail` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_role_routing` ... | [✨ LLM](docs/26538955634cf0a0.md) |
| `GET` | `/admin/chamber/detail_mini` |  | `public_ignore_path` | `BRANCHED` | `zp_chamber`, `zp_wx_mp_authorize` | [✨ LLM](docs/86ecd8e21ac5e32d.md) |
| `GET` | `/admin/chamber/get_wxacode` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/52019431188f082c.md) |
| `POST` | `/admin/chamber/update_address` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/4586f7e7d08d1568.md) |
| `GET` | `/admin/chamber/createNewWxacode` |  | `admin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/bae9e05c77af16dc.md) |
| `GET` | `/admin/chamber/chamberList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/3ace23f386ac87f5.md) |
| `POST` | `/admin/chamber/saveChamberDiscount` |  | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_chamber_discount` | [✨ LLM](docs/8e2bf96f87250153.md) |
| `GET` | `/admin/chamber/getChamberDiscount` | 获取报名折扣配置 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_discount` | [✨ LLM](docs/eec9167dc36e1f5e.md) |
| `GET` | `/admin/chamber/version` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/ec61d471e318730a.md) |
| `GET` | `/admin/chamber/contact/detail` |  | `admin_required` | `COMPLEX` | `zp_chamber_contact` | [✨ LLM](docs/138e4ab62080c7f9.md) |
| `POST` | `/admin/chamber/updateContact` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_contact` | [✨ LLM](docs/979de7567d136891.md) |
| `GET` | `/admin/chamber/payInfo` |  | `admin_required` | `BRANCHED` | `zp_pay_mch` | [✨ LLM](docs/d7ffe0df5019dd32.md) |
| `GET` | `/admin/chamber/getMBPayInfo` |  | `admin_required` | `SIMPLE_CRUD` | `zp_pay_mch` | [✨ LLM](docs/3fc0acb041efc04a.md) |
| `GET` | `/admin/chamber/getCorporateAccount` |  | `admin_required` | `SIMPLE_CRUD` | `zp_corporate_account` | [✨ LLM](docs/3e397c728e3787d1.md) |
| `POST` | `/admin/chamber/updateBaseConfig` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/b463785dd967da86.md) |
| `POST` | `/admin/chamber/getBaseInfo` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/4100e0bfaaa91874.md) |

## AdminChamberSessionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/chamberSession/create` | 创建届 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_session_setting` | [✨ LLM](docs/7b407b06dc530dcb.md) |
| `GET` | `/admin/chamberSession/list` | 获取届列表，分页 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_session_setting` | [✨ LLM](docs/e281e5fb2fb07f98.md) |
| `POST` | `/admin/chamberSession/update` | 修改届 | `admin_required` | `BRANCHED` | `zp_chamber_session_setting` | [✨ LLM](docs/09f3611a9c2334f8.md) |
| `POST` | `/admin/chamberSession/delete` | 删除届 | `admin_required` | `BRANCHED` | `zp_chamber_session_setting` | [✨ LLM](docs/d04f508cfaa500af.md) |
| `GET` | `/admin/chamberSession/members` | 获取某届的会员，分页 | `admin_required` | `SIMPLE_CRUD` | `zp_member_session` | [✨ LLM](docs/42a5e09267d3c087.md) |
| `POST` | `/admin/chamberSession/changeSession` | 发起换届 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_chamber_session_setting` ... | [✨ LLM](docs/78940cb0da725cc3.md) |
| `POST` | `/admin/chamberSession/addSession` | 添加一个历届会员 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/dc538051ef839a99.md) |
| `POST` | `/admin/chamberSession/updateSessionNote` | 修改历届备注 | `admin_required` | `BRANCHED` | `zp_member_session` | [✨ LLM](docs/14aa91241cc498ea.md) |
| `POST` | `/admin/chamberSession/deleteSession` | 删除一个历届会员及其拓展字段信息 | `admin_required` | `BRANCHED` | `zp_member_session` | [✨ LLM](docs/54a9991f769701ae.md) |
| `POST` | `/admin/chamberSession/updateSession` | 修改一个历届会员的固定字段信息 | `admin_required` | `BRANCHED` | `zp_member_session` | [✨ LLM](docs/6eb95f5502337737.md) |
| `GET` | `/admin/chamberSession/sessionDetail` | 获取历届会员详情 | `admin_required` | `BRANCHED` | `zp_member_session` | [✨ LLM](docs/62bebef6d7453f3a.md) |
| `POST` | `/admin/chamberSession/importPreview` | 导入历届会员前的预检 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/3577ece0a4a569fc.md) |
| `POST` | `/admin/chamberSession/import` | 导入历届会员 | `admin_required` | `BRANCHED` | `zp_member_session` | [✨ LLM](docs/6b8c3df429fbfcf2.md) |
| `GET` | `/admin/chamberSession/exportMemberSession` | 导出历届会员 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_member_session` | [✨ LLM](docs/232dacc34c31891d.md) |

## AdminChangeApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/changeApply/list` | 申请变更列表 | `admin_required` | `COMPLEX` | `xhy_change_apply` | [✨ LLM](docs/b91b9ec7379d664b.md) |
| `POST` | `/admin/changeApply/config` | 申请变更配置 changeType: 1 变更负责人 2 变更分支机构 3 变更职务 | `admin_required` | `BRANCHED` | `xhy_change_apply_config` | [✨ LLM](docs/c4257773703af288.md) |
| `POST` | `/admin/changeApply/getConfig` | 配置信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_change_apply_config` | [✨ LLM](docs/7e6b0ab0f57d016a.md) |
| `GET` | `/admin/changeApply/detail` | 变更申请详情 | `admin_required` | `COMPLEX` | `xhy_change_apply`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/89b62ddd2cc5b768.md) |

## AdminCheckUtilController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/activity_checkImg/getwxacode_preserve` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_wxacode`, `zp_chamber` | [✨ LLM](docs/ea9d954d127d0853.md) |
| `GET` | `/admin/activity_checkImg/getwxacode` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_wxacode` | [✨ LLM](docs/26b42eb2f0c99c91.md) |
| `GET` | `/admin/activity_checkImg/getcollectcode` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_wxacode` | [✨ LLM](docs/1f5d079e4ecdcfd3.md) |
| `GET` | `/admin/activity_checkImg/getcollectcode_preserve` |  | `admin_required` | `COMPLEX` | `zp_activity_wxacode`, `zp_chamber` | [✨ LLM](docs/67c3c63d6f032864.md) |

## AdminClassificationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/classification/getList` | 获取分类标签 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/965f01305ce57eca.md) |
| `POST` | `/admin/classification/addOne` | 添加分类标签 | `admin_required` | `BRANCHED` | `xhy_classification` | [✨ LLM](docs/faa75d5eae0e5e05.md) |
| `POST` | `/admin/classification/updateOne` | 修改分类标签 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/bb6e421b87a9ebad.md) |
| `POST` | `/admin/classification/deleteOne` | 删除分类标签 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/6522b244a2f0159a.md) |
| `POST` | `/admin/classification/move` | 上移下移 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/71a262b87b6eeeda.md) |
| `POST` | `/admin/classification/updateShowState` | 修改是否展示状态 | `admin_required` | `BRANCHED` | `xhy_classification` | [✨ LLM](docs/433b2826aef6d32f.md) |
| `GET` | `/admin/classification/sortByWord` | 根据分类名排序 | `admin_required` | `BRANCHED` | `xhy_classification` | [✨ LLM](docs/7aceb32edcb85f78.md) |
| `POST` | `/admin/classification/isShow` | 切换标签是否显示 | `admin_required` | `BRANCHED` | `xhy_classification` | [✨ LLM](docs/eac676d856991c5d.md) |
| `GET` | `/admin/classification/getClassificationDataSource` | 数据源选择分类 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/6ab2b2df042668f0.md) |
| `GET` | `/admin/classification/tagTree` | 获取分类树（一级+二级） | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/81ae9117f0673a22.md) |

## AdminCommentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/comment/list` | 评论列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/41efd5d70e6bc6b0.md) |
| `POST` | `/admin/comment/onShow` | 评论上下线 | `admin_required` | `BRANCHED` | `zp_comment` | [✨ LLM](docs/6950040acff9f774.md) |
| `POST` | `/admin/comment/delete` | 评论删除 | `admin_required` | `COMPLEX` | `zp_comment` | [✨ LLM](docs/f739da94dbf072c8.md) |
| `GET` | `/admin/comment/albumComments` | 相册评论列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_user`, `zp_album_photo`, `zp_comment` | [✨ LLM](docs/52955a51519888a5.md) |
| `GET` | `/admin/comment/showType` | 评论展示配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/aa3312b8cb520419.md) |
| `GET` | `/admin/comment/auditList` | 评论审核列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/25de171f51b22f3e.md) |
| `GET` | `/admin/comment/getSubjectDetail` | 查询主体详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/352cb0d43f46addd.md) |

## AdminCommitteeActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/committeeActivity/list` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_stage` ... | [✨ LLM](docs/347568c4ced4512d.md) |
| `GET` | `/admin/committeeActivity/myList` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_stage_instance` ... | [✨ LLM](docs/426bec9c85e60a4d.md) |
| `POST` | `/admin/committeeActivity/add` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_form` ... | [✨ LLM](docs/293abc383aef2c97.md) |
| `POST` | `/admin/committeeActivity/applyDraft/save` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_form` ... | [✨ LLM](docs/87af43f345c26c8a.md) |
| `GET` | `/admin/committeeActivity/applyForm` |  | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_committee_activity`, `xhy_committee_activity_topic` ... | [✨ LLM](docs/c89aaa25d1cc3533.md) |
| `GET` | `/admin/committeeActivity/detail` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_setting_template`, `xhy_committee_activity` ... | [✨ LLM](docs/a604b4e6dde8020b.md) |
| `POST` | `/admin/committeeActivity/activityDraft` |  | `admin_required` | `COMPLEX` | `xhy_activity_setting_template`, `xhy_apply_field`, `xhy_classification` ... | [✨ LLM](docs/a1df57b770c38bd9.md) |
| `POST` | `/admin/committeeActivity/activityCreate` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_activity_setting_template` ... | [✨ LLM](docs/2b7e70651080f16f.md) |
| `POST` | `/admin/committeeActivity/delete` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_stage_instance` | [✨ LLM](docs/06e407c74524a340.md) |

## AdminCommitteeActivityTopicController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/committeeActivityTopic/list` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_stage_instance_task_snapshot` ... | [✨ LLM](docs/2fe594aabf005844.md) |
| `GET` | `/admin/committeeActivityTopic/detail` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_form_field` ... | [✨ LLM](docs/be8c63a79e3b7913.md) |
| `POST` | `/admin/committeeActivityTopic/save` |  | `admin_required` | `COMPLEX` | `xhy_activity_setting_template`, `xhy_committee_activity_topic` | [✨ LLM](docs/001202e9c41cb2ac.md) |
| `POST` | `/admin/committeeActivityTopic/publish` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity_topic`, `xhy_form_field`, `xhy_stage` ... | [✨ LLM](docs/c16faec34cb9d4ef.md) |
| `POST` | `/admin/committeeActivityTopic/delete` |  | `admin_required` | `COMPLEX` | `xhy_committee_activity`, `xhy_committee_activity_topic`, `xhy_stage` ... | [✨ LLM](docs/0e6e5f36d1295d00.md) |

## AdminCommonMenuController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/commonMenu/config` |  | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_route`, `xhy_route_package` ... | [✨ LLM](docs/9d7921d21aa68dd4.md) |
| `POST` | `/admin/commonMenu/config` |  | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_route`, `xhy_route_package` ... | [✨ LLM](docs/334cd8fa6daeb09b.md) |

## AdminCompanyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/company/list` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/9249b39452c69e63.md) |

## AdminCompanyPartyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/companyParty/list` | 党支部列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_company_party`, `xhy_user` | [✨ LLM](docs/ae3198a74757bea3.md) |
| `POST` | `/admin/companyParty/create` | 党支部创建 | `admin_required` | `SIMPLE_CRUD` | `xhy_company_party` | [✨ LLM](docs/1729c955974d46e6.md) |
| `POST` | `/admin/companyParty/update` | 党支部更新 | `admin_required` | `BRANCHED` | `xhy_company_party` | [✨ LLM](docs/1e55b8deeb3a7a38.md) |
| `POST` | `/admin/companyParty/delete` | 党支部删除 | `admin_required` | `BRANCHED` | `xhy_company_party` | [✨ LLM](docs/587fbfe2071a8b84.md) |
| `GET` | `/admin/companyParty/findPartyUsers` | 查看某单位下的党员信息 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/55cd5f4b58c8a6de.md) |

## AdminCompanyShowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/companyShow/list` | 企业展示列表 | `admin_required` | `SIMPLE_CRUD` | `zp_article_interactive`, `zp_company_show` | [✨ LLM](docs/71e6d1cb125685e6.md) |
| `GET` | `/admin/companyShow/detail` | 企业展示详情 | `admin_required` | `BRANCHED` | `zp_company_show` | [✨ LLM](docs/985c0210f8bd1e0e.md) |
| `POST` | `/admin/companyShow/create` | 创建企业展示 | `admin_required` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/10da54589df269f9.md) |
| `POST` | `/admin/companyShow/update` | 更新企业展示 | `admin_required` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/27ed26c8732cb4a2.md) |
| `POST` | `/admin/companyShow/audit` | 审核企业展示 | `admin_required` | `BRANCHED` | `zp_company_show` | [✨ LLM](docs/3d333a4cadd42425.md) |
| `POST` | `/admin/companyShow/online` | 上下线企业展示 | `admin_required` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/2eee8088c5e54683.md) |
| `POST` | `/admin/companyShow/delete` | 删除企业展示 | `admin_required` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/b7954ad92d868d7a.md) |
| `POST` | `/admin/companyShow/move` | 移动企业展示 | `admin_required` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/681f2b1234a17c8e.md) |

## AdminContinueEducationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/continueEducation/list` | 获取继续教育列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_continue_education` | [✨ LLM](docs/58b36a8c764c080c.md) |
| `GET` | `/admin/continueEducation/detail` | 获取继续教育详情 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_point_relation` ... | [✨ LLM](docs/d595aa27402503ea.md) |
| `POST` | `/admin/continueEducation/add` | 新增继续教育 | `admin_required` | `COMPLEX` | `xhy_continue_education`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/e9d75e500fd09d61.md) |
| `POST` | `/admin/continueEducation/update` | 更新继续教育 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/c7436b899cba4d01.md) |
| `POST` | `/admin/continueEducation/delete` | 删除继续教育 | `admin_required` | `COMPLEX` | `xhy_continue_education`, `xhy_sign_up_info` | [✨ LLM](docs/3c6d6acb3d071443.md) |
| `POST` | `/admin/continueEducation/online` | 上下线继续教育 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_point_relation` ... | [✨ LLM](docs/f3c32232bba9d86d.md) |
| `GET` | `/admin/continueEducation/packageList` | 套餐列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_training_package` | [✨ LLM](docs/2ce5c3f4bc267c7b.md) |
| `GET` | `/admin/continueEducation/packageDetail` | 套餐详情 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_fee`, `xhy_training_package` ... | [✨ LLM](docs/e93c61f332f80b4c.md) |
| `POST` | `/admin/continueEducation/package/add` | 新增套餐 | `admin_required` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info`, `xhy_training_package` | [✨ LLM](docs/2bc40cdd67c43789.md) |
| `POST` | `/admin/continueEducation/package/update` | 更新套餐 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/c4e4741cb5ca5262.md) |
| `POST` | `/admin/continueEducation/package/delete` | 删除套餐 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_fee`, `xhy_sign_up_user` ... | [✨ LLM](docs/bc7b00a69043d636.md) |
| `POST` | `/admin/continueEducation/createCourse` | 创建培训课程 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/a36c66d16e6d29c4.md) |
| `POST` | `/admin/continueEducation/updateCourse` | 编辑培训课程 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/85b0e3999b313449.md) |
| `POST` | `/admin/continueEducation/createExamination` | 创建考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/f66abfaffd7ef36c.md) |
| `POST` | `/admin/continueEducation/updateExamination` | 更新考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_exercise` ... | [✨ LLM](docs/851ad81be7213621.md) |
| `GET` | `/admin/continueEducation/courseList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_training_course` | [✨ LLM](docs/c2ac4146e26544ae.md) |
| `GET` | `/admin/continueEducation/examList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_examination` | [✨ LLM](docs/8fef11465e3d45d5.md) |
| `POST` | `/admin/continueEducation/signUserList` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/510da56bf2fd34f5.md) |
| `POST` | `/admin/continueEducation/exportSignUserList` | 导出继续教育报名列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/bde69cb4fe860421.md) |
| `GET` | `/admin/continueEducation/getExamResultList` |  | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/df69b8204d3fe7cb.md) |
| `POST` | `/admin/continueEducation/batchCreateCert` | 批量发证 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_auto_gen_record`, `xhy_company` ... | [✨ LLM](docs/b00e602d397a4269.md) |

## AdminCosInfoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/CosInfo/insertCosInfo` |  | `public_ignore_path` | `BRANCHED` | `zp_cos_info`, `zp_cos_video` | [✨ LLM](docs/198f4da6c02d9582.md) |
| `GET` | `/admin/CosInfo/getVideoList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_cos_video` | [✨ LLM](docs/c40a9a8fc5b9f186.md) |
| `GET` | `/admin/CosInfo/getFileName` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/1744bde28efdd538.md) |
| `GET` | `/admin/CosInfo/getFileInfo` |  | `admin_required` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/f65913e815734cd7.md) |
| `POST` | `/admin/CosInfo/getFileNames` |  | `admin_required` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/b9ec5885fc66a721.md) |
| `GET` | `/admin/CosInfo/getCosFileSize` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/13d606b6b29597b3.md) |
| `GET` | `/admin/CosInfo/getFileListByShId` | 获取所有文件列表resourceType0图片 1视频 2其它 | `admin_required` | `BRANCHED` | `zp_cdn_domain`, `zp_cos_info` | [✨ LLM](docs/6ae2e07ac8985be0.md) |
| `GET` | `/admin/CosInfo/removeCommonlyUsedList` |  | `admin_required` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/2a7832ca09466662.md) |
| `GET` | `/admin/CosInfo/addCommonlyUsedList` |  | `admin_required` | `BRANCHED` | `zp_cos_info` | [✨ LLM](docs/de46bd2c68954905.md) |
| `POST` | `/admin/CosInfo/updateRemark` |  | `admin_required` | `BRANCHED` | `zp_cos_info` | [✨ LLM](docs/62685d107c41300b.md) |

## AdminDailyAnswerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/dailyAnswer/list` | 每日答题列表 | `admin_required` | `COMPLEX` | `zp_activity_wxacode`, `zp_examination`, `zp_examination_result` ... | [✨ LLM](docs/db9743f45b926347.md) |
| `GET` | `/admin/dailyAnswer/detail` | 每日答题考试详情 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` | [✨ LLM](docs/76fc17229e0bf0d5.md) |
| `POST` | `/admin/dailyAnswer/createExamination` | 创建每日答题考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_exercise`, `xhy_form` ... | [✨ LLM](docs/b865b99f8c9bbcd9.md) |
| `POST` | `/admin/dailyAnswer/deleteExamination` | 删除每日答题考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/b7a5c6a50937a863.md) |
| `POST` | `/admin/dailyAnswer/updateExamination` | 编辑每日答题考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_exercise` ... | [✨ LLM](docs/fd1305919a6d5877.md) |
| `POST` | `/admin/dailyAnswer/updatePublishStatus` | 上下线 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` | [✨ LLM](docs/0324e80774c83bf2.md) |
| `GET` | `/admin/dailyAnswer/getExaminationSetting` | 获取考试分数题型设置 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` ... | [✨ LLM](docs/7b5a1a97fb19ca65.md) |
| `GET` | `/admin/dailyAnswer/userRank` | 个人排行 | `admin_required` | `SIMPLE_CRUD` | `xhy_user`, `zp_examination_result` | [✨ LLM](docs/9d59c2fe1d2fa51e.md) |
| `GET` | `/admin/dailyAnswer/userAnswerRecord` | 个人答题记录 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_result` | [✨ LLM](docs/00cf5c682e7c8e4a.md) |
| `GET` | `/admin/dailyAnswer/regionRank` | 地区排行 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/bf796cd695f09f8d.md) |
| `GET` | `/admin/dailyAnswer/exportUserRank` | 导出个人排行 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/3bdf8718f4723038.md) |
| `GET` | `/admin/dailyAnswer/exportRegionRank` | 导出地区排行 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/98ec25eba811a03a.md) |
| `GET` | `/admin/dailyAnswer/questionStat` | 题目准确率统计 | `admin_required` | `COMPLEX` | `xhy_questionnaire_answer`, `zp_examination_result`, `zp_questionnaire_options` ... | [✨ LLM](docs/db87f2071ec7d9d1.md) |
| `GET` | `/admin/dailyAnswer/exportQuestionStat` | 导出题目准确率统计 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `zp_examination` ... | [✨ LLM](docs/623dd01f7a9ba991.md) |
| `GET` | `/admin/dailyAnswer/getSignUpCode` | 获取每日答题二维码 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_exercise`, `zp_activity_wxacode` ... | [✨ LLM](docs/6e67b13fbf8021ae.md) |

## AdminDashboardController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/dashboard/config` | 看板配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/c64acd586497613c.md) |
| `GET` | `/admin/dashboard/memberOverview` | 会员数据总览 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_membership_payment` ... | [✨ LLM](docs/93580adc55bcb93e.md) |
| `GET` | `/admin/dashboard/memberCount` | 分支机构会员数量统计结果 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config`, `xhy_member`, `zp_chamber_branch` | [✨ LLM](docs/0b9506b959febd03.md) |
| `GET` | `/admin/dashboard/memberJobStat` | 职务统计结果 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `zp_job` ... | [✨ LLM](docs/ef168689e6f7c8ed.md) |
| `GET` | `/admin/dashboard/memberAgeStat` | 会龄统计 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config`, `xhy_member` | [✨ LLM](docs/9b7d3f456734932a.md) |
| `GET` | `/admin/dashboard/membershipStat` | 会费统计 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_membership_payment` ... | [✨ LLM](docs/1dcd72efc6d8b356.md) |
| `GET` | `/admin/dashboard/policyStat` | 政治面貌统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/e2a08a22aa5a1293.md) |
| `GET` | `/admin/dashboard/genderStat` | 性别统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/7d99815a0306ea79.md) |
| `GET` | `/admin/dashboard/industryStat` | 行业统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/4817cf6fd37fed67.md) |
| `GET` | `/admin/dashboard/memberRegionStat` | 会员区域统计结果 | `admin_required` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/8ddd3f11844f7e98.md) |
| `GET` | `/admin/dashboard/fieldStat` | 字段统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/4329f5313a8af684.md) |
| `POST` | `/admin/dashboard/formStat` | 表单统计结果（数据看板） | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_stat` | [✨ LLM](docs/f2fb7d68efea4ac2.md) |

## AdminDataSourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/dataSource/getDataSourceOptions` | 获取数据源类型选项 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ba5057799146c5df.md) |
| `GET` | `/admin/dataSource/getDataList` | 获取数据列表 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/34e6edfdbbd4bfc0.md) |
| `GET` | `/admin/dataSource/getDataById` | 根据id获取数据名称 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/76ae87bc1c68ec4c.md) |

## AdminDataSpaceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/dataSpace/data` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/24eb7a50c2afbc51.md) |

## AdminDocumentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/document/list` | 发文列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/acf998d5ca70f37f.md) |
| `GET` | `/admin/document/detail` | 发文详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/772108501a4f8fa7.md) |
| `GET` | `/admin/document/init` | 新建/编辑初始化：模板列表 + 默认模板 + 建议文号 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/7dd83b7e01217c8a.md) |
| `POST` | `/admin/document/save` | 保存发文（草稿/驳回重填暂存） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/da7ba2ab07eede7c.md) |
| `POST` | `/admin/document/submit` | 提交发文（首次提交与驳回重填后重提同一入口） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_template` ... | [✨ LLM](docs/24184251963b5cf6.md) |
| `POST` | `/admin/document/cancel` | 撤回发文（回到草稿） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/fe256df69ef4164a.md) |
| `POST` | `/admin/document/preview` | 预览公文（与出件共用同一套渲染与清洗） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/a9f08b0d3c190d80.md) |
| `GET` | `/admin/document/download` | 下载正式件与附件清单 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/681800e6ab0e6cbd.md) |
| `POST` | `/admin/document/remove` | 删除草稿（发文字号不回收） | `admin_required` | `COMPLEX` | `xhy_official_document` | [✨ LLM](docs/85265c225f5cebdd.md) |
| `GET` | `/admin/document/myRecord` | 我的申请记录（只含本人拟稿） | `admin_required` | `COMPLEX` | `xhy_official_document`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/e353ce2ce8b224af.md) |
| `GET` | `/admin/document/template/list` | 发文模板列表 | `admin_required` | `COMPLEX` | `xhy_official_document_asign_auth`, `xhy_official_document_template` | [✨ LLM](docs/46a0199de154c42d.md) |
| `POST` | `/admin/document/template/save` | 保存发文模板（新增/编辑共用） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/3ee5a54f56cf07e1.md) |
| `POST` | `/admin/document/template/remove` | 删除发文模板（被公文引用时拒绝） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/d17c66f7a60509eb.md) |
| `POST` | `/admin/document/pdf/regenerate` | 重新生成正式件 PDF（已签发且无 PDF 时） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/68dc632d576c4d79.md) |

## AdminDocumentNotifyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/document/notify/asignAuth` | 爱签授权完成回调 | `public_ignore_path` | `BRANCHED` | `xhy_official_document_asign_auth` | [✨ LLM](docs/61516d5066489533.md) |
| `POST` | `/admin/document/notify/asignSeal` | 爱签盖章结果回调 | `public_ignore_path` | `COMPLEX` | `xhy_official_document` | [✨ LLM](docs/e8d48704b8b50ddb.md) |

## AdminDocumentSealController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/document/seal/authInfo` | 爱签授权信息（企业名/经办人/到期实时查爱签） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/92853fb9e3b5bb36.md) |
| `POST` | `/admin/document/seal/authUrl` | 取爱签认证链接 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/1aeafa77d5445e5b.md) |
| `POST` | `/admin/document/seal/authSync` | 兜底同步认证信息（回调没到时手动刷新） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/887f71cc61fc70a1.md) |
| `GET` | `/admin/document/seal/list` | 印章列表（实时查爱签 + 模板引用计数） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/54d8d33b838227c3.md) |
| `POST` | `/admin/document/seal/upload` | 上传印章（png 200×200 ≤1MB） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/6f0f4d5c18000cd5.md) |
| `POST` | `/admin/document/seal/remove` | 删除印章（被模板引用时拒绝） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/8823c55545a8c546.md) |
| `POST` | `/admin/document/seal/submit` | 发起/重新盖章（异步立即返回） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/44bf90a4d5090052.md) |

## AdminDynamicFieldShowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/dynamicFieldShow/selectedFields` | 获取已选字段（带 fieldName 等元数据），location 1 名片 2 名录 | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_static_list_column_config` | [✨ LLM](docs/d15f18712edf292f.md) |
| `POST` | `/admin/dynamicFieldShow/virtualCandidates` | 名录等场景：虚拟字段候选项（非表单字段），与表单字段在「+」弹窗合并；主体由后端 VirtualFieldCandidateProvider 扩展（如证书 subjectType=16） | `admin_required` | `COMPLEX` | `xhy_static_list_column_config` | [✨ LLM](docs/2d60d0e94a3da24e.md) |
| `POST` | `/admin/dynamicFieldShow/addField` | 添加字段  type : 1 个人 2单位 location 1 名片 2 名录 | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_static_list_column_config` | [✨ LLM](docs/5dc6f37d8f1d6d99.md) |
| `POST` | `/admin/dynamicFieldShow/removeField` | 删除字段  type :  1 个人 2单位 location 1 名片 2 名录 | `admin_required` | `BRANCHED` | `xhy_dynamic_field_show` | [✨ LLM](docs/ed48028d8ef5bd68.md) |
| `POST` | `/admin/dynamicFieldShow/markCover` | 标记字段脱敏 | `admin_required` | `BRANCHED` | `xhy_dynamic_field_show` | [✨ LLM](docs/b51d1232dd31ba34.md) |
| `POST` | `/admin/dynamicFieldShow/markExpired` | 标记日期字段是否在名录列表显示已过期 | `admin_required` | `BRANCHED` | `xhy_dynamic_field_show` | [✨ LLM](docs/d87f6c60e95a1e57.md) |
| `POST` | `/admin/dynamicFieldShow/sort` | 移动排序 | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show` | [✨ LLM](docs/fdca049e93097820.md) |
| `POST` | `/admin/dynamicFieldShow/updateColumnConfig` | 批量更新名录已选字段列宽与排序 | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show` | [✨ LLM](docs/c9a40e33cf406d99.md) |

## AdminEleInvoiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/eleInvoice/eleInvoiceInfo` | 获取自动开票配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_ele_invoice_info` | [✨ LLM](docs/b08fbe5d0ae8befd.md) |
| `GET` | `/admin/eleInvoice/getRedirectUrl` | 获取跳转地址 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/8a2c893799834090.md) |
| `GET` | `/admin/eleInvoice/callBack` | 授权回调 | `public_ignore_path` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/39d6ed394d14ea78.md) |
| `POST` | `/admin/eleInvoice/submitInvoice` | 提交开票信息 | `admin_required` | `COMPLEX` | `xhy_company_business`, `xhy_ele_invoice_info`, `xhy_global_config` | [✨ LLM](docs/9728cf4f8510621e.md) |
| `GET` | `/admin/eleInvoice/getInvoiceImage` | 获取发票图片 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/fd6d49a630bc89de.md) |
| `POST` | `/admin/eleInvoice/invoiceConfirm` | 确认开票 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/fe2cbd241f656464.md) |
| `POST` | `/admin/eleInvoice/redPunch` | 发票红冲 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/98ff103f3ba03c2c.md) |
| `GET` | `/admin/eleInvoice/getInvoiceType` | 获取发票类型 | `admin_required` | `BRANCHED` | `xhy_ele_invoice_info` | [✨ LLM](docs/a292e73978a54fae.md) |
| `GET` | `/admin/eleInvoice/getAppIdList` | 获取appid列表 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info`, `xhy_user` | [✨ LLM](docs/86c7f3532d7b4d76.md) |
| `GET` | `/admin/eleInvoice/getProductCodeTree` | 获取商品编码 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/a37ffbf4357e2ffc.md) |

## AdminElectionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/election/list` | 选举列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_election` | [✨ LLM](docs/97556b092a36a5a0.md) |
| `GET` | `/admin/election/detail` | 详情 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_options` ... | [✨ LLM](docs/bfd55cabcacc37a0.md) |
| `POST` | `/admin/election/create` | 创建选举 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_options`, `xhy_election_subject` ... | [✨ LLM](docs/f43e13b0da134214.md) |
| `GET` | `/admin/election/sendMessage` | 发送通知消息 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_election`, `xhy_election_user` ... | [✨ LLM](docs/5e3759f939d7aba7.md) |
| `POST` | `/admin/election/copy` | 复制选举 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_options`, `xhy_election_subject` ... | [✨ LLM](docs/768af74f36b5cc52.md) |
| `POST` | `/admin/election/delete` | 删除选举 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_options`, `xhy_election_subject` ... | [✨ LLM](docs/e1c7eed99bda8015.md) |
| `POST` | `/admin/election/saveElection` | 修改选举 | `admin_required` | `BRANCHED` | `xhy_election` | [✨ LLM](docs/deb9fe8df43eabcb.md) |
| `POST` | `/admin/election/saveElectionUser` | 保存选举用户 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_user` | [✨ LLM](docs/89b14456b7bd4383.md) |
| `POST` | `/admin/election/saveElectionUsers` | 保存选举用户 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_user` | [✨ LLM](docs/506759406255a59f.md) |
| `POST` | `/admin/election/saveElectionOptions` | 保存选票类型 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_options` | [✨ LLM](docs/35f69d0113af7708.md) |
| `POST` | `/admin/election/saveElectionSubject` | 保存候选对象 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_subject` | [✨ LLM](docs/3a788cc0cc60e7f6.md) |
| `POST` | `/admin/election/deleteElectionUser` | 删除选举用户 | `admin_required` | `BRANCHED` | `xhy_election_user` | [✨ LLM](docs/79459b0020bf12b6.md) |
| `POST` | `/admin/election/deleteElectionOptions` | 删除选票类型 | `admin_required` | `BRANCHED` | `xhy_election_options` | [✨ LLM](docs/d1a5cc39b58eadf1.md) |
| `POST` | `/admin/election/deleteElectionSubject` | 删除候选对象 | `admin_required` | `BRANCHED` | `xhy_election_subject` | [✨ LLM](docs/5dc53f07218bb16f.md) |
| `GET` | `/admin/election/result` | 选举结果 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_options` ... | [✨ LLM](docs/650407b63b1e6d00.md) |
| `GET` | `/admin/election/export` | 选举结果导出 | `admin_required` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_options` ... | [✨ LLM](docs/208fe91f558a3baa.md) |
| `GET` | `/admin/election/updateIsLimitUser` | 更新是否限制人员 | `admin_required` | `BRANCHED` | `xhy_election` | [✨ LLM](docs/a9cd4f1ad1a42176.md) |

## AdminEmployeePermissionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/permission/getPermissionList` | 获取某个协会的权限列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_company_employee_permission` | [✨ LLM](docs/1cdc76a1092df27e.md) |
| `POST` | `/admin/permission/updatePermissionList` | 更新某个协会的单位员工权限列表 | `admin_required` | `BRANCHED` | `xhy_company_employee_permission` | [✨ LLM](docs/7a5ad38710dee8ce.md) |

## AdminExamPaperController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/examPaper/list` | 试卷列表 | `admin_required` | `SIMPLE_CRUD` | `zp_exam_paper`, `zp_exam_paper_question` | [✨ LLM](docs/69f766fefd5cb13f.md) |
| `GET` | `/admin/examPaper/detail` | 试卷详情 | `admin_required` | `BRANCHED` | `zp_exam_paper`, `zp_exam_paper_question` | [✨ LLM](docs/6b7080a67f25463f.md) |
| `POST` | `/admin/examPaper/create` | 创建试卷 | `admin_required` | `COMPLEX` | `zp_exam_paper`, `zp_exam_paper_question`, `zp_questionnaire_options` ... | [✨ LLM](docs/44c2ca7354d766d5.md) |
| `POST` | `/admin/examPaper/update` | 编辑试卷 | `admin_required` | `COMPLEX` | `zp_exam_paper`, `zp_exam_paper_question`, `zp_questionnaire_options` ... | [✨ LLM](docs/a20ac93a85d157cf.md) |
| `POST` | `/admin/examPaper/{id}/delete` | 删除试卷 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_exam_paper`, `zp_examination` ... | [✨ LLM](docs/a4b01d268b274f1b.md) |
| `GET` | `/admin/examPaper/questionList` | 试卷固定题目列表（只读） | `admin_required` | `COMPLEX` | `zp_exam_paper_question`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/959908a716d16335.md) |

## AdminExaminationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/examination/list` | 考试列表 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_activity_wxacode` ... | [✨ LLM](docs/f3cfea41672fa2e6.md) |
| `GET` | `/admin/examination/detail` | 考试详情 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` | [✨ LLM](docs/34eeeeb6268cece3.md) |
| `POST` | `/admin/examination/create` | 创建考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/03538078bd8ce207.md) |
| `POST` | `/admin/examination/copyExamination` | 复制考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_fee_type`, `xhy_form` ... | [✨ LLM](docs/9447f95ab3e37bf1.md) |
| `POST` | `/admin/examination/update` | 更新考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_exercise` ... | [✨ LLM](docs/a46d1daf3ca4ad12.md) |
| `POST` | `/admin/examination/updatePublishStatus` | 上下线考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` | [✨ LLM](docs/37a4023eebf54647.md) |
| `POST` | `/admin/examination/deleteExamination` | 删除考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/d46207ff61a7d5e2.md) |
| `GET` | `/admin/examination/getExaminationSetting` | 获取考试分数题型设置 | `admin_required` | `BRANCHED` | `zp_examination_setting`, `zp_questionnaire_questions` | [✨ LLM](docs/ec680a9ae030e1fa.md) |
| `GET` | `/admin/examination/getExaminationSettingByBank` | 获取考试题型设置（按题库分组，支持不限题库统一抽题/各题库分开抽题） | `admin_required` | `BRANCHED` | `zp_examination_setting`, `zp_questionnaire_questions` | [✨ LLM](docs/416f13927bf2acf0.md) |
| `GET` | `/admin/examination/examinationResultList` | 考试结果列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/ef2ac7141b96807b.md) |
| `GET` | `/admin/examination/getUserAnswerList` | 考试题目列表 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `zp_exam_paper_question` ... | [✨ LLM](docs/976c1bf4b609c0a6.md) |
| `POST` | `/admin/examination/correctExamination` | 改卷 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `xhy_sign_up_info` ... | [✨ LLM](docs/7373aed628aca157.md) |
| `GET` | `/admin/examination/exportExamination` | 导出成绩列表记录 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/921b84fa4b7d28d1.md) |
| `GET` | `/admin/examination/exportResultDetail` | 导出考试结果明细 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `xhy_sign_up_user` ... | [✨ LLM](docs/f7618bb566cbb839.md) |
| `GET` | `/admin/examination/batchExportResultDetail` | 批量导出考试结果明细 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/1ddfd85f224c5cc3.md) |
| `POST` | `/admin/examination/examinationUsers` | 考试报名人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/482a7c26a2abe4c1.md) |
| `POST` | `/admin/examination/batchCreateCert` | 批量发证 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_auto_gen_record`, `xhy_company` ... | [✨ LLM](docs/f8b7b9c810b149d7.md) |
| `POST` | `/admin/examination/exportUsers` | 导出考试报名人员 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/7d9ccb583c423b9d.md) |
| `GET` | `/admin/examination/deleteExamResultById` | 根据考试结果表的id删除考试结果 | `admin_required` | `SIMPLE_CRUD` | `zp_examination_result` | [✨ LLM](docs/c785bb173520f9b0.md) |
| `GET` | `/admin/examination/getSignUpCode` | 获取报名二维码 | `admin_required` | `COMPLEX` | `xhy_activity`, `zp_activity_wxacode`, `zp_chamber` | [✨ LLM](docs/582f1b18e2146c70.md) |
| `GET` | `/admin/examination/exerciseRecords` | 刷题记录 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_record`, `xhy_question_exercise` ... | [✨ LLM](docs/4daf393e8cdda219.md) |
| `GET` | `/admin/examination/exportExerciseRecords` | 导出刷题记录 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_record`, `xhy_question_exercise` ... | [✨ LLM](docs/5d57807981f7b389.md) |

## AdminExceptionLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/exception/log/save` | 记录异常日志 | `admin_required` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/2af79181443bef4d.md) |

## AdminExhibitionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/exhibition/list` | 展会列表 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `zp_exhibition`, `zp_exhibition_company_show` ... | [✨ LLM](docs/b983973e8f605db9.md) |
| `POST` | `/admin/exhibition/create` | 创建展会 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_sign_up_fee` ... | [✨ LLM](docs/4cb740ff2d5a190d.md) |
| `POST` | `/admin/exhibition/update` | 编辑展会 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/c29a41ae770efc32.md) |
| `GET` | `/admin/exhibition/detail` | 展会详情 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/3c1fa7665536a149.md) |
| `POST` | `/admin/exhibition/online` | 展会上下线 | `admin_required` | `BRANCHED` | `zp_exhibition` | [✨ LLM](docs/2959a175409893f4.md) |
| `POST` | `/admin/exhibition/delete` | 展会删除 | `admin_required` | `BRANCHED` | `zp_exhibition` | [✨ LLM](docs/06e84c27f134eb83.md) |
| `POST` | `/admin/exhibition/addProducts` | 将商品加入展会 | `admin_required` | `COMPLEX` | `xhy_product`, `zp_exhibition`, `zp_exhibition_product` | [✨ LLM](docs/8d07af72809567b2.md) |
| `POST` | `/admin/exhibition/removeProduct` | 将商品移除展会 | `admin_required` | `BRANCHED` | `zp_exhibition`, `zp_exhibition_product` | [✨ LLM](docs/e3a0731b546a4a6f.md) |
| `POST` | `/admin/exhibition/addCompanyShows` | 将企业展示加入展会 | `admin_required` | `BRANCHED` | `zp_exhibition`, `zp_exhibition_company_show` | [✨ LLM](docs/4430f620f989f9cd.md) |
| `POST` | `/admin/exhibition/removeCompanyShow` | 将企业展示移除展会 | `admin_required` | `BRANCHED` | `zp_exhibition`, `zp_exhibition_company_show` | [✨ LLM](docs/9acd288fd6ee4020.md) |
| `POST` | `/admin/exhibition/getCompanyShows` | 某展会下的企业展示列表 | `admin_required` | `BRANCHED` | `zp_company_show`, `zp_exhibition`, `zp_exhibition_company_show` | [✨ LLM](docs/7dcd28c3fc4d6b02.md) |
| `GET` | `/admin/exhibition/getCompanys` | 获取所有单位 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/70b035a235ca38b6.md) |
| `GET` | `/admin/exhibition/getExhibitionCompanys` | 获取展会已报名的所有单位 | `admin_required` | `BRANCHED` | `zp_exhibition` | [✨ LLM](docs/c3862dbca396b26e.md) |
| `GET` | `/admin/exhibition/getCompanyProducts` | 获取单位下的产品 | `admin_required` | `SIMPLE_CRUD` | `xhy_product` | [✨ LLM](docs/160288ade347d5f4.md) |
| `GET` | `/admin/exhibition/exhibitionProducts` | 展会产品列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_product`, `zp_exhibition` ... | [✨ LLM](docs/2d52152706d42fd8.md) |
| `GET` | `/admin/exhibition/getSelectedProducts` | 获取展会选中的某单位的产品 | `admin_required` | `BRANCHED` | `xhy_product`, `zp_exhibition`, `zp_exhibition_product` | [✨ LLM](docs/7c63ed6b45ae96b6.md) |
| `GET` | `/admin/exhibition/exhibitionUsers` | 展会报名人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/f9bd9d7e2c2e9b2c.md) |
| `GET` | `/admin/exhibition/exportUsers` | 报名人员导出 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/10557cb47989589c.md) |
| `POST` | `/admin/exhibition/importUser` | 报名人员导入 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/94756f49a94ac697.md) |

## AdminExpertApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/expertApply/list` | 专家申请列表 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_classification`, `xhy_expert_apply_type` ... | [✨ LLM](docs/589c098ff8176ad9.md) |
| `GET` | `/admin/expertApply/export` | 专家入会申请列表导出 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_classification`, `xhy_form_answer` ... | [✨ LLM](docs/1d0e5f0e87bcdcd2.md) |
| `GET` | `/admin/expertApply/exportApplyDoc` | 根据申请ID导出专家申请扫描件 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_expert_apply_type` ... | [✨ LLM](docs/4f3ad708301f7fe8.md) |
| `GET` | `/admin/expertApply/getExpertApplyFields` | 获取专家申请字段 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/94273203b331d3e2.md) |
| `GET` | `/admin/expertApply/getExpertApplyAnswers` | 获取专家申请答案详情 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/e69c7f222dea32e5.md) |
| `POST` | `/admin/expertApply/{id}/audit` | 专家入会审核 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_apply_field` ... | [✨ LLM](docs/27eb50afdcc65aa2.md) |
| `GET` | `/admin/expertApply/getApplyDescribeDetail` | 查找专家入会申请前言 | `admin_required` | `SIMPLE_CRUD` | `zp_expert_apply_describe` | [✨ LLM](docs/56bb07d9c9435dd8.md) |
| `POST` | `/admin/expertApply/saveApplyDescribe` | 添加申请前言 | `admin_required` | `BRANCHED` | `zp_expert_apply_describe` | [✨ LLM](docs/899642fd275abd1b.md) |
| `POST` | `/admin/expertApply/saveApplyDocTemplate` | 保存专家申请扫描件模版 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_global_form_config` | [✨ LLM](docs/8e76611a7074a5aa.md) |
| `GET` | `/admin/expertApply/getApplyDocTemplate` | 获取专家申请扫描件模版 | `admin_required` | `BRANCHED` | `xhy_form`, `xhy_global_form_config` | [✨ LLM](docs/1f84142fac3067f7.md) |

## AdminExpertApplyTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/expertApplyType/list` | 专家类型列表；enable 只看启用 | `admin_required` | `SIMPLE_CRUD` | `xhy_expert_apply_type` | [✨ LLM](docs/6c1eecca018f1639.md) |
| `POST` | `/admin/expertApplyType/add` | 新增专家类型（关联一个人员类型） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_expert_apply_type` | [✨ LLM](docs/abab2adbd1c9ebb5.md) |
| `POST` | `/admin/expertApplyType/update` | 改名称 / 启停 / 软删 / 上传该类型的申请表模板 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_apply_field` ... | [✨ LLM](docs/601bec4bec532a67.md) |
| `POST` | `/admin/expertApplyType/move` | 调整顺序（默认专家类型恒占第一位，不参与重排） | `admin_required` | `COMPLEX` | `xhy_expert_apply_type` | [✨ LLM](docs/574f3369aa6c9737.md) |
| `GET` | `/admin/expertApplyType/docTemplate` | 取该类型的申请表模板；没配则返回全局专家表单的模板 | `admin_required` | `COMPLEX` | `xhy_expert_apply_type`, `xhy_form`, `xhy_global_form_config` | [✨ LLM](docs/8e689347a3462c28.md) |
| `POST` | `/admin/expertApplyType/saveDocTemplate` | 上传该类型的申请表模板（传模板文件地址，文件先由上传链路落到 COS） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_apply_field` ... | [✨ LLM](docs/85e54d1aaaff3eae.md) |

## AdminExpertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/expert/list` | 专家库列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/d9bac4e31b547618.md) |
| `POST` | `/admin/expert/getCurrentExpertNo` | 获取自动生成的编号 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/2bb6d8e4b04659db.md) |
| `GET` | `/admin/expert/expertDetail` | 专家详情 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/c76cf4044ecaee5a.md) |
| `GET` | `/admin/expert/formPages` | 新增专家用的空白页签（按专家类型出个人信息页字段） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/3a73a6bb7c656aee.md) |
| `POST` | `/admin/expert/updateSingleFieldAns` | 修改单个表单字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/4809d703f9bbb372.md) |
| `POST` | `/admin/expert/save` | 新增专家 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_expert_apply_type` ... | [✨ LLM](docs/ee616adaef93d9aa.md) |
| `POST` | `/admin/expert/delete` | 删除专家 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/f348bb8882eb15b1.md) |
| `POST` | `/admin/expert/batchDelete` | 批量删除专家库 | `admin_required` | `COMPLEX` | `zp_expert_guide`, `zp_expert_info`, `zp_expert_tag` | [✨ LLM](docs/63bfca2bc66f4b2a.md) |
| `POST` | `/admin/expert/updateAllExpertSort` | 整理专家序号 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_info` ... | [✨ LLM](docs/0534615afd7297cc.md) |
| `POST` | `/admin/expert/batchUpdateTags` | 批量修改专家标签 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_form_answer`, `xhy_global_form_config` ... | [✨ LLM](docs/3ed5fa85d4da2e07.md) |
| `GET` | `/admin/expert/excelTemplate` | 获取用户导入模板（可按专家类型） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_expert_apply_type` ... | [✨ LLM](docs/a615abe798eaa297.md) |
| `POST` | `/admin/expert/importExpert` | 导入专家信息（按专家类型） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_classification` ... | [✨ LLM](docs/a0ed92c4938b9254.md) |
| `POST` | `/admin/expert/exportExpert` | 导出专家信息 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/1698ee0a89cce0e8.md) |
| `POST` | `/admin/expert/updateSort` | 修改专家序号 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/b3c3dfc140399de8.md) |
| `GET` | `/admin/expert/guideList` | 专家风采列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/79b2542a3eadb342.md) |
| `GET` | `/admin/expert/guideDetail` | 专家风采详情 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/89b9105bfbc38c78.md) |
| `GET` | `/admin/expert/guideExist` | 获取专家风采是否已存在 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/43379c042a91ec0e.md) |
| `POST` | `/admin/expert/guide/create` | 创建专家风采 | `admin_required` | `COMPLEX` | `zp_expert_guide` | [✨ LLM](docs/f86e6f5157519822.md) |
| `POST` | `/admin/expert/guide/update` | 修改专家风采 | `admin_required` | `COMPLEX` | `zp_expert_guide` | [✨ LLM](docs/95b664fc93418c61.md) |
| `POST` | `/admin/expert/guide/publish` | 修改专家风采状态 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/8e459c295bdd8fa9.md) |
| `POST` | `/admin/expert/guide/batchPublish` | 批量上下线专家风采 | `admin_required` | `COMPLEX` | `zp_expert_guide` | [✨ LLM](docs/ebfd7f4842ef2e3a.md) |
| `POST` | `/admin/expert/guide/batchUpdateThumbImg` | 批量修改风采配图 | `admin_required` | `SIMPLE_CRUD` | `zp_expert_guide` | [✨ LLM](docs/1f80f16fd1403852.md) |
| `POST` | `/admin/expert/guide/delete` | 删除专家风采 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/3922847dbb417e62.md) |
| `POST` | `/admin/expert/guide/batchDelete` | 批量删除专家风采 | `admin_required` | `COMPLEX` | `zp_expert_guide` | [✨ LLM](docs/555b663065575e12.md) |
| `POST` | `/admin/expert/guide/updateSort` | 修改专家风采序号 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/d7a477979fbd11be.md) |
| `POST` | `/admin/expert/guide/batchCreateGuide` | 批量自动生成专家风采 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/3333e5fd322f460b.md) |
| `POST` | `/admin/expert/batchCreateCert` | 批量生成专家证书 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/4e13a25d17d29e57.md) |
| `POST` | `/admin/expert/batchGenExpertNo` | 批量生成专家编号 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/a478b47b93384caa.md) |
| `POST` | `/admin/expert/depart` | 专家离库 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/a62736ea4f151868.md) |
| `POST` | `/admin/expert/departRecover` | 专家离库重新入库 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/f200cca135c9b733.md) |
| `GET` | `/admin/expert/guideSort` | 专家风采调整排序号 | `admin_required` | `BRANCHED` | `xhy_user`, `zp_expert_guide` | [✨ LLM](docs/132472f83d9c4dd9.md) |

## AdminExpertExtractController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/expertExtract/list` | 抽签列表 | `admin_required` | `BRANCHED` | `xhy_expert_extract`, `xhy_expert_extract_result` | [✨ LLM](docs/f7849245d70fb771.md) |
| `GET` | `/admin/expertExtract/resultList` | 抽签详情 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_expert_extract`, `xhy_expert_extract_result` ... | [✨ LLM](docs/9ced305ce8ed6afd.md) |
| `POST` | `/admin/expertExtract/save` | 保存并抽签 | `admin_required` | `BRANCHED` | `xhy_expert_extract` | [✨ LLM](docs/e78b8d596e1eb6ea.md) |
| `POST` | `/admin/expertExtract/delete` | 删除抽签事项（软删除，仅从列表隐藏，不删抽签结果） | `admin_required` | `BRANCHED` | `xhy_expert_extract` | [✨ LLM](docs/07d40e6db1bf223c.md) |
| `POST` | `/admin/expertExtract/saveAndExtract` | 保存并抽签 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/4ab3df12f290eb78.md) |
| `POST` | `/admin/expertExtract/pushMessage` | 通知专家处理抽签 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_expert_extract`, `xhy_expert_extract_result` ... | [✨ LLM](docs/68b31ae6c83c1f4c.md) |
| `POST` | `/admin/expertExtract/updateStatus` | 修改状态 | `admin_required` | `BRANCHED` | `xhy_expert_extract`, `xhy_expert_extract_result` | [✨ LLM](docs/948d787323836340.md) |
| `POST` | `/admin/expertExtract/createPool` | 创建编号抽签并入池 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/1f79494865f0c36a.md) |
| `POST` | `/admin/expertExtract/markAvoided` | 标记/取消回避 | `admin_required` | `BRANCHED` | `xhy_expert_extract_result` | [✨ LLM](docs/eecb159b4e4b71eb.md) |
| `POST` | `/admin/expertExtract/batchMarkAvoided` | 批量标记回避 | `admin_required` | `BRANCHED` | `xhy_expert_extract_result` | [✨ LLM](docs/fa3642a8bc545274.md) |
| `POST` | `/admin/expertExtract/generateDrawCodes` | 生成抽签编号 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_expert_extract_result`, `xhy_user` ... | [✨ LLM](docs/c1690f2390296ea8.md) |
| `GET` | `/admin/expertExtract/drawOneNumber` | 随机抽取一个编号 | `admin_required` | `BRANCHED` | `xhy_expert_extract_result`, `zp_expert_info`, `zp_expert_tag` | [✨ LLM](docs/2bb0465fc42c1a71.md) |
| `POST` | `/admin/expertExtract/saveDrawResult` | 保存编号抽取结果 | `admin_required` | `BRANCHED` | `xhy_expert_extract_result` | [✨ LLM](docs/47e017dcf9170b38.md) |
| `POST` | `/admin/expertExtract/removeDrawResult` | 取消编号抽取 | `admin_required` | `BRANCHED` | `xhy_expert_extract_result` | [✨ LLM](docs/cb98d15b9f64254d.md) |
| `POST` | `/admin/expertExtract/clearAllDrawResults` | 一键清空抽签结果 | `admin_required` | `SIMPLE_CRUD` | `xhy_expert_extract_result` | [✨ LLM](docs/416cf6e3933e8c90.md) |
| `GET` | `/admin/expertExtract/drawResults` | 获取编号抽中列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_expert_extract_result`, `zp_expert_info` ... | [✨ LLM](docs/95e7537b5ea3eb50.md) |
| `POST` | `/admin/expertExtract/exportResult` | 导出抽签结果（异步任务） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/5b8f7ce57193717f.md) |

## AdminExportFileController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `ANY` | `/admin/exportFile/callback` |  | `public_ignore_path` | `COMPLEX` | `xhy_export_task` | [✨ LLM](docs/b1f490471ca22b25.md) |

## AdminFeeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/fee/feeList` | 服务费用列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee` | [✨ LLM](docs/900f107a75231533.md) |
| `GET` | `/admin/fee/feeTypes` | 费用类型列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee_type` | [✨ LLM](docs/25c49528ae4810b5.md) |
| `POST` | `/admin/fee/deleteFee` | 删除费用 | `admin_required` | `BRANCHED` | `xhy_fee` | [✨ LLM](docs/ce818bb16e3b0618.md) |
| `POST` | `/admin/fee/createFee` | 创建费用 | `admin_required` | `BRANCHED` | `xhy_fee`, `xhy_fee_type` | [✨ LLM](docs/a01070bcdb700535.md) |
| `POST` | `/admin/fee/updateFee` | 编辑费用 | `admin_required` | `BRANCHED` | `xhy_fee`, `xhy_fee_type` | [✨ LLM](docs/bf08955fbfc99c00.md) |
| `POST` | `/admin/fee/deleteFeeType` | 删除费用类型 | `admin_required` | `BRANCHED` | `xhy_fee_type` | [✨ LLM](docs/f391032cef76d4e7.md) |
| `POST` | `/admin/fee/createFeeType` | 创建费用类型 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee_type` | [✨ LLM](docs/ff9f7c78662c69dc.md) |
| `POST` | `/admin/fee/updateFeeType` | 编辑费用类型 | `admin_required` | `BRANCHED` | `xhy_fee_type` | [✨ LLM](docs/29eee19a6ae68d61.md) |

## AdminFieldSearchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/fieldSearch/conditions` | 获取已配置的搜索条件 | `admin_required` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/838857a755383472.md) |
| `POST` | `/admin/fieldSearch/save` | 保存搜索条件 | `admin_required` | `COMPLEX` | `xhy_field_search_condition` | [✨ LLM](docs/0f9801633edb5d07.md) |
| `GET` | `/admin/fieldSearch/searchFields` | 当前可选择的搜索字段 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_practitioner_type_config` ... | [✨ LLM](docs/5adf22349e72c126.md) |

## AdminFlowStatisController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/shFlowStatis/getShFlowsByShId` |  | `admin_required` | `BRANCHED` | `xhy_flow_detail`, `zp_sh_flow_statis` | [✨ LLM](docs/2605b11b08379cd6.md) |
| `GET` | `/admin/shFlowStatis/statShFlowsByShId` |  | `admin_required` | `BRANCHED` | `zp_sh_flow_statis` | [✨ LLM](docs/4aa33bc1c2a05d68.md) |
| `GET` | `/admin/shFlowStatis/syncFlowByDate` |  | `admin_required` | `COMPLEX` | `xhy_flow_detail`, `zp_sh_flow_statis` | [✨ LLM](docs/8877b9975ff26ad9.md) |

## AdminFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/form/signTemplate` | 读取模板签署的承诺书模板 | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/91d55f9339ccd010.md) |
| `POST` | `/admin/form/signCompose` | 合成模板签署的承诺书 PDF | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/8d87ea111c76fb37.md) |
| `GET` | `/admin/form/getJumpQuestions` | 获取可跳转字段 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/4e72a20df275e9ca.md) |
| `GET` | `/admin/form/getAutoCalcFields` | 获取自动计算字段 | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/652c5d36aa0ef5a4.md) |
| `GET` | `/admin/form/pageWithAnswer` | 表单页带答案 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/5303509c46751081.md) |
| `GET` | `/admin/form/subFormAnswers` | 获取子表单答案 | `admin_required` | `BRANCHED` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/6d17e4721e1892aa.md) |
| `GET` | `/admin/form/export` | 导出答案 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/efcc185c0076924d.md) |
| `GET` | `/admin/form/answerReport` | 活动报告报名列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_sign_up_info` ... | [✨ LLM](docs/8779ffe627112971.md) |
| `GET` | `/admin/form/answerStat` | 活动报名统计 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/f63c8783ce0a8ad1.md) |
| `POST` | `/admin/form/save` | 新增或编辑题目 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/b47d1c37a9efe8d6.md) |
| `POST` | `/admin/form/uploadDocTemplate` | 上传导出word模版 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_process_node` | [✨ LLM](docs/940f8ffc36d0d2c9.md) |
| `GET` | `/admin/form/getDocTemplate` | 获取word模版 | `admin_required` | `BRANCHED` | `xhy_form`, `xhy_process_node` | [✨ LLM](docs/35150083164e03c7.md) |
| `GET` | `/admin/form/exportWord` | 导出单次提交答案word | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/4d261aaff8779554.md) |
| `POST` | `/admin/form/addApplyField` | 添加申请字段 | `admin_required` | `BRANCHED` | `xhy_apply_field`, `xhy_form` | [✨ LLM](docs/34c4ee98625eda0c.md) |
| `POST` | `/admin/form/updateApplyFieldName` | 修改申请字段名 | `admin_required` | `BRANCHED` | `xhy_apply_field` | [✨ LLM](docs/3748089277503281.md) |
| `POST` | `/admin/form/updateApplyFieldRequired` | 修改申请字段必填 | `admin_required` | `BRANCHED` | `xhy_apply_field` | [✨ LLM](docs/6e0fd246b0979a60.md) |
| `POST` | `/admin/form/deleteApplyField` | 删除申请字段 | `admin_required` | `BRANCHED` | `xhy_apply_field` | [✨ LLM](docs/2bd975b8c4329eef.md) |
| `GET` | `/admin/form/delete` | 删除题目 | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/ded09be985d27b43.md) |
| `POST` | `/admin/form/deleteByFieldName` | 根据字段名删除题目 | `admin_required` | `BRANCHED` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/17419ebac15793f4.md) |
| `POST` | `/admin/form/onShow` | 显示/隐藏 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/dcf91b100a4ff889.md) |
| `POST` | `/admin/form/editable` | 是否可编辑 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/c8e7175056d7c88e.md) |
| `POST` | `/admin/form/modifyAudit` | 修改是否需要审核 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/45ebc2aef032cca1.md) |
| `POST` | `/admin/form/modifyExpertShow` | 修改专家是否可见 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/2deccde98ed3de60.md) |
| `POST` | `/admin/form/isRequired` | 必填/非必填 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/9520c8a5e1e43fb0.md) |
| `POST` | `/admin/form/canExport` | 是否可导出（申报等场景） | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/fa718b6c8bea1df2.md) |
| `POST` | `/admin/form/setCheckUnique` | 校验唯一 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/ac7521ab7d05f55c.md) |
| `POST` | `/admin/form/move` | 修改排序号 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/fe106bf2b2061c79.md) |
| `POST` | `/admin/form/batchUpdateFieldLayoutByParamsList` | 按 paramsList 批量更新多页字段排序与宽度（字段 id 为字符串；单事务） | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field` | [✨ LLM](docs/40fe5f0c26a0813e.md) |
| `POST` | `/admin/form/saveAnswers` | 保存答案 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/4875f6baa4c0c975.md) |
| `POST` | `/admin/form/deleteAnswerById` | 删除单份表单答案 | `admin_required` | `BRANCHED` | `xhy_form_answer` | [✨ LLM](docs/befce0c0e1ac09cc.md) |
| `POST` | `/admin/form/savePageAnswers` | 保存单份答案 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/04fe0428fa82b614.md) |
| `POST` | `/admin/form/reorderAnswers` | 重排多份表单答案顺序 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer` | [✨ LLM](docs/0400ddf8603d108c.md) |
| `POST` | `/admin/form/previewStatFields` | 预览统计字段计算结果（不落库） | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/6196fb023caa5c24.md) |
| `POST` | `/admin/form/updateSingleFieldAns` | 修改单个表单字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/178af89bdfec4dbf.md) |
| `POST` | `/admin/form/updateSingleFieldAnsWithoutBiz` | 修改单个表单字段答案（只更新当前表单字段，不处理任何业务逻辑） | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/668a24c19a83af5f.md) |
| `GET` | `/admin/form/getPageList` | 获取表单页面tab配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/34c1b0ec4e2ad8d1.md) |
| `GET` | `/admin/form/getDefaultPagesDeleted` | 获取表单默认页面tab配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/6a1b844fef9da9ba.md) |
| `POST` | `/admin/form/openDefaultPages` | 开启表单默认页面tab配置 | `admin_required` | `BRANCHED` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/48c1694f3856b3b6.md) |
| `POST` | `/admin/form/addPage` | 新增一页的tab配置 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_page` | [✨ LLM](docs/646424a10103c793.md) |
| `POST` | `/admin/form/deletePage` | 删除一页的tab配置 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/1af84ddb92576e7d.md) |
| `POST` | `/admin/form/updatePage` | 修改每页的tab配置 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/0fa3e2fe29040301.md) |
| `POST` | `/admin/form/movePage` | 修改tab排序 | `admin_required` | `BRANCHED` | `xhy_form`, `xhy_form_page` | [✨ LLM](docs/7852166f6be2ac64.md) |
| `GET` | `/admin/form/staticFields` | 表单可添加的默认字段列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_static_form_field` | [✨ LLM](docs/187498b547e438e7.md) |
| `GET` | `/admin/form/chosenAbleFields` | 获取表单页可添加的字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` ... | [✨ LLM](docs/ec87c795bb038ea1.md) |
| `GET` | `/admin/form/chosenAbleApplyFields` | 获取申请表单页可添加的字段 | `admin_required` | `SIMPLE_CRUD` | `xhy_apply_field`, `xhy_form_field` | [✨ LLM](docs/93fa6cba21b2a2bf.md) |
| `GET` | `/admin/form/chosenAbleMemberFields` | 获取当前表单可添加的会员通用字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/5e1b046b53c92446.md) |
| `GET` | `/admin/form/chosenAbleUserFields` | 获取当前表单可添加的人员字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/7e047d184e3ca57f.md) |
| `GET` | `/admin/form/chosenAbleExpertFields` | 获取当前表单可添加的人员字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` | [✨ LLM](docs/93367a4e9f787d60.md) |
| `GET` | `/admin/form/chosenAbleCompanyFields` | 获取当前表单可添加的单位字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/c990549cec9a4060.md) |
| `POST` | `/admin/form/syncApplyInfoFields` | 同步入会申请的个人信息或单位信息字段到目标页 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/c7f3c1c6b4f2c67f.md) |
| `GET` | `/admin/form/formStatList` | 查询统计报表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_stat` | [✨ LLM](docs/d510e13f7d5faca9.md) |
| `POST` | `/admin/form/saveFormStat` | 保存统计报表 | `admin_required` | `BRANCHED` | `xhy_form`, `xhy_form_stat` | [✨ LLM](docs/15b9834f2f1b666d.md) |
| `POST` | `/admin/form/removeFormStat` | 删除统计报表 | `admin_required` | `BRANCHED` | `xhy_form_stat` | [✨ LLM](docs/7cda7439493e9711.md) |
| `POST` | `/admin/form/getFormStat` | 查询统计报表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_stat` | [✨ LLM](docs/36cb3414e313c139.md) |
| `GET` | `/admin/form/getFormFieldAuditList` | 获取字段审批列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_field_audit`, `xhy_process` ... | [✨ LLM](docs/4dca4176eba50305.md) |

## AdminForumCategoryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/forum/category/list` | 获取所有板块分类 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/7081cf29e7c1d21d.md) |
| `GET` | `/admin/forum/category/detail` | 获取板块分类详情 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/a5a970e86795bfef.md) |
| `POST` | `/admin/forum/category/create` | 创建板块分类 | `admin_required` | `BRANCHED` | `xhy_forum_category` | [✨ LLM](docs/97da6a4f1517ae67.md) |
| `POST` | `/admin/forum/category/update` | 更新板块分类 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/a210b133cbe85da2.md) |
| `GET` | `/admin/forum/category/delete` | 删除板块分类 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/a20037eb885c1571.md) |

## AdminForumReplyPostController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/forum/reply/list` | 获取主题帖回帖列表 | `admin_required` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post`, `xhy_forum_topic_post` ... | [✨ LLM](docs/527b3175387fd08f.md) |
| `GET` | `/admin/forum/reply/hotList` | 获取点赞最多的热门回复 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_like`, `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/e8c4305f1d5970a7.md) |
| `GET` | `/admin/forum/reply/detail` | 获取回帖详情 | `admin_required` | `BRANCHED` | `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/ec81b76c5336bfb8.md) |
| `POST` | `/admin/forum/reply/create` | 创建回帖 | `admin_required` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` ... | [✨ LLM](docs/30977459afca20d3.md) |
| `POST` | `/admin/forum/reply/update` | 更新回帖 | `admin_required` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/6c533251d7ef7653.md) |
| `GET` | `/admin/forum/reply/delete` | 删除回帖 | `admin_required` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/8cb162fbcdaba44a.md) |
| `GET` | `/admin/forum/reply/like` | 点赞回帖 | `admin_required` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post` | [✨ LLM](docs/ea90f2e1fbe74d18.md) |
| `GET` | `/admin/forum/reply/unlike` | 取消点赞回帖 | `admin_required` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post` | [✨ LLM](docs/26d68be5fe7c8d72.md) |
| `GET` | `/admin/forum/reply/top` | 置顶回帖 | `admin_required` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/dd30259aa3ecdc8a.md) |
| `GET` | `/admin/forum/reply/untop` | 取消置顶回帖 | `admin_required` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/92a577dd5c11efc5.md) |

## AdminForumTopicPostController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/forum/topic/list` | 根据板块获取主题帖 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_like`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/845c04217d1457df.md) |
| `GET` | `/admin/forum/topic/detail` | 获取主题帖详情 | `admin_required` | `BRANCHED` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/ad2ca97fdb3e8a50.md) |
| `POST` | `/admin/forum/topic/create` | 创建主题帖 | `admin_required` | `SIMPLE_CRUD` | `xhy_forum_topic_post` | [✨ LLM](docs/e69cd5744ef9f656.md) |
| `POST` | `/admin/forum/topic/update` | 更新主题帖 | `admin_required` | `BRANCHED` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/0f531e751f154b72.md) |
| `GET` | `/admin/forum/topic/delete` | 删除主题帖 | `admin_required` | `BRANCHED` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/12bd3fd5e1281e95.md) |
| `GET` | `/admin/forum/topic/like` | 点赞主题帖 | `admin_required` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_topic_post` | [✨ LLM](docs/4e9245a659e6e691.md) |
| `GET` | `/admin/forum/topic/unlike` | 取消点赞主题帖 | `admin_required` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_topic_post` | [✨ LLM](docs/0e0335d544974908.md) |
| `GET` | `/admin/forum/topic/top` | 置顶主题帖 | `admin_required` | `BRANCHED` | `xhy_forum_topic_post` | [✨ LLM](docs/2ad303d253e64879.md) |
| `GET` | `/admin/forum/topic/untop` | 取消置顶主题帖 | `admin_required` | `BRANCHED` | `xhy_forum_topic_post` | [✨ LLM](docs/706f844d20bd7a00.md) |

## AdminGroupController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/group/list` | 用户组列表（通知） | `admin_required` | `SIMPLE_CRUD` | `zp_group` | [✨ LLM](docs/3a196bb6d5331cdc.md) |
| `POST` | `/admin/group/create` | 创建用户组（通知） | `admin_required` | `BRANCHED` | `zp_group` | [✨ LLM](docs/1dee7821ab99b346.md) |
| `POST` | `/admin/group/update` | 更新用户组（通知） | `admin_required` | `BRANCHED` | `zp_group` | [✨ LLM](docs/7c8fa9e8898341ed.md) |
| `GET` | `/admin/group/groupUsers` | 获取用户组用户列表（通知） | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/c91b4d56f9bf3816.md) |
| `POST` | `/admin/group/saveGroupUser` | 保存用户组用户（通知） | `admin_required` | `COMPLEX` | `zp_group`, `zp_group_user` | [✨ LLM](docs/9437967f8916c94b.md) |
| `POST` | `/admin/group/clearUser` | 清空用户组用户（通知） | `admin_required` | `BRANCHED` | `zp_group`, `zp_group_user` | [✨ LLM](docs/84e353d29915fd6b.md) |
| `POST` | `/admin/group/importUser` | 导入用户组用户（通知） | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a73273239afca0e1.md) |

## AdminH5CacheController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/h5cache/getUrl` | 获取H5缓存URL | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f4f3807684ec32b3.md) |

## AdminHomeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/home/remind` | 获取待办事项数量 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/d0b0a3960246f851.md) |
| `GET` | `/admin/home/search` | 全局搜索 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/2978d1a6e957f120.md) |
| `POST` | `/admin/home/process_user_birthday` | 修改生日提醒列表里面的处理状态 | `admin_required` | `BRANCHED` | `zp_user_birthday` | [✨ LLM](docs/7423248e58060962.md) |
| `GET` | `/admin/home/birthday_user_list` | 获取生日提醒列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/1f2646fe9c59ad94.md) |
| `GET` | `/admin/home/getReportListByTime` | 获取统计数据 | `admin_required` | `BRANCHED` | `zp_statistics_report_temporary` | [✨ LLM](docs/bfb1485c5fae05db.md) |
| `GET` | `/admin/home/exportReportListByTime` | 导出运营统计数据 | `admin_required` | `COMPLEX` | `zp_statistics_report_temporary` | [✨ LLM](docs/749e7b86963afc5d.md) |
| `GET` | `/admin/home/expireMembers` | 过期会员列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_global_config` ... | [✨ LLM](docs/0cfc50b522a6b25e.md) |
| `GET` | `/admin/home/memberShipStatusList` | 会员缴费情况列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/7db128c637ce61d2.md) |
| `GET` | `/admin/home/statMemberFee` | 统计会员缴费数额 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_membership_payment` ... | [✨ LLM](docs/222992a2a8edbe49.md) |
| `GET` | `/admin/home/statTodayData` | 今日统计数据 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_user`, `xhy_user` ... | [✨ LLM](docs/fbdfe36c0cc7f560.md) |
| `GET` | `/admin/home/statMemberData` | 统计会员数据 | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `zp_role` | [✨ LLM](docs/f64693dbf1d3cca0.md) |
| `GET` | `/admin/home/statUserData` | 统计用户数据 | `admin_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/fabbda65b1a4e9a4.md) |
| `GET` | `/admin/home/statLoginData` | 统计活跃用户数据 | `admin_required` | `SIMPLE_CRUD` | `zp_login` | [✨ LLM](docs/aa2f682f8178b73a.md) |
| `GET` | `/admin/home/statSignUpData` | 统计报名数据 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_user` | [✨ LLM](docs/6238cd14d1a2101e.md) |
| `GET` | `/admin/home/statFeeData` | 统计收入数据 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/a89d12768bca53fc.md) |
| `GET` | `/admin/home/statInteractiveData` | 统计阅读数据 | `admin_required` | `COMPLEX` | `zp_statistics_report_temporary` | [✨ LLM](docs/2349e163b01c7da9.md) |
| `GET` | `/admin/home/exportTaskList` | 导出列表 | `admin_required` | `COMPLEX` | `xhy_export_task`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/37fb63156e2fdc93.md) |

## AdminHomeIconController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/homeIcon/list` | 工具栏列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/c2fbe3f3c38ae131.md) |
| `GET` | `/admin/homeIcon/storageList` | 收纳盒列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/4821abc5ad2aa808.md) |
| `GET` | `/admin/homeIcon/activityList` | 活动标题列表，无分页 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/8ab5263c2ee0fddd.md) |
| `POST` | `/admin/homeIcon/create` | 创建工具栏 | `admin_required` | `COMPLEX` | `xhy_home_icon` | [✨ LLM](docs/dd53cecdd9011ecc.md) |
| `POST` | `/admin/homeIcon/update` | 更新工具栏 | `admin_required` | `BRANCHED` | `xhy_home_icon` | [✨ LLM](docs/7bd43cc7b782c0c2.md) |
| `GET` | `/admin/homeIcon/getBindingCategorySn` | 获取收纳盒绑定的栏目 | `admin_required` | `BRANCHED` | `xhy_home_icon` | [✨ LLM](docs/a80d072f65d7594d.md) |
| `POST` | `/admin/homeIcon/bindingCategorySn` | 收纳盒绑定栏目 | `admin_required` | `BRANCHED` | `xhy_home_icon` | [✨ LLM](docs/6bd97c4a52aad0a6.md) |
| `POST` | `/admin/homeIcon/delete` | 删除工具栏 | `admin_required` | `COMPLEX` | `xhy_home_icon` | [✨ LLM](docs/71710d1b66945e59.md) |
| `POST` | `/admin/homeIcon/move` | 工具栏上下移 | `admin_required` | `COMPLEX` | `xhy_home_icon` | [✨ LLM](docs/86f8247a5a7c089f.md) |
| `POST` | `/admin/homeIcon/reset` | 重置图标 | `admin_required` | `BRANCHED` | `xhy_home_icon`, `zp_static_home_icon` | [✨ LLM](docs/b18b548097c75cbd.md) |
| `POST` | `/admin/homeIcon/box/create` | 创建收纳盒 | `admin_required` | `SIMPLE_CRUD` | `zp_mina_box` | [✨ LLM](docs/dcc8b448897277b5.md) |
| `POST` | `/admin/homeIcon/boxCategory/create` | 创建收纳盒分类 | `admin_required` | `SIMPLE_CRUD` | `zp_mina_box_category` | [✨ LLM](docs/bacdeaa9c3d0e7e5.md) |
| `POST` | `/admin/homeIcon/boxCategory/update` | 更新收纳盒分类 | `admin_required` | `BRANCHED` | `zp_mina_box_category` | [✨ LLM](docs/a65dfbeaf80e5507.md) |
| `GET` | `/admin/homeIcon/boxCategory/list` | 收纳盒分类列表 | `admin_required` | `SIMPLE_CRUD` | `zp_mina_box_category` | [✨ LLM](docs/0e1afe1908543cf1.md) |
| `POST` | `/admin/homeIcon/box/update` | 更新收纳盒 | `admin_required` | `BRANCHED` | `zp_mina_box` | [✨ LLM](docs/82cdb1a80244dfda.md) |
| `GET` | `/admin/homeIcon/box/list` | 收纳盒列表 | `admin_required` | `SIMPLE_CRUD` | `zp_mina_box`, `zp_mina_box_category` | [✨ LLM](docs/954125fca4ebf44c.md) |
| `POST` | `/admin/homeIcon/box/delete` | 删除收纳盒 | `admin_required` | `COMPLEX` | `zp_mina_box` | [✨ LLM](docs/4a34adcd4277134e.md) |
| `POST` | `/admin/homeIcon/box/move` | 收纳盒上下移 | `admin_required` | `COMPLEX` | `zp_mina_box` | [✨ LLM](docs/19abc54417f72794.md) |
| `POST` | `/admin/homeIcon/box/online` | 收纳盒上下线 | `admin_required` | `BRANCHED` | `zp_mina_box` | [✨ LLM](docs/ba6e8d2aeeaed97a.md) |

## AdminHonestyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/honesty/initIndicators` | 初始化模板指标 | `admin_required` | `BRANCHED` | `zp_honesty_assess_indicator` | [✨ LLM](docs/cd5e82d815fb7d2e.md) |
| `GET` | `/admin/honesty/assessRecords` | 评审记录 | `admin_required` | `SIMPLE_CRUD` | `zp_honesty_assess_record`, `zp_honesty_assess_result` | [✨ LLM](docs/efbf861f5b0fc719.md) |
| `GET` | `/admin/honesty/assessResults` | 评审结果 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/a9de2f293ec2ece8.md) |
| `GET` | `/admin/honesty/partakeMembers` | 参评人员列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user` | [✨ LLM](docs/7d1c5485a3f239d2.md) |
| `GET` | `/admin/honesty/indicators` | 评审指标列表 | `admin_required` | `SIMPLE_CRUD` | `zp_honesty_assess_indicator` | [✨ LLM](docs/79a9a9f74b924e5e.md) |
| `POST` | `/admin/honesty/userPartake` | 加入或退出公约 | `admin_required` | `COMPLEX` | `zp_honesty_assess_record`, `zp_honesty_assess_result` | [✨ LLM](docs/38c748f78a082b92.md) |
| `POST` | `/admin/honesty/addIndicator` | 添加评审指标 | `admin_required` | `BRANCHED` | `zp_honesty_assess_indicator` | [✨ LLM](docs/f39b3b1a11d9e195.md) |
| `GET` | `/admin/honesty/assessUsers` | 评审会员数据 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_honesty_assess_indicator` ... | [✨ LLM](docs/ee758e020e359c80.md) |
| `POST` | `/admin/honesty/updateIndicator` | 编辑、删除、启停评审指标 | `admin_required` | `BRANCHED` | `zp_honesty_assess_indicator` | [✨ LLM](docs/97fb03ced237b1e6.md) |
| `GET` | `/admin/honesty/userScore` | 评审界面用户得分详情 | `admin_required` | `BRANCHED` | `zp_honesty_assess_record`, `zp_honesty_assess_result`, `zp_honesty_indicator_score` | [✨ LLM](docs/dfcbe4380b66793d.md) |
| `POST` | `/admin/honesty/submitAssess` | 提交会员评审 | `admin_required` | `COMPLEX` | `zp_honesty_assess_indicator`, `zp_honesty_assess_record`, `zp_honesty_assess_result` ... | [✨ LLM](docs/4171a75fcaf87893.md) |
| `POST` | `/admin/honesty/finishAssess` | 结束评审 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_honesty_assess_record` ... | [✨ LLM](docs/7ad0169cc1fbc34f.md) |

## AdminImportController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/import_exl/getMemberImportExcel` | 获取导入会员的excel模板 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` | [✨ LLM](docs/1c5abedd4d2c20f6.md) |
| `POST` | `/admin/import_exl/offerPreview` | 预览导入任职 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/f94e346f9945c4a1.md) |
| `POST` | `/admin/import_exl/offerImport` | 导入任职 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/83f9d94d7daa1d9c.md) |
| `POST` | `/admin/import_exl/import_preview` | 预览导入会员 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_classification`, `xhy_global_config` ... | [✨ LLM](docs/657c1b05a12acfb1.md) |
| `POST` | `/admin/import_exl/import` | 导入会员 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/e8afe648a2278822.md) |
| `POST` | `/admin/import_exl/preview/question` | 预览导入题库 | `admin_required` | `COMPLEX` | `zp_questionnaire` | [✨ LLM](docs/b8afb528b3fc3132.md) |
| `POST` | `/admin/import_exl/import/question` | 导入题库 | `admin_required` | `COMPLEX` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/e7069056a49e5cfa.md) |
| `POST` | `/admin/import_exl/import/form` | 导入表单 | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/fb86262d366b26ff.md) |

## AdminInteractiveController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/interactive/updateArticleViewDisplay` |  | `admin_required` | `BRANCHED` | `zp_article_interactive` | [✨ LLM](docs/d515d91dff342d75.md) |
| `GET` | `/admin/interactive/list` | 浏览记录列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/fce97c21a4f66027.md) |

## AdminInvoiceAgencyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/invoiceAgency/existFeeName` | 已有费用事项 | `admin_required` | `SIMPLE_CRUD` | `xhy_invoice_agency` | [✨ LLM](docs/29b09c8b79991193.md) |
| `GET` | `/admin/invoiceAgency/feeList` | 代开费用列表 | `admin_required` | `BRANCHED` | `xhy_invoice_agency`, `xhy_user` | [✨ LLM](docs/39c49d86f99dfe67.md) |
| `POST` | `/admin/invoiceAgency/syncTaxLoginStatus` | 获取所有代开在税局的登录状态 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/cb7a660dcd85d5fa.md) |
| `GET` | `/admin/invoiceAgency/getAgencyInfo` | 代开详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/42e562b6322a203c.md) |
| `POST` | `/admin/invoiceAgency/syncInvoiceStatus` | 刷新开票状态 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/7a1282f828ba1ca5.md) |
| `GET` | `/admin/invoiceAgency/getAgencyDetail` | 获取代开申请单明细 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/7d2eae18707df954.md) |
| `POST` | `/admin/invoiceAgency/applyAgency` | 提交代开申请单 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/467ae7a743ab4974.md) |
| `POST` | `/admin/invoiceAgency/confirmAgency` | 确认代开申请 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/8a44cbf7905be97d.md) |
| `GET` | `/admin/invoiceAgency/getPayCode` | 获取支付码 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/f77c4a6665be5ca1.md) |
| `GET` | `/admin/invoiceAgency/getPayResult` | 获取支付结果 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/b358a7a454be7437.md) |
| `POST` | `/admin/invoiceAgency/agencyInvoice` | 开具代开发票 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/264f1567b1def991.md) |
| `GET` | `/admin/invoiceAgency/getLoginStatus` | 获取税局登录态 | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/d722242094348b35.md) |
| `GET` | `/admin/invoiceAgency/getAgencyInfoByUserId` | 根据userId获取代开相关信息 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/3baf0904306eb036.md) |
| `POST` | `/admin/invoiceAgency/addFee` | 添加代开费用 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/50c98d7c4f810615.md) |
| `POST` | `/admin/invoiceAgency/updateFee` | 编辑代开费用 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/cc39939f922c168a.md) |
| `POST` | `/admin/invoiceAgency/deleteFee` | 删除代开费用 | `admin_required` | `BRANCHED` | `xhy_invoice_agency` | [✨ LLM](docs/3af91e4a3d5968d5.md) |
| `GET` | `/admin/invoiceAgency/taxBureauRegions` | 电子税务局可选地区 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/a925bff04bd1adb3.md) |
| `GET` | `/admin/invoiceAgency/taxHappenRegions` | 税收发生地区域 | `admin_required` | `SIMPLE_CRUD` | `xhy_invoice_region` | [✨ LLM](docs/72eced5e9dc2631f.md) |
| `GET` | `/admin/invoiceAgency/agencySetting` | 获取代开设置 | `admin_required` | `SIMPLE_CRUD` | `xhy_invoice_agency_setting` | [✨ LLM](docs/7d4d19cc08e1e456.md) |
| `POST` | `/admin/invoiceAgency/saveSetting` | 保存开票设置 | `admin_required` | `BRANCHED` | `xhy_invoice_agency_setting` | [✨ LLM](docs/6ce19bf6ebcca00b.md) |
| `GET` | `/admin/invoiceAgency/contractSetting` | 获取劳务合同模板 | `admin_required` | `BRANCHED` | `xhy_labor_contract_template` | [✨ LLM](docs/257a1d1f654eae3e.md) |
| `POST` | `/admin/invoiceAgency/contractSetting` | 保存劳务合同模板 | `admin_required` | `COMPLEX` | `xhy_labor_contract_template` | [✨ LLM](docs/4d91834f4cccd27d.md) |
| `GET` | `/admin/invoiceAgency/exportFeeList` | 导出劳务代开发放（Excel，与当前搜索条件一致、含全部页） | `admin_required` | `COMPLEX` | `xhy_invoice_agency`, `xhy_user` | [✨ LLM](docs/acd8c3e9fd0e9ec3.md) |
| `POST` | `/admin/invoiceAgency/importFeeList` | 导入劳务代开发放（与导出表头一致） | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/b8e5089cc3b63ddf.md) |

## AdminJobController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/job/listV2` | 获取职务列表 | `admin_required` | `BRANCHED` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/ec6caabed992e66b.md) |
| `GET` | `/admin/job/branchAllJob` | 获取分支机构的所有职务（包括任职和会员等级） | `admin_required` | `BRANCHED` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/d04a2d0f34e2f3cb.md) |
| `POST` | `/admin/job/delete` | 删除职务 | `admin_required` | `COMPLEX` | `xhy_member`, `zp_job` | [✨ LLM](docs/0d892442e837c57f.md) |
| `POST` | `/admin/job/forbid` | 禁用职务 | `admin_required` | `BRANCHED` | `xhy_member`, `zp_job` | [✨ LLM](docs/0c89fba0265068bf.md) |
| `POST` | `/admin/job/add` | 添加职务 | `admin_required` | `COMPLEX` | `xhy_global_config`, `zp_job` | [✨ LLM](docs/a394614354d77a6b.md) |
| `POST` | `/admin/job/{id}/update` | 修改职务 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/3ce53077b7121e56.md) |
| `POST` | `/admin/job/move` | 职务上移 | `admin_required` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/f16166b7d230db7a.md) |
| `GET` | `/admin/job/memberJobs` | 获取会员的职务列表 | `admin_required` | `BRANCHED` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/76a17e9ba23705c7.md) |
| `GET` | `/admin/job/applyJobs` | 获取申请职务列表 | `admin_required` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/9798cdb33fb56d23.md) |
| `POST` | `/admin/job/updateApplyJobs` | 修改申请职务 | `admin_required` | `COMPLEX` | `zp_job` | [✨ LLM](docs/9f2eb014696ac5db.md) |
| `POST` | `/admin/job/deleteApplyJob` | 删除申请职务 | `admin_required` | `COMPLEX` | `zp_job` | [✨ LLM](docs/f5a47fcde5f32dc4.md) |
| `GET` | `/admin/job/needPayJobs` | 获取需要付费的职务列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `zp_job` | [✨ LLM](docs/2286fa08bbc6469a.md) |
| `GET` | `/admin/job/resetJobSort` | 重置职务排序 | `admin_required` | `BRANCHED` | `zp_job` | [✨ LLM](docs/c4323bd50662c238.md) |

## AdminKnowledgeRaceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/knowledgeRace/getKnowledgeRaceList` | 获取知识竞赛列表 | `admin_required` | `COMPLEX` | `xhy_knowledge_race`, `xhy_knowledge_race_examination`, `xhy_user_knowledge_race_result` ... | [✨ LLM](docs/1fdef716afe90358.md) |
| `POST` | `/admin/knowledgeRace/createKnowledgeRace` | 新建知识竞赛 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_knowledge_race`, `zp_activity_wxacode` ... | [✨ LLM](docs/9e102c24180ff990.md) |
| `POST` | `/admin/knowledgeRace/deleteKnowledgeRace` | 删除知识竞赛 | `admin_required` | `BRANCHED` | `xhy_knowledge_race`, `zp_activity_wxacode` | [✨ LLM](docs/08d1747b3087ca79.md) |
| `POST` | `/admin/knowledgeRace/updateKnowledgeRace` | 修改知识竞赛 | `admin_required` | `BRANCHED` | `xhy_knowledge_race` | [✨ LLM](docs/71a1dfa2e1d23369.md) |
| `POST` | `/admin/knowledgeRace/updateRacePublishStatus` | 修改知识竞赛的上下线 | `admin_required` | `BRANCHED` | `xhy_knowledge_race` | [✨ LLM](docs/8e90103daf5474c5.md) |
| `GET` | `/admin/knowledgeRace/getKnowledgeRaceDetail` | 获取知识竞赛细节 | `admin_required` | `SIMPLE_CRUD` | `xhy_knowledge_race` | [✨ LLM](docs/dfb8555719061061.md) |
| `GET` | `/admin/knowledgeRace/getRaceExamList` | 获取知识竞赛的考试轮次列表 | `admin_required` | `BRANCHED` | `xhy_knowledge_race_examination`, `zp_examination`, `zp_examination_result` | [✨ LLM](docs/960c9869cef171a0.md) |
| `GET` | `/admin/knowledgeRace/getKnowledgeRaceRankList` | 获取知识竞赛的结果排名 | `admin_required` | `COMPLEX` | `xhy_knowledge_race`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/4ad7f7a860079f13.md) |
| `POST` | `/admin/knowledgeRace/deleteRaceResult` | 删除某条知识竞赛排名 | `admin_required` | `COMPLEX` | `xhy_knowledge_race_examination`, `xhy_user_knowledge_race_result`, `zp_examination_result` | [✨ LLM](docs/757e56bd217405db.md) |
| `GET` | `/admin/knowledgeRace/exportRankList` | 导出知识竞赛的结果排名 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/1706fc4e8ad45afb.md) |
| `POST` | `/admin/knowledgeRace/createRaceExamination` | 创建知识竞赛的轮次考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/fe4051a8cce8ea16.md) |
| `POST` | `/admin/knowledgeRace/deleteRaceExamination` | 删除知识竞赛的轮次考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_knowledge_race_examination`, `xhy_point_relation` ... | [✨ LLM](docs/a6da0280cc2cf040.md) |
| `POST` | `/admin/knowledgeRace/updateRaceExamination` | 修改知识竞赛的轮次考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_exercise` ... | [✨ LLM](docs/4fcf9eb68b4c1360.md) |
| `GET` | `/admin/knowledgeRace/getSignUpCode` | 获取知识竞赛二维码 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_knowledge_race`, `zp_activity_wxacode` ... | [✨ LLM](docs/eba817c77b9c05ce.md) |

## AdminListColumnConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/listColumnConfig/getListColumns` | 获取列表的列配置 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/28b6184f1251f94f.md) |
| `POST` | `/admin/listColumnConfig/updateListColumns` | 修改列表的列配置 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/9e525f8b3155ee66.md) |
| `POST` | `/admin/listColumnConfig/searchAbleFields` | 获取可搜索的字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` ... | [✨ LLM](docs/1dd887895566ba8c.md) |

## AdminMeetingSeatController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/meetingSeat/initLayout` | 初始化或更新座位布局 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` | [✨ LLM](docs/2972c3eca3494cb1.md) |
| `GET` | `/admin/meetingSeat/layout` | 获取座位布局 | `admin_required` | `SIMPLE_CRUD` | `xhy_meeting_seat_layout` | [✨ LLM](docs/80f4ada1b27094e6.md) |
| `GET` | `/admin/meetingSeat/seatList` | 获取座位列表 | `admin_required` | `COMPLEX` | `xhy_meeting_seat`, `xhy_meeting_seat_layout`, `xhy_sign_up_user` ... | [✨ LLM](docs/6d4f10e323bb2c4d.md) |
| `GET` | `/admin/meetingSeat/customerList` | 宾客列表 | `admin_required` | `COMPLEX` | `xhy_meeting_seat`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/4ea5f458ddf95029.md) |
| `POST` | `/admin/meetingSeat/assignSeat` | 分配座位（选人入座） | `admin_required` | `COMPLEX` | `xhy_meeting_seat`, `xhy_meeting_seat_layout`, `xhy_sign_up_user` | [✨ LLM](docs/c7e90a249aefa8a5.md) |
| `POST` | `/admin/meetingSeat/moveSeat` | 移动座位（从A座位移动到B座位） | `admin_required` | `COMPLEX` | `xhy_meeting_seat` | [✨ LLM](docs/8c1a286289fcb0f7.md) |
| `POST` | `/admin/meetingSeat/swapSeat` | 交换座位（两个座位都有人） | `admin_required` | `COMPLEX` | `xhy_meeting_seat` | [✨ LLM](docs/41d3d07533f1358e.md) |
| `POST` | `/admin/meetingSeat/clearSeat` | 清空座位 | `admin_required` | `COMPLEX` | `xhy_meeting_seat` | [✨ LLM](docs/29cf9ea071da5646.md) |
| `POST` | `/admin/meetingSeat/setSeatDisabled` | 设置座位禁止/解禁排座 | `admin_required` | `COMPLEX` | `xhy_meeting_seat`, `xhy_meeting_seat_layout` | [✨ LLM](docs/92ff143010b95f89.md) |
| `POST` | `/admin/meetingSeat/setCheckInAnchor` | 设置签到自动排座锚点 | `admin_required` | `COMPLEX` | `xhy_meeting_seat`, `xhy_meeting_seat_layout` | [✨ LLM](docs/172491d8eccbb85e.md) |
| `POST` | `/admin/meetingSeat/clearCheckInAnchor` | 清除签到自动排座锚点 | `admin_required` | `COMPLEX` | `xhy_meeting_seat_layout` | [✨ LLM](docs/49925a6c37692443.md) |
| `GET` | `/admin/meetingSeat/statistics` | 获取排座统计信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_meeting_seat`, `xhy_meeting_seat_layout` | [✨ LLM](docs/63324b09a9b722f3.md) |
| `GET` | `/admin/meetingSeat/exportToExcel` | 导出会议排座excel | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/880934a02d24edd8.md) |

## AdminMemberApplyConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/user_apply_config/updateApplyConfig` | 编辑入会申请流程 | `admin_required` | `COMPLEX` | `xhy_global_config` | [✨ LLM](docs/0b33152a354a662e.md) |
| `GET` | `/admin/user_apply_config/describe/template` | 获取入会申请前言模板 | `admin_required` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/88dac381a10d53b7.md) |
| `GET` | `/admin/user_apply_config/getApplyDescribeDetail` | 获取入会申请前言/结语 | `admin_required` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/68f913f23b95e4b6.md) |
| `POST` | `/admin/user_apply_config/addApplyDescribe` | 保存入会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/bcc89a3736e9bae2.md) |
| `POST` | `/admin/user_apply_config/updateApplyDescribe` | 编辑入会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/74fc1da497497d61.md) |
| `GET` | `/admin/user_apply_config/getAnswerDetail` | 获取用户申请的表单答卷 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/37be0043244b2124.md) |
| `POST` | `/admin/user_apply_config/refuse` | 入会/入驻审核拒绝 | `admin_required` | `COMPLEX` | `xhy_member_apply`, `zp_pay_notify` | [✨ LLM](docs/9c9d83051b6ce5d2.md) |
| `POST` | `/admin/user_apply_config/ignore` | 入会/入驻审核忽略 | `admin_required` | `BRANCHED` | `xhy_member_apply` | [✨ LLM](docs/b3458b76e176da35.md) |
| `GET` | `/admin/user_apply_config/exportApplyInfoToWord` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/fc61364f09d9b624.md) |
| `GET` | `/admin/user_apply_config/applyTypes` | 获取入会申请类型列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/9802f3a2a039b866.md) |
| `POST` | `/admin/user_apply_config/addApplyType` | 增加入会申请类型 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/df57ed2b5d97322e.md) |
| `POST` | `/admin/user_apply_config/updateApplyType` | 修改入会申请类型 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_member_apply`, `xhy_member_apply_type` | [✨ LLM](docs/04546695592066f0.md) |
| `POST` | `/admin/user_apply_config/updateApplyEnable` | 修改入会申请类型 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member_apply_type` | [✨ LLM](docs/acdbc442809df8dc.md) |
| `POST` | `/admin/user_apply_config/moveApplyType` | 修改入会申请类型排序 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/631525085b8e4bb7.md) |

## AdminMemberApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/apply_user/list` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/ce08ed30f64c7d8b.md) |
| `GET` | `/admin/apply_user/export` |  | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/5e6988bbed2ae4fa.md) |
| `POST` | `/admin/apply_user/updateMemberApplyFieldAnswer` | 编辑入会申请业务字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_actor_type`, `xhy_actor_type_ref` ... | [✨ LLM](docs/b60e238ce70a7bcc.md) |
| `POST` | `/admin/apply_user/audit` | 入会/入驻审核通过 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/f4b2af02739c0fab.md) |
| `GET` | `/admin/apply_user/{id}/closeApply` | 根据用户入会申请表记录的 id 修改审核状态为已关闭 | `admin_required` | `BRANCHED` | `xhy_member_apply` | [✨ LLM](docs/dfa560c547bdfde3.md) |
| `POST` | `/admin/apply_user/updateShareUser` | 修改渠道来源 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_global_form_config`, `xhy_member_apply` ... | [✨ LLM](docs/6f40cb8ddad3dec1.md) |
| `POST` | `/admin/apply_user/payByAdmin` | 秘书处代支付 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/4600987e3e2a3268.md) |
| `POST` | `/admin/apply_user/batchResendPayNotice` | 批量再次发送入会缴费通知 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_apply` ... | [✨ LLM](docs/2a0dfbafb65ee907.md) |

## AdminMemberClassHourController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/classHour/list` | 学时汇总列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_class_hour` ... | [✨ LLM](docs/f294b9fa021816fc.md) |
| `GET` | `/admin/classHour/detail` | 单个主体学时明细 | `admin_required` | `BRANCHED` | `xhy_member_class_hour` | [✨ LLM](docs/30df7da7d2228a34.md) |
| `POST` | `/admin/classHour/add` | 添加学时明细 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_class_hour`, `xhy_user` | [✨ LLM](docs/3f3f791c26963f9c.md) |
| `POST` | `/admin/classHour/delete` | 删除学时明细 | `admin_required` | `COMPLEX` | `xhy_member_class_hour` | [✨ LLM](docs/9bc6a0e447ca6fc9.md) |
| `POST` | `/admin/classHour/updateContent` | 编辑学时事项 | `admin_required` | `BRANCHED` | `xhy_member_class_hour` | [✨ LLM](docs/07c29f9e29bbeb9f.md) |
| `POST` | `/admin/classHour/update` | 编辑学时明细（事项/学时类型/学时年度，已占用学时不允许改类型与年度） | `admin_required` | `COMPLEX` | `xhy_member_class_hour` | [✨ LLM](docs/f5af9392dd20f496.md) |
| `POST` | `/admin/classHour/excelImport` | 导入学时明细 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/75cf11516830fc75.md) |
| `GET` | `/admin/classHour/excelExport` | 导出学时明细 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_class_hour` ... | [✨ LLM](docs/0fce3cdee670bd5b.md) |
| `POST` | `/admin/classHour/excelExportTask` | 导出学时明细（异步任务） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/bbe266cefad0d59a.md) |

## AdminMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/user/getPoliticGroup` | 获取政治面貌 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/c91a73f68eafde93.md) |
| `GET` | `/admin/user/companyBusiness` | 获取单位的工商信息 | `public_ignore_path` | `COMPLEX` | `xhy_company_business` | [✨ LLM](docs/5bd7a47ff8dac2ff.md) |
| `POST` | `/admin/user/memberList` | 会员列表 --- | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/0bc6c104fa6878e1.md) |
| `POST` | `/admin/user/memberJobCount` | 会员等级人数统计 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/a2229b7f2adad6bc.md) |
| `GET` | `/admin/user/offerList` | 单位会员下的任职人员列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_user` ... | [✨ LLM](docs/0568e295bfe9c971.md) |
| `GET` | `/admin/user/memberCardInfo` | 会员卡片信息 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_apply`, `xhy_member_offer` ... | [✨ LLM](docs/a57920d2040017b8.md) |
| `GET` | `/admin/user/memberProcessList` | 会员申请流程列表 | `admin_required` | `COMPLEX` | `xhy_change_apply`, `xhy_member_apply`, `xhy_member_depart_apply` ... | [✨ LLM](docs/280c8fc7cc9fefbc.md) |
| `GET` | `/admin/user/getLatestUpdate` | 获取最新动态 | `admin_required` | `COMPLEX` | `xhy_continue_education`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/feb36b71b7ae997d.md) |
| `GET` | `/admin/user/userAttendList` | 会员动态列表，按 memberId 查询；year 为空查全部，有值按自然年 | `admin_required` | `COMPLEX` | `xhy_continue_education`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/f2af2bdcc090cda8.md) |
| `GET` | `/admin/user/attendYearReport` | 会员动态年度报告（按年、按类型计数） | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_apply`, `xhy_member_offer` ... | [✨ LLM](docs/4d3d44a322cda913.md) |
| `POST` | `/admin/user/deleteUserAttend` | 删除会员动态（仅超管）。单位会员传入 memberId 时删除该单位同一主体下全部参与者动态 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user_attend` | [✨ LLM](docs/f87c06038774bc5d.md) |
| `GET` | `/admin/user/exportAttends` | 导出最新动态 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_continue_education`, `xhy_member` ... | [✨ LLM](docs/367136d6d7d8fb36.md) |
| `POST` | `/admin/user/exportAttendsBySearch` | 按会员列表筛选条件导出会员动态（跨页，异步任务） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/bec1ddecc3b7a424.md) |
| `GET` | `/admin/user/userCard` | 用户卡片信息 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/c6f2c2fb43b45456.md) |
| `GET` | `/admin/user/getMemberUsers` | 获取会员的代表人和联系人 | `admin_required` | `BRANCHED` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/b267044f9c32978c.md) |
| `GET` | `/admin/user/getUserLatestUpdate` | 获取用户最新动态 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_user` | [✨ LLM](docs/52d0015990340fa7.md) |
| `GET` | `/admin/user/staffList/{id}` | 根据companyId分页查询单位员工 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/57ddff62e5cd44e2.md) |
| `GET` | `/admin/user/findMemberUsers` | 根据userName或者companyName或者手机号查询人员 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/bbaba618a714c9db.md) |
| `GET` | `/admin/user/memberFields` | 获取会员字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` | [✨ LLM](docs/035cb2ba122f5920.md) |
| `GET` | `/admin/user/memberDetail` | 获取会员详情 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/b5bfb22c7b9e697d.md) |
| `POST` | `/admin/user/createMember` | 新增会员 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/0203a046185fb67d.md) |
| `POST` | `/admin/user/addContact` | 添加联络人 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/54eb40cba3e52505.md) |
| `POST` | `/admin/user/updateContactTag` | 修改联络人标签 | `admin_required` | `BRANCHED` | `xhy_member_user` | [✨ LLM](docs/cb7fff5980fb393d.md) |
| `POST` | `/admin/user/deleteContact` | 删除联络人 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/0633696db51c2262.md) |
| `POST` | `/admin/user/updateBizFieldAnswer` | 编辑会员业务字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/553f8d6f48296a18.md) |
| `POST` | `/admin/user/updateShowType` | 修改会员展示类型 | `admin_required` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/339b703455ee621e.md) |
| `POST` | `/admin/user/updateDelegateBirthdayLunar` | 修改会员代表人生日类型 0 阳历 1 阴历 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/5bd7715540d225cf.md) |
| `POST` | `/admin/user/changeDelegate` | 更换代表人 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_global_config` ... | [✨ LLM](docs/11f691279492e116.md) |
| `POST` | `/admin/user/batchGenerateMemberRegion` | 批量生成会员区域 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/e6b72358e4ebbcad.md) |
| `GET` | `/admin/user/regionList` | 可筛选的区域列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_phone_list_config` ... | [✨ LLM](docs/efc4e8d8031911d3.md) |
| `GET` | `/admin/user/nativeList` | 可筛选的籍贯列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_phone_list_config` ... | [✨ LLM](docs/7a30c162e4bef3e2.md) |
| `POST` | `/admin/user/deleteMember` | 删除会员 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/8a2d9f4f840d0e2d.md) |
| `POST` | `/admin/user/updateCustomFee` | 修改自定义会费 | `admin_required` | `COMPLEX` | `xhy_member` | [✨ LLM](docs/d1c6a20b9883dc36.md) |
| `POST` | `/admin/user/batchTransferMember` | 批量转会/批量修改任职 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/9258a3dae3f24319.md) |
| `POST` | `/admin/user/move` | 修改会员排序号 | `admin_required` | `BRANCHED` | `xhy_member` | [✨ LLM](docs/47101cc423ded115.md) |
| `POST` | `/admin/user/depart` | 会员退会 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/a36b022365b70cd9.md) |
| `GET` | `/admin/user/departRefund/orderList` | 会员退会退费可选订单 | `admin_required` | `COMPLEX` | `xhy_member_apply`, `xhy_membership_payment`, `zp_job` ... | [✨ LLM](docs/9a35138b543c5272.md) |
| `POST` | `/admin/user/departRefund` | 会员退会退费 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/1f0e7f5ce7843e2d.md) |
| `POST` | `/admin/user/batchDepart` | 会员批量退会 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_global_config` ... | [✨ LLM](docs/c3044b42c5733363.md) |
| `POST` | `/admin/user/recoverMember` | 恢复退会会员 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/30c976a41ea287a7.md) |
| `POST` | `/admin/user/list_for_map` | 会员地图 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_company_party`, `xhy_member` ... | [✨ LLM](docs/dcb19e3d4f923cf0.md) |
| `POST` | `/admin/user/update_mobile_private` | 手机号隐藏 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/097e1f5242ed6d74.md) |
| `POST` | `/admin/user/updateExpireTime` | 批量修改有效期 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member` | [✨ LLM](docs/be482754ce9f3eff.md) |
| `POST` | `/admin/user/updatePayedTo` | 更新会员缴费截止日期 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member` | [✨ LLM](docs/069f5cd33d18ddbd.md) |
| `POST` | `/admin/user/updateNote` | 修改备注 | `admin_required` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/692994370b180b9d.md) |
| `POST` | `/admin/user/batchUpdatePayedTo` | 批量更新会员缴费截止日期 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member` | [✨ LLM](docs/25f3e41c277a8ee9.md) |
| `POST` | `/admin/user/getUserListForExport` | 导出会员列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/a0b824afaebc70d8.md) |
| `GET` | `/admin/user/getUserArchivesList` | 获取会员档案 | `admin_required` | `SIMPLE_CRUD` | `zp_user_archives` | [✨ LLM](docs/ed8097aee4f1d3b6.md) |
| `POST` | `/admin/user/addUserArchives` | 添加会员档案 | `admin_required` | `BRANCHED` | `zp_user_archives` | [✨ LLM](docs/8873972dc8951715.md) |
| `POST` | `/admin/user/updateUserArchives` | 修改会员档案 | `admin_required` | `SIMPLE_CRUD` | `zp_user_archives` | [✨ LLM](docs/c01ff9d01fa49196.md) |
| `POST` | `/admin/user/deleteUserArchives` | 删除会员档案 | `admin_required` | `SIMPLE_CRUD` | `zp_user_archives` | [✨ LLM](docs/8fa21aa316eadb65.md) |
| `GET` | `/admin/user/getUserListByKeyword` | 根据姓名、手机号或身份证搜索用户信息，最多20条 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/21500c76e2bfcdab.md) |
| `POST` | `/admin/user/sortByName` | 根据会员姓名调整排序号 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_job` | [✨ LLM](docs/b8baadda4ef4c0a5.md) |
| `POST` | `/admin/user/reSort` | 根据现有排序号，重排同一职务下的会员序号 | `admin_required` | `COMPLEX` | `xhy_member`, `zp_job` | [✨ LLM](docs/de2c8b8e4029c6b2.md) |
| `GET` | `/admin/user/loginLogs` | 小程序登录日志 | `admin_required` | `SIMPLE_CRUD` | `zp_login` | [✨ LLM](docs/4d8fb7941f07a371.md) |
| `GET` | `/admin/user/exportMemberInfo` | 会员信息导出word | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/e5b5f3db9c7c83a4.md) |
| `POST` | `/admin/user/exportMemberProfile` | 会员信息表导出（会员视图单份，异步任务出 PDF） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/41023f41af5c9820.md) |
| `POST` | `/admin/user/exportMemberProfileBySearch` | 会员信息表导出（会员列表按当前筛选条件导出全部，异步任务，一人一份 PDF 打包 zip） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/552892d09a62ea76.md) |
| `POST` | `/admin/user/authCompanyEmployee` | 认证单位的单位员工 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/b1ee4983a77e1c36.md) |
| `POST` | `/admin/user/batchAuthCompanyEmployee` | 批量认证单位的单位员工 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/6452122ab5e5400d.md) |
| `POST` | `/admin/user/deleteCompanyEmployee` | 删除单位的单位员工 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/595576b18f3203cb.md) |
| `GET` | `/admin/user/getMemberUserByIds` | 根据id批量获取用户信息 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b7dabb9c1f90fab7.md) |
| `POST` | `/admin/user/allocateAdmin` | 给会员分配管理员 | `admin_required` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/4e80401895e9361a.md) |
| `GET` | `/admin/user/committeeMembers` | 获取关注专委会的会员列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_form_field` ... | [✨ LLM](docs/700870904005dbe2.md) |
| `GET` | `/admin/user/committeeMemberDetail` | 获取关注专委会的会员详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user` | [✨ LLM](docs/3608a93087f3f866.md) |
| `GET` | `/admin/user/committeeFollowLogs` | 获取专委会关注/取关记录 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/c2caa794f4a96c7b.md) |
| `GET` | `/admin/user/getExistCompanyMember` | 跟进单位名称查询单位会员的单位信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member` | [✨ LLM](docs/ff38cb766bbfaddc.md) |
| `GET` | `/admin/user/getCompanyMembers` | 根据单位名称模糊查询，获取单位会员列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `zp_organization_job` | [✨ LLM](docs/3d4796cbe86cf18d.md) |
| `GET` | `/admin/user/getUserMobile` | 根据userId获取用户手机号 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/59548b259fdbf4b0.md) |
| `GET` | `/admin/user/exportMemberFeeExpireRecord` | 导出会费逾期记录 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_global_config` ... | [✨ LLM](docs/01a1e4bc8f9ce730.md) |
| `GET` | `/admin/user/showMemberInfo` | 根据手机号或者单位名称查看会员信息  type : 1 手机号  2 单位名称 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/65055ab07f67b631.md) |
| `GET` | `/admin/user/getGeoInfo` | 根据地址获取经纬度 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/92e39f296c615f23.md) |
| `GET` | `/admin/user/getGeoInfoByLocation` | 根据经纬度获取地址 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/e8e28791b8afb231.md) |

## AdminMemberDepartApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/memberDepartApply/detail` | 退会申请详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/aa410a6465fa4ba5.md) |
| `GET` | `/admin/memberDepartApply/exportWord` | 导出退会申请Word | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/571774cb9aaa2789.md) |

## AdminMemberDepartApplyTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/memberDepartApplyType/applyTypes` | 获取退会申请类型列表 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/16ff44f3c0ff3639.md) |
| `GET` | `/admin/memberDepartApplyType/chosenAbleFields` | 获取可重新添加的退会默认字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_member_depart_apply_type` | [✨ LLM](docs/1f7f7145d62ddbf2.md) |
| `POST` | `/admin/memberDepartApplyType/updateDocTemplate` | 上传或删除退会申请Word模板 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_member_depart_apply_type` | [✨ LLM](docs/60a36626b92eb029.md) |
| `GET` | `/admin/memberDepartApplyType/getDescribe` | 获取退会申请前言/结语 | `admin_required` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/33927fdd891c9378.md) |
| `POST` | `/admin/memberDepartApplyType/addDescribe` | 保存退会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/118dfed903985ce2.md) |
| `POST` | `/admin/memberDepartApplyType/updateDescribe` | 编辑退会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/a109888dc12e70a4.md) |

## AdminMemberDepartController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/departUser/list` | 会员退会列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_apply` ... | [✨ LLM](docs/6fd188adb8da50d2.md) |
| `GET` | `/admin/departUser/detailByMemberId` | 根据会员id获取退会详情 | `admin_required` | `SIMPLE_CRUD` | `zp_user_depart` | [✨ LLM](docs/1fb6eaad98e22aa1.md) |
| `POST` | `/admin/departUser/delete` | 删除会员退会 | `admin_required` | `BRANCHED` | `zp_user_depart` | [✨ LLM](docs/ff099a4e1be5bef7.md) |
| `POST` | `/admin/departUser/update` | 编辑会员退会 | `admin_required` | `BRANCHED` | `zp_user_depart` | [✨ LLM](docs/99ed8c8bd6f0e1c3.md) |

## AdminMemberFollowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/memberFollow/list` | 个人/单位跟进列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_follow_type` ... | [✨ LLM](docs/3a6f67f463c8ad3d.md) |
| `GET` | `/admin/memberFollow/listByMember` | 根据会员获取跟进列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_follow_type` ... | [✨ LLM](docs/7fd1a0c9b550c131.md) |
| `GET` | `/admin/memberFollow/export` | 导出跟进列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/8808b8d16283959d.md) |
| `POST` | `/admin/memberFollow/import` | 导入跟进记录 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/6f71256d46a399f8.md) |
| `POST` | `/admin/memberFollow/create` | 创建跟进记录 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/ec10d8cf7386af6e.md) |
| `POST` | `/admin/memberFollow/createByMember` | 根据会员创建跟进记录 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/c895f5fd0faceb00.md) |
| `POST` | `/admin/memberFollow/update` | 修改跟进记录 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/7d0dece76915fd19.md) |
| `POST` | `/admin/memberFollow/delete` | 删除跟进记录 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/a0077c2492f1a02e.md) |
| `GET` | `/admin/memberFollow/type/list` | 跟进类型列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_member_follow_type` | [✨ LLM](docs/ad40cb3d5fb8c018.md) |
| `POST` | `/admin/memberFollow/type/create` | 创建跟进类型 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_member_follow_type` ... | [✨ LLM](docs/9cfe2baa505dfeb5.md) |
| `POST` | `/admin/memberFollow/type/update` | 修改跟进类型 | `admin_required` | `COMPLEX` | `xhy_member_follow_type` | [✨ LLM](docs/4ba79602ddff3ee6.md) |
| `POST` | `/admin/memberFollow/type/delete` | 删除跟进类型 | `admin_required` | `BRANCHED` | `xhy_member_follow_type` | [✨ LLM](docs/f681a926007af425.md) |

## AdminMemberGuideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/member_guide/getJobList` | 搜索会员 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/c34a1429b301cc94.md) |
| `GET` | `/admin/member_guide/list` | 获取会员风采列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/6f7557b54b76b35e.md) |
| `GET` | `/admin/member_guide/{id}/detail` | 会员风采详情 | `admin_required` | `COMPLEX` | `xhy_user`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/adea0c60352561b6.md) |
| `GET` | `/admin/member_guide/{user_id}/userDetail` | 根据userid查看详情 | `admin_required` | `SIMPLE_CRUD` | `xhy_user`, `zp_member_guide` | [✨ LLM](docs/cbec80d9f89d84b7.md) |
| `POST` | `/admin/member_guide/{id}/delete` | 删除会员风采 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/47518d908c87e6d3.md) |
| `POST` | `/admin/member_guide/add` | 添加会员风采 | `admin_required` | `COMPLEX` | `xhy_member`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/83b7e8e2b628fec0.md) |
| `POST` | `/admin/member_guide/online` | 修改会员风采上下线状态 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/9785f9d450505bf5.md) |
| `POST` | `/admin/member_guide/update` | 修改会员风采 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/2cacad1aee5a2d14.md) |
| `POST` | `/admin/member_guide/updateSort` | 修改会员风采的排序号 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/dbfa49007a1c9c9e.md) |
| `POST` | `/admin/member_guide/batchCreateMemberGuide` | 批量生成会员风采 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/e1db244c105edaca.md) |
| `POST` | `/admin/member_guide/batchPublish` | 批量上下线 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/af231cd83fd466aa.md) |
| `POST` | `/admin/member_guide/batchDelete` | 批量删除 | `admin_required` | `COMPLEX` | `zp_member_guide` | [✨ LLM](docs/70b35b7d0fe2b151.md) |
| `POST` | `/admin/member_guide/sortOrderSorts` | 重新整理会员风采排序 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/ed83074d45f1056d.md) |

## AdminMemberNoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/memberNo/judgeMemberNo` | 校验会员编号 | `admin_required` | `BRANCHED` | `xhy_member` | [✨ LLM](docs/33c891c97b05d1c3.md) |
| `POST` | `/admin/memberNo/batchGenMemberNo` | 批量生成会员编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/a67be42945aa0a70.md) |
| `POST` | `/admin/memberNo/getCurrentMemberNo` | 获取自动生成的编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/d716593274f2a401.md) |
| `GET` | `/admin/memberNo/getPrimaryNo` | 获取当前会员在总会的会员编号 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/9c2402911d852f24.md) |

## AdminMemberOfferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/memberOffer/offerList` | 任职列表 --- | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/3d0ae08e3b4f8455.md) |
| `POST` | `/admin/memberOffer/sortByName` | 任职列表按姓氏拼音排序 | `admin_required` | `COMPLEX` | `xhy_member_offer`, `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/99d410ad0e45f7a4.md) |
| `POST` | `/admin/memberOffer/getCurrentOfferNo` | 获取自动生成的任职编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/d03cb5d2be5cd0cb.md) |
| `POST` | `/admin/memberOffer/batchGenOfferNo` | 批量生成任职编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/546512faaed82687.md) |
| `POST` | `/admin/memberOffer/judgeOfferNo` | 校验任职编号是否已被占用 | `admin_required` | `BRANCHED` | `xhy_member_offer` | [✨ LLM](docs/08b33fb862548fd9.md) |
| `POST` | `/admin/memberOffer/updateOfferNo` | 保存任职编号 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/47f38e8e3a3fc9f5.md) |
| `GET` | `/admin/memberOffer/offerDetail` | 获取任职详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/6d5d76c44ed836d1.md) |
| `GET` | `/admin/memberOffer/exportOfferInfo` | 任职信息导出word | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/ecd387a24ab9a801.md) |
| `POST` | `/admin/memberOffer/addOffer` | 新增任职 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/971eec0ad012d4a6.md) |
| `POST` | `/admin/memberOffer/quickAddOffer` | 会员列表快捷新增任职 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/6461ab8c1a365614.md) |
| `POST` | `/admin/memberOffer/deleteOffer` | 删除任职 | `admin_required` | `COMPLEX` | `xhy_member_offer` | [✨ LLM](docs/c0811881ae871c96.md) |
| `POST` | `/admin/memberOffer/offerDepart` | 任职离任 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member_offer` | [✨ LLM](docs/7b866bb0df33eba9.md) |
| `POST` | `/admin/memberOffer/batchOfferDepart` | 任职批量离任 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member_offer` | [✨ LLM](docs/c88d0c938b98ea77.md) |
| `GET` | `/admin/memberOffer/applyList` | 申请列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/e2dccda85e5da26e.md) |
| `GET` | `/admin/memberOffer/exportApplyList` | 导出申请列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/469951d089de8373.md) |
| `GET` | `/admin/memberOffer/getApplyAnswers` | 获取申请答案详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/3f660a7242fd3416.md) |
| `POST` | `/admin/memberOffer/audit` | 任职审核 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/78d5f2870b41bac1.md) |
| `GET` | `/admin/memberOffer/getApplyFields` | 获取申请字段 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/6e7a2f999f7cd672.md) |
| `POST` | `/admin/memberOffer/saveApplyDocTemplate` | 保存申请扫描件模版 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_global_form_config` | [✨ LLM](docs/4c1cadbb973a2e4d.md) |
| `GET` | `/admin/memberOffer/getApplyDocTemplate` | 获取申请扫描件模版 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_global_form_config` | [✨ LLM](docs/4c3751a95a65bd35.md) |
| `POST` | `/admin/memberOffer/updateOfferLink` | 修改任职关联的会籍 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer` | [✨ LLM](docs/14027a41bffeb80b.md) |
| `POST` | `/admin/memberOffer/changeOfferUser` | 更换任职人员（仅替换人员，任职信息不变） | `admin_required` | `COMPLEX` | `xhy_member_offer`, `xhy_user` | [✨ LLM](docs/31d9805396909f45.md) |
| `GET` | `/admin/memberOffer/getUserOffers` | 获取用户全部任职信息 | `admin_required` | `COMPLEX` | `xhy_member_offer`, `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/bcd041804cd30ea6.md) |
| `POST` | `/admin/memberOffer/getUserListForExport` | 导出会员列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/8a985a955f414399.md) |
| `GET` | `/admin/memberOffer/candidate/list` | 任职候选列表 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate`, `xhy_user`, `zp_job` | [✨ LLM](docs/f13ea664dc5efa49.md) |
| `POST` | `/admin/memberOffer/candidate/add` | 手工新增任职候选 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate`, `xhy_user`, `zp_chamber_branch` ... | [✨ LLM](docs/ca8f10d6e127fd32.md) |
| `POST` | `/admin/memberOffer/candidate/delete` | 淘汰任职候选 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate` | [✨ LLM](docs/b9e8db84f21505b0.md) |
| `POST` | `/admin/memberOffer/candidate/batchDelete` | 批量淘汰任职候选 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate` | [✨ LLM](docs/a6951887ddd385c2.md) |
| `POST` | `/admin/memberOffer/candidate/promote` | 候选转正 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/23f7e3cbe5d31ba6.md) |
| `POST` | `/admin/memberOffer/candidate/batchPromote` | 批量候选转正 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/e2e1d0b4c62096f7.md) |
| `POST` | `/admin/memberOffer/candidate/import` | 导入任职候选 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate`, `xhy_user`, `zp_chamber_branch` ... | [✨ LLM](docs/e5e8a70bf02c64ee.md) |
| `POST` | `/admin/memberOffer/candidate/importFromOffers` | 从本届正式任职带入候选 | `admin_required` | `COMPLEX` | `xhy_member_offer`, `xhy_member_offer_candidate`, `zp_chamber_branch` ... | [✨ LLM](docs/ce0f665f8cb95284.md) |
| `GET` | `/admin/memberOffer/vote/page` | 任职投票评选列表 | `admin_required` | `COMPLEX` | `xhy_member_offer_vote`, `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/a151f7d4a23fa159.md) |
| `POST` | `/admin/memberOffer/vote/launch` | 发起任职投票评选 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_offer_candidate` ... | [✨ LLM](docs/bcce1bf9227a937f.md) |
| `GET` | `/admin/memberOffer/vote/qrCode` | 获取任职投票二维码 | `admin_required` | `COMPLEX` | `xhy_member_offer_vote`, `xhy_vote_group`, `zp_chamber` | [✨ LLM](docs/491f3e169730e63f.md) |
| `POST` | `/admin/memberOffer/vote/delete` | 删除任职投票组 | `admin_required` | `COMPLEX` | `xhy_member_offer_vote`, `xhy_vote_group` | [✨ LLM](docs/3e7d5ab0ecb30f0c.md) |
| `GET` | `/admin/memberOffer/payStat/page` | 任职缴费统计 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/f1867eb4c349d513.md) |
| `GET` | `/admin/memberOffer/payStat/paymentList` | 任职缴费明细 | `admin_required` | `COMPLEX` | `xhy_member_offer`, `xhy_membership_payment`, `xhy_org_session` ... | [✨ LLM](docs/31ee93026fcdd65c.md) |
| `POST` | `/admin/memberOffer/payStat/export` | 任职缴费统计导出（异步导出任务） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_org_session` ... | [✨ LLM](docs/467dcab2b42db8b9.md) |

## AdminMemberRelationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/relation/list` | 关系列表 | `admin_required` | `SIMPLE_CRUD` | `zp_relation` | [✨ LLM](docs/7f10fa3e783680c1.md) |
| `POST` | `/admin/relation/create` | 创建关系 | `admin_required` | `SIMPLE_CRUD` | `zp_relation` | [✨ LLM](docs/517e421d8ae78f19.md) |
| `POST` | `/admin/relation/update` | 编辑关系 | `admin_required` | `COMPLEX` | `zp_member_user_relation`, `zp_relation` | [✨ LLM](docs/e9e38f8df0e4a382.md) |
| `GET` | `/admin/relation/user/relations` | 已绑定的会员关系列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/05154a079e9eee0b.md) |
| `POST` | `/admin/relation/user/create` | 绑定会员关系 | `admin_required` | `BRANCHED` | `zp_member_user_relation`, `zp_relation` | [✨ LLM](docs/afbee9ca147dffe3.md) |
| `POST` | `/admin/relation/user/delete` | 删除绑定关系 | `admin_required` | `BRANCHED` | `zp_member_user_relation` | [✨ LLM](docs/fe3ed66faea37fe3.md) |

## AdminMemberServiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/member/service/type/list` | 服务类型列表 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/d6a42d619345a3b5.md) |
| `GET` | `/admin/member/service/list` | 服务列表 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `zp_member_service` ... | [✨ LLM](docs/a5c2af4a4c7ce105.md) |
| `GET` | `/admin/member/service/wxCode` | 获取服务窗口小程序码，缺失时生成并保存 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_tech_support_chamber`, `xhy_user` ... | [✨ LLM](docs/b9702f6b366c923b.md) |
| `GET` | `/admin/member/service/detail` |  | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/48b40eb61aeaf36b.md) |
| `GET` | `/admin/member/service/exportFormAnswer` | 导出咨询表单 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/153c63c61c288e61.md) |
| `POST` | `/admin/member/service/create` | 创建服务 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_static_form_field` ... | [✨ LLM](docs/edeff86fe48a3373.md) |
| `POST` | `/admin/member/service/update` | 编辑服务 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_static_form_field` ... | [✨ LLM](docs/1404b2ef65914068.md) |
| `POST` | `/admin/member/service/online` | 服务上下线 | `admin_required` | `BRANCHED` | `zp_member_service` | [✨ LLM](docs/a5186abc30adfc1b.md) |
| `POST` | `/admin/member/service/delete` | 服务删除 | `admin_required` | `COMPLEX` | `zp_member_service` | [✨ LLM](docs/b6b2bdf392cbe1eb.md) |
| `POST` | `/admin/member/service/move` | 服务移动排序 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `zp_member_service` ... | [✨ LLM](docs/432618937694ccac.md) |
| `POST` | `/admin/member/service/type/delete` | 删除服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/9c3144b25913153c.md) |
| `POST` | `/admin/member/service/type/create` | 增加服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/c1de108f478d3985.md) |
| `POST` | `/admin/member/service/type/update` | 编辑服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/3757b2638c600f35.md) |
| `GET` | `/admin/member/service/type/detail` | 服务类型详情，用于还原设置 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/7822caa94bd322b0.md) |
| `GET` | `/admin/member/service/consultList` | 会员咨询列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/1b8b22eb516ed164.md) |
| `GET` | `/admin/member/service/receptionCompanyList` | 可改派接待单位列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/0cb73e1286ec3571.md) |
| `POST` | `/admin/member/service/changeReceptionCompany` | 更换咨询接待单位 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/2fbb8f8035096fe1.md) |
| `POST` | `/admin/member/service/reply` | 回复 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_process_group_user` ... | [✨ LLM](docs/8a1d440c26acbf6d.md) |
| `POST` | `/admin/member/service/changeConsultStatus` | 标记咨询处理状态，0待处理、1已处理，支持单条或批量，最多100条 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_tech_support_chamber`, `xhy_user` ... | [✨ LLM](docs/d753fd555f4dc3ce.md) |
| `POST` | `/admin/member/service/setQuality` | 设置精选问答 | `admin_required` | `BRANCHED` | `zp_member_consult` | [✨ LLM](docs/84d5d625cbdbadc2.md) |

## AdminMemberShipController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/memberShip/list` | 会费缴纳列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/cd78e86aa83773a2.md) |
| `GET` | `/admin/memberShip/exportRecordList` | 导出会员缴费信息 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/50c1fd3c0d0b1bff.md) |
| `GET` | `/admin/memberShip/exportExpiredListNew` | 导出未缴费会员信息 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/e4d1c59ffab5de1f.md) |
| `POST` | `/admin/memberShip/importRecordList` | 导入会费缴费记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/e5ea2ef172364820.md) |
| `GET` | `/admin/memberShip/getRecordByMemberId` | 根据会员id获取会费缴纳记录 | `admin_required` | `COMPLEX` | `xhy_membership_payment`, `zp_job`, `zp_role` | [✨ LLM](docs/76d854a749aec2ef.md) |
| `POST` | `/admin/memberShip/update` | 编辑缴费记录 | `admin_required` | `COMPLEX` | `xhy_cert_auto_gen_record`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/0ed77d2aa83484f5.md) |
| `GET` | `/admin/memberShip/paymentOptions` | 获取后台会费补录套餐 | `admin_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/635e6d2d02d2eb6a.md) |
| `POST` | `/admin/memberShip/add` | 添加缴费记录 | `admin_required` | `COMPLEX` | `xhy_cert_auto_gen_record`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/eb989949457ee0e9.md) |
| `POST` | `/admin/memberShip/delete` | 删除缴费记录 | `admin_required` | `COMPLEX` | `xhy_membership_payment`, `zp_pay_notify` | [✨ LLM](docs/56e6c44465865620.md) |

## AdminMemberSuggestController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/suggest/list` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/897044db7f677e82.md) |

## AdminMemberSupplementController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/memberSupplement/list` | 会员信息补录审核列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_supplement` ... | [✨ LLM](docs/2ed856a7a460e73a.md) |
| `GET` | `/admin/memberSupplement/detail` | 会员信息补录详情 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/cd00e2b356736c20.md) |
| `POST` | `/admin/memberSupplement/audit` | 会员信息补录审核 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_apply_field`, `xhy_company` ... | [✨ LLM](docs/1c10e6bab24e7a7d.md) |

## AdminMessageConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/message/config/list` | 获取自动发送配置列表 | `admin_required` | `SIMPLE_CRUD` | `zp_message_config` | [✨ LLM](docs/3d357ab47d16ac57.md) |
| `GET` | `/admin/message/config/getMessageConfig` | 获取自动发送配置 | `admin_required` | `SIMPLE_CRUD` | `zp_message_config` | [✨ LLM](docs/939c7e3269fe06b3.md) |
| `POST` | `/admin/message/config/updateConfig` | 修改自动发送配置 | `admin_required` | `BRANCHED` | `zp_message_config` | [✨ LLM](docs/724daed2971aef32.md) |
| `POST` | `/admin/message/config/updateRuleDays` | 修改自动发送配置的规则天数 | `admin_required` | `BRANCHED` | `zp_message_config` | [✨ LLM](docs/9e281de422ba4b8e.md) |
| `GET` | `/admin/message/config/autoSmsSwitch` | 获取自动短信全局开关 | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/61468dc380165423.md) |
| `POST` | `/admin/message/config/updateAutoSmsSwitch` | 修改自动短信全局开关 | `admin_required` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/9dd14bd4e170b0bf.md) |

## AdminMmsRouteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/mmsRoute/getMmsRouteList` | mms路由列表 | `admin_required` | `BRANCHED` | `xhy_chamber_mms_route`, `xhy_route` | [✨ LLM](docs/8dd43ab984247665.md) |
| `POST` | `/admin/mmsRoute/updateMmsRouteList` | 更新mms路由列表 | `admin_required` | `COMPLEX` | `xhy_chamber_mms_route`, `xhy_route` | [✨ LLM](docs/1dd92347757d4cd1.md) |

## AdminModuleBannerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/banner/create` |  | `admin_required` | `SIMPLE_CRUD` | `zp_module_banner` | [✨ LLM](docs/bec92da57527a019.md) |
| `GET` | `/admin/banner/list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_module_banner` | [✨ LLM](docs/51a928fda42b6228.md) |
| `POST` | `/admin/banner/update` |  | `admin_required` | `BRANCHED` | `zp_module_banner` | [✨ LLM](docs/3592dc47a387f74d.md) |
| `POST` | `/admin/banner/online` |  | `admin_required` | `BRANCHED` | `zp_module_banner` | [✨ LLM](docs/4528076c7fc482a6.md) |
| `POST` | `/admin/banner/delete` |  | `admin_required` | `COMPLEX` | `zp_module_banner` | [✨ LLM](docs/a6be660428b79ac7.md) |
| `POST` | `/admin/banner/move` |  | `admin_required` | `COMPLEX` | `zp_module_banner` | [✨ LLM](docs/7066e1548b5bf2cb.md) |

## AdminNoRuleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/noRule/getNoJobLevelRoleList` | 获取用于制作会员编号规则职级映射的角色列表 | `admin_required` | `BRANCHED` | `zp_role` | [✨ LLM](docs/e68912d3b348dbb6.md) |
| `GET` | `/admin/noRule/varFields` | 获取变量可用字段 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/6f27fda7eb12229f.md) |
| `POST` | `/admin/noRule/addNoRule` | 添加一条编号规则 | `admin_required` | `COMPLEX` | `xhy_no_job_level_config`, `xhy_no_rule` | [✨ LLM](docs/94a181cc380f78a0.md) |
| `GET` | `/admin/noRule/noRuleDetail` | 规则详情 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_no_job_level_config`, `xhy_no_rule` ... | [✨ LLM](docs/ed3bf77020b1dd10.md) |
| `POST` | `/admin/noRule/updateNoRule` | 修改一条编号规则 | `admin_required` | `COMPLEX` | `xhy_no_job_level_config`, `xhy_no_rule` | [✨ LLM](docs/9bb7de607af57870.md) |
| `POST` | `/admin/noRule/deleteNoRule` | 删除一条编号规则 | `admin_required` | `COMPLEX` | `xhy_no_job_level_config`, `xhy_no_rule` | [✨ LLM](docs/f21653619a95dd3a.md) |
| `GET` | `/admin/noRule/getNoRules` | 获取编号规则 | `admin_required` | `BRANCHED` | `xhy_no_rule` | [✨ LLM](docs/9916b007ef3bbdab.md) |
| `POST` | `/admin/noRule/move` | 移动编号规则 | `admin_required` | `COMPLEX` | `xhy_no_rule` | [✨ LLM](docs/acc238559b08c8e3.md) |

## AdminOaApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/oa/apply/getLastApply` | 获取最后一次申请详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/0269ce7455095764.md) |
| `GET` | `/admin/oa/apply/getMyApply` | 我的申请记录列表 | `admin_required` | `COMPLEX` | `xhy_oa_apply`, `xhy_oa_template`, `xhy_process` ... | [✨ LLM](docs/027448caf3bb90e0.md) |
| `GET` | `/admin/oa/apply/applyDetail` | 申请详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/64a51552b64016eb.md) |
| `POST` | `/admin/oa/apply/submit` | 表单提交 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/db37cdee6b3e7d55.md) |
| `POST` | `/admin/oa/apply/reSubmit` | 驳回重提 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/6534d79a65fcba78.md) |
| `POST` | `/admin/oa/apply/cancel` | 表单撤销 | `admin_required` | `COMPLEX` | `xhy_oa_apply`, `xhy_process` | [✨ LLM](docs/9b12aa3a9ed9e977.md) |

## AdminOaController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/process/form/applyList` | 申请列表 | `admin_required` | `COMPLEX` | `xhy_oa_apply`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/108207d5415a2a5e.md) |
| `GET` | `/admin/process/form/applyDetail` | 申请详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/0073622d4c4e6fe2.md) |
| `GET` | `/admin/process/form/list` | 表单列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_oa_template` | [✨ LLM](docs/19992e93f5815ad2.md) |
| `POST` | `/admin/process/form/addOrUpdateProcessForm` | 创建或者编辑表单 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_oa_template` ... | [✨ LLM](docs/3a73b696250847b9.md) |
| `POST` | `/admin/process/form/delete` | 删除流程表单 | `admin_required` | `BRANCHED` | `xhy_oa_template` | [✨ LLM](docs/1a996f836c8cf647.md) |
| `POST` | `/admin/process/form/online` | 流程表单启用/不启用 | `admin_required` | `BRANCHED` | `xhy_oa_template` | [✨ LLM](docs/cf061d686c89570c.md) |
| `POST` | `/admin/process/form/bindProcessTemplate` | 绑定流程模板 | `admin_required` | `BRANCHED` | `xhy_oa_template`, `xhy_process_template` | [✨ LLM](docs/fad29c0ec6d16de3.md) |

## AdminOfficialLetterController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/officialLetter/saveOrUpdate` |  | `admin_required` | `BRANCHED` | `xhy_official_letter` | [✨ LLM](docs/3ae75662005917d7.md) |
| `GET` | `/admin/officialLetter/findByType` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_official_letter` | [✨ LLM](docs/73414e433e7d4fce.md) |

## AdminOnlineClassroomController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/onlineClassroom/list` | 在线课堂列表 | `admin_required` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/038284621086739a.md) |
| `POST` | `/admin/onlineClassroom/bindingSection` | 课程批量绑定章节 | `admin_required` | `BRANCHED` | `zp_online_classroom` | [✨ LLM](docs/20d2fe1c672fdd04.md) |
| `POST` | `/admin/onlineClassroom/create` | 创建在线课堂 | `admin_required` | `COMPLEX` | `xhy_compress_url`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/6d09a5f0b149ee34.md) |
| `POST` | `/admin/onlineClassroom/update` | 修改在线课堂 | `admin_required` | `COMPLEX` | `xhy_compress_url`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/70dac59bd3559bbc.md) |
| `POST` | `/admin/onlineClassroom/batchDelete` | 批量删除在线课堂 | `admin_required` | `BRANCHED` | `zp_online_classroom` | [✨ LLM](docs/8ed62b95a6057edb.md) |
| `GET` | `/admin/onlineClassroom/detail` | 在线课堂详情 | `admin_required` | `BRANCHED` | `zp_article_interactive`, `zp_online_classroom` | [✨ LLM](docs/156754d70f669e0d.md) |
| `POST` | `/admin/onlineClassroom/move` | 修改在线课程的的课程内容排序 | `admin_required` | `COMPLEX` | `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/a53752cfbcf89bb2.md) |
| `GET` | `/admin/onlineClassroom/copy` | 复制在线课堂 | `admin_required` | `COMPLEX` | `zp_online_classroom` | [✨ LLM](docs/8c92a4810a3677fb.md) |
| `POST` | `/admin/onlineClassroom/batchUpdateOnline` | 批量上下线 | `admin_required` | `BRANCHED` | `zp_online_classroom` | [✨ LLM](docs/1bd05630cf7a8616.md) |
| `POST` | `/admin/onlineClassroom/batchUpdateChoice` | 批量切换必修选修 | `admin_required` | `BRANCHED` | `zp_online_classroom` | [✨ LLM](docs/c645941a03cf64f7.md) |

## AdminOrganizationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/organization/sessions` | 组织架构届数设置 | `admin_required` | `COMPLEX` | `xhy_org_session`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/bc1d569a35188bc4.md) |
| `POST` | `/admin/organization/addSession` | 增加届数 | `admin_required` | `COMPLEX` | `xhy_org_session`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/f3cf132bd31be571.md) |
| `POST` | `/admin/organization/updateSession` | 修改届数 | `admin_required` | `COMPLEX` | `xhy_org_session` | [✨ LLM](docs/f872faac49a62f35.md) |
| `GET` | `/admin/organization/sessionMembers` | 历届成员列表 | `admin_required` | `BRANCHED` | `xhy_org_session`, `xhy_org_session_member` | [✨ LLM](docs/d9e99a0859ef418e.md) |
| `POST` | `/admin/organization/importSessionMembers` | 导入历届成员 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_org_session` ... | [✨ LLM](docs/4fbb7c692e517164.md) |
| `GET` | `/admin/organization/detail` | 组织架构详情 | `admin_required` | `BRANCHED` | `zp_job`, `zp_organization`, `zp_organization_job` | [✨ LLM](docs/3616732f94caa778.md) |
| `GET` | `/admin/organization/branchList` | 分支机构列表 | `admin_required` | `COMPLEX` | `xhy_member_offer_candidate`, `xhy_org_session`, `xhy_org_session_member` ... | [✨ LLM](docs/a7861f0f06b3f75d.md) |
| `GET` | `/admin/organization/branchProgress` | 分支机构历程 | `admin_required` | `SIMPLE_CRUD` | `xhy_branch_progress` | [✨ LLM](docs/4c21decd813a627d.md) |
| `POST` | `/admin/organization/addBranchProgress` | 添加历程 | `admin_required` | `COMPLEX` | `xhy_branch_progress` | [✨ LLM](docs/7676941db1f4e934.md) |
| `POST` | `/admin/organization/updateBranchProgress` | 编辑历程 | `admin_required` | `COMPLEX` | `xhy_branch_progress` | [✨ LLM](docs/ed1d7258f07e5589.md) |
| `POST` | `/admin/organization/deleteBranchProgress` | 删除历程 | `admin_required` | `COMPLEX` | `xhy_branch_progress` | [✨ LLM](docs/ae6ad6e2e7adeb6e.md) |
| `POST` | `/admin/organization/changeSession` | 发起换届 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_org_session` ... | [✨ LLM](docs/6428affe806af6f0.md) |
| `POST` | `/admin/organization/setCurrentSession` | 设置当前届 | `admin_required` | `COMPLEX` | `xhy_org_session`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/1e1230fe1d7920ba.md) |
| `GET` | `/admin/organization/branchInfo` | 分支机构信息（含换届状态） | `admin_required` | `COMPLEX` | `xhy_org_session`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/4ef15d62112c318e.md) |
| `POST` | `/admin/organization/prepareChangeover` | 准备换届 | `admin_required` | `COMPLEX` | `xhy_org_session`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/95e2b76ad2db4747.md) |
| `POST` | `/admin/organization/cancelChangeover` | 取消换届 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/5b6e709c62509a17.md) |
| `POST` | `/admin/organization/completeChangeover` | 一键换届 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/f0889221dc0babb3.md) |
| `GET` | `/admin/organization/list` | 组织架构列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `zp_job` ... | [✨ LLM](docs/7338d68085f661ee.md) |
| `POST` | `/admin/organization/add` | 创建组织架构 | `admin_required` | `COMPLEX` | `zp_organization`, `zp_organization_job` | [✨ LLM](docs/43dd190cf6b12905.md) |
| `POST` | `/admin/organization/{id}/delete` | 删除组织架构 | `admin_required` | `COMPLEX` | `zp_organization` | [✨ LLM](docs/36ea6a3b6323c38f.md) |
| `POST` | `/admin/organization/update` | 编辑组织架构 | `admin_required` | `COMPLEX` | `zp_organization`, `zp_organization_job` | [✨ LLM](docs/05d23c366e1da157.md) |
| `POST` | `/admin/organization/move` | 调整排序 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `zp_job` ... | [✨ LLM](docs/1a81f946bdcb3f9c.md) |

## AdminPartyMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/partyMember/list` | 党组成员列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/005d8cf2eccb8e9e.md) |
| `GET` | `/admin/partyMember/detail` | 党组成员详情 | `admin_required` | `BRANCHED` | `xhy_user`, `zp_party_member` | [✨ LLM](docs/c628e67204d6449b.md) |
| `POST` | `/admin/partyMember/create` | 添加党组成员 | `admin_required` | `BRANCHED` | `xhy_user`, `zp_party_member` | [✨ LLM](docs/13b97c745a164efd.md) |
| `POST` | `/admin/partyMember/update` | 修改党组成员 | `admin_required` | `BRANCHED` | `xhy_user`, `zp_party_member` | [✨ LLM](docs/e453cfe839cd33e8.md) |
| `POST` | `/admin/partyMember/delete` | 删除党组成员 | `admin_required` | `COMPLEX` | `zp_party_member` | [✨ LLM](docs/576ab78002ffa382.md) |
| `POST` | `/admin/partyMember/move` | 调整排序 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/d6f06ec7353bcc52.md) |

## AdminPayController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/pay/goodsList` | 商品列表 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/59b036e941bf068e.md) |
| `POST` | `/admin/pay/create` | 创建订单 | `admin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_form_answer` ... | [✨ LLM](docs/3ab3bebbf2095bc7.md) |
| `POST` | `/admin/pay/ali-prePay` | 发起支付 | `admin_required` | `BRANCHED` | `xhy_chamber_order`, `xhy_chamber_order_item` | [✨ LLM](docs/7cb2d666b23e2ea5.md) |
| `POST` | `/admin/pay/ali/pay-notify` | 支付回调 | `public_ignore_path` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_user` ... | [✨ LLM](docs/9078d4afe1c95ba6.md) |

## AdminPayInvoiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/paySetting/detail` | 获取支付设置详情 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_invoice_setting` | [✨ LLM](docs/e143575eff7cc29e.md) |
| `POST` | `/admin/paySetting/save` | 保存支付设置 | `admin_required` | `BRANCHED` | `zp_pay_invoice_setting` | [✨ LLM](docs/c5f11bfb4c6735d7.md) |

## AdminPayNotifyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/pay_notify/detail` | 订单详情 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/3a4dca4cbcca651c.md) |
| `POST` | `/admin/pay_notify/delete` | 删除订单 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/da21bcb095d99733.md) |
| `GET` | `/admin/pay_notify/wxPayRecordList` | 微信支付的流水 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/60ede2f313956dea.md) |
| `GET` | `/admin/pay_notify/wxReconcile/list` | 微信支付对账列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_wx_pay_reconcile` | [✨ LLM](docs/8bf59fd9892508d7.md) |
| `GET` | `/admin/pay_notify/wxReconcile/detail` | 微信支付对账详情 | `admin_required` | `BRANCHED` | `xhy_wx_pay_reconcile`, `xhy_wx_pay_reconcile_detail` | [✨ LLM](docs/ad97189b64c44a7b.md) |
| `GET` | `/admin/pay_notify/wxReconcile/checkDate` | 检查账单日期是否已导入 | `admin_required` | `BRANCHED` | `xhy_wx_pay_reconcile` | [✨ LLM](docs/308921f8b3e3cbd1.md) |
| `POST` | `/admin/pay_notify/wxReconcile/importBill` | 导入微信支付对账单 | `admin_required` | `COMPLEX` | `xhy_pay_log`, `xhy_wx_pay_reconcile`, `xhy_wx_pay_reconcile_detail` ... | [✨ LLM](docs/ab635683939d6495.md) |
| `POST` | `/admin/pay_notify/wxReconcile/delete` | 清空微信支付对账 | `admin_required` | `COMPLEX` | `xhy_wx_pay_reconcile`, `xhy_wx_pay_reconcile_detail` | [✨ LLM](docs/350e55d74e93d0bc.md) |
| `POST` | `/admin/pay_notify/wxReconcile/rerun` | 重新执行微信支付对账 | `admin_required` | `COMPLEX` | `xhy_pay_log`, `xhy_wx_pay_reconcile`, `xhy_wx_pay_reconcile_detail` ... | [✨ LLM](docs/551c1d4fb8e23498.md) |
| `POST` | `/admin/pay_notify/wxReconcile/updateDetail` | 人工修改微信支付对账明细 | `admin_required` | `COMPLEX` | `xhy_pay_log`, `xhy_wx_pay_reconcile`, `xhy_wx_pay_reconcile_detail` ... | [✨ LLM](docs/49465ae551c6f4d8.md) |
| `GET` | `/admin/pay_notify/exportWxPayRecord` | 导出微信支付的流水 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/431935e88afedec3.md) |
| `GET` | `/admin/pay_notify/invoice/detail` | 获取发票详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/eb49613a4f4aa77f.md) |
| `GET` | `/admin/pay_notify/autoInvoiceData` | 获取自动开票数据 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_ele_invoice_info`, `xhy_form_answer` ... | [✨ LLM](docs/6f7f6ef51ea71d9b.md) |
| `POST` | `/admin/pay_notify/batchAutoInvoice` | 批量自动开票 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company_business`, `xhy_ele_invoice_info` ... | [✨ LLM](docs/e79f201a1ed80242.md) |
| `GET` | `/admin/pay_notify/invoice/getDetailByPayId` | 根据订单id获取发票详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_pay_notify` | [✨ LLM](docs/c382300a359c8eb3.md) |
| `GET` | `/admin/pay_notify/invoice/operateLogList` | 发票操作记录列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/5a00d50a2b5a5955.md) |
| `GET` | `/admin/pay_notify/invoice/exportOperateLog` | 导出发票操作记录 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/a00b5441723d9d98.md) |
| `GET` | `/admin/pay_notify/orderDetail` | 获取订单详情列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/37c96c465a9f3115.md) |
| `POST` | `/admin/pay_notify/invoice/notify` | 发送开票通知 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/305c55e060b02cb8.md) |
| `POST` | `/admin/pay_notify/invoice/markNotRequire` | 修改订单为无需开票 | `admin_required` | `BRANCHED` | `zp_invoice_record`, `zp_pay_notify` | [✨ LLM](docs/6edb5de8e422adbd.md) |
| `POST` | `/admin/pay_notify/invoice/save` | 提交开票 | `admin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9a34ae0738968fe2.md) |
| `POST` | `/admin/pay_notify/invoice/update` | 修改开票信息 | `admin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7153497893a28b62.md) |
| `POST` | `/admin/pay_notify/batchInvoice` | 批量修改开票状态 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/018759d09402adc7.md) |
| `POST` | `/admin/pay_notify/invoice/syncInvoiceData` | 批量同步第三方开票状态并更新发票记录 | `admin_required` | `COMPLEX` | `xhy_ele_invoice_info`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/a796ae5fb7bcb486.md) |
| `POST` | `/admin/pay_notify/updateRolePayModel` | 更新会费模式 | `admin_required` | `BRANCHED` | `zp_role` | [✨ LLM](docs/1dbb1fd31f636852.md) |
| `POST` | `/admin/pay_notify/orderList` | 服务订单列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_apply` ... | [✨ LLM](docs/5b3117f1230b5380.md) |
| `POST` | `/admin/pay_notify/adminPayLive` | 现场缴费 | `admin_required` | `BRANCHED` | `zp_pay_notify` | [✨ LLM](docs/f536db4e397cf58d.md) |
| `POST` | `/admin/pay_notify/exportOrderList` | 服务订单导出 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_form_field` ... | [✨ LLM](docs/9591598096cc5bc6.md) |
| `GET` | `/admin/pay_notify/shipAddress` | 获取收货地址 | `admin_required` | `SIMPLE_CRUD` | `xhy_ship_address` | [✨ LLM](docs/05386943273829dc.md) |
| `POST` | `/admin/pay_notify/updateExpressNo` | 更新快递单号 | `admin_required` | `COMPLEX` | `xhy_user`, `xhy_user_message`, `zp_chamber` ... | [✨ LLM](docs/148bc9302c6f20b0.md) |
| `GET` | `/admin/pay_notify/refundQuery` | 查询退款状态 | `admin_required` | `COMPLEX` | `zp_pay_mch`, `zp_pay_notify` | [✨ LLM](docs/72b177d0af657f49.md) |
| `POST` | `/admin/pay_notify/refund` | 统一退款接口 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/78cd990359a12c6f.md) |
| `POST` | `/admin/pay_notify/refund/notify` | 退款回调 | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/64ddce6bafbf77f0.md) |
| `POST` | `/admin/pay_notify/signUpPartRefund` | 报名部分退款 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_form_field` ... | [✨ LLM](docs/189ffa53a5a8ee8e.md) |
| `POST` | `/admin/pay_notify/partRefund/notify` | 部分退款回调 | `public_ignore_path` | `COMPLEX` | `xhy_pay_log`, `zp_pay_mch`, `zp_pay_notify` | [✨ LLM](docs/0681a16ae4ddc44d.md) |
| `POST` | `/admin/pay_notify/updateNote` | 修改订单备注 | `admin_required` | `BRANCHED` | `zp_pay_notify` | [✨ LLM](docs/a3bcec1c16ffb099.md) |
| `GET` | `/admin/pay_notify/offlinePayRecords` | 对公转账列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_apply` ... | [✨ LLM](docs/6a90d1ff61112e5a.md) |
| `GET` | `/admin/pay_notify/exportOfflinePays` | 对公转账列表导出 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_form_field` ... | [✨ LLM](docs/b2a7e56c2287c1de.md) |
| `POST` | `/admin/pay_notify/updateOfflinePay` | 对公转账审核 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_pay_log`, `zp_pay_notify` | [✨ LLM](docs/fc52f10f63c2c68c.md) |
| `POST` | `/admin/pay_notify/reject` | 驳回修改 | `admin_required` | `COMPLEX` | `xhy_user`, `xhy_user_message`, `zp_chamber` ... | [✨ LLM](docs/a8c2ce61cfc8f35a.md) |
| `POST` | `/admin/pay_notify/batchAuditOfflinePay` | 对公转账批量审核（最多100笔，保留原金额、凭证和备注） | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_pay_log`, `xhy_user` ... | [✨ LLM](docs/972bfb6a6b2aaf1d.md) |
| `POST` | `/admin/pay_notify/noPayOrderInform` | 无支付凭证通知 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/9c3ab90af1bd4f5a.md) |
| `POST` | `/admin/pay_notify/refundRefuse` | 拒绝退款 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/d9aebbbc574bc2e1.md) |
| `POST` | `/admin/pay_notify/not_found/notify` | 对公转账未到账提醒 | `admin_required` | `COMPLEX` | `xhy_user`, `xhy_user_message`, `zp_chamber` ... | [✨ LLM](docs/606dcb5c5ce8d0c8.md) |

## AdminPeriodicalController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/periodical/getList` | 会刊列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `zp_article_interactive`, `zp_periodical` ... | [✨ LLM](docs/f095c5ef300dec67.md) |
| `POST` | `/admin/periodical/toImg` | 生成会刊图片 | `admin_required` | `BRANCHED` | `zp_periodical` | [✨ LLM](docs/10b226aa8f285d82.md) |
| `POST` | `/admin/periodical/addPeriodical` | 添加会刊 | `admin_required` | `BRANCHED` | `zp_periodical` | [✨ LLM](docs/a4a95b07db49d6a5.md) |
| `POST` | `/admin/periodical/updatePeriodical` | 编辑会刊 | `admin_required` | `BRANCHED` | `zp_periodical` | [✨ LLM](docs/bed800a433f9dcfb.md) |
| `GET` | `/admin/periodical/getDetail` | 会刊详情 | `admin_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/e3c1c78eb5010fab.md) |
| `POST` | `/admin/periodical/deletePeriodical` | 删除会刊 | `admin_required` | `BRANCHED` | `zp_periodical` | [✨ LLM](docs/aa15dac6f7e8d914.md) |

## AdminPeriodicalListController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/periodicalList/addOrUpdate` | 添加或修改期刊 | `admin_required` | `BRANCHED` | `xhy_periodical_list` | [✨ LLM](docs/5ac829cc5b1443e1.md) |
| `GET` | `/admin/periodicalList/getDetail` | 期刊详情 | `admin_required` | `SIMPLE_CRUD` | `xhy_periodical_list` | [✨ LLM](docs/fde83416ccc0345a.md) |
| `POST` | `/admin/periodicalList/delete` | 删除期刊 | `admin_required` | `BRANCHED` | `xhy_periodical_list` | [✨ LLM](docs/88a739983064df30.md) |

## AdminPractitionerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/practitioner/userList` | 从业人员列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/581340787a820123.md) |
| `POST` | `/admin/practitioner/exportUserList` | 导出从业人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_actor_type`, `xhy_actor_type_ref` ... | [✨ LLM](docs/abe72384d7a953d6.md) |
| `GET` | `/admin/practitioner/companyList` | 从业机构列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/1f6b9b7e8b3cbe81.md) |
| `GET` | `/admin/practitioner/exportCompanyList` | 导出从业机构列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_actor_type`, `xhy_actor_type_ref` ... | [✨ LLM](docs/0bf1cc406ef32739.md) |
| `POST` | `/admin/practitioner/auditPractitioner` | 从业审核 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/81148d76f3e5a880.md) |
| `POST` | `/admin/practitioner/refreshQrCode` | 刷新从业小程序码，如果没有则生成 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_practitioner` ... | [✨ LLM](docs/04a24c08dd40f056.md) |
| `GET` | `/admin/practitioner/practitionerDetail` | 从业详情 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/c41d648f8bb63343.md) |
| `GET` | `/admin/practitioner/applyDetail` | 从业流程申请详情 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/b2648d60f9fc2688.md) |
| `GET` | `/admin/practitioner/modifyRecords` | 从业修改记录 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_practitioner`, `xhy_practitioner_registration` ... | [✨ LLM](docs/ec43691ec2a63d8c.md) |
| `POST` | `/admin/practitioner/upsertPractitioner` | 添加/编辑从业信息 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/760247ab3c176d7f.md) |
| `GET` | `/admin/practitioner/exportEvaluationList` | 从业人员评价导出 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/ea7f52245c7c16f8.md) |
| `POST` | `/admin/practitioner/removePractitioner` | 移除从业人员 | `admin_required` | `COMPLEX` | `xhy_practitioner`, `xhy_practitioner_equipment`, `xhy_practitioner_registration` | [✨ LLM](docs/763b944679630b11.md) |
| `POST` | `/admin/practitioner/batchCancelRegistration` | 批量注销登记 | `admin_required` | `COMPLEX` | `xhy_practitioner`, `xhy_practitioner_registration` | [✨ LLM](docs/d418f5cd7b8d1a43.md) |
| `GET` | `/admin/practitioner/getMcByUserIdAndCertId` | 获取用户证书 | `admin_required` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/77e06ebd8f3689f7.md) |
| `GET` | `/admin/practitioner/qualificationCerts` | 获取从业主体自动关联的资格证书 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_field` ... | [✨ LLM](docs/eedb8f564b6c5858.md) |
| `GET` | `/admin/practitioner/certFields` | 获取从业机构证书字段 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/1dfcdcbf9b3b75ce.md) |
| `GET` | `/admin/practitioner/registrationTypes` | 执业岗位列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_practitioner_type_config` ... | [✨ LLM](docs/1bf589f55492ab65.md) |
| `GET` | `/admin/practitioner/registrations` | 登记变更记录 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/5036f35e7a8fb32c.md) |
| `GET` | `/admin/practitioner/exportRegistrations` | 导出登记记录 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/4cf2b819e4aee83e.md) |
| `GET` | `/admin/practitioner/getRegistrationsByPractitionerId` | 获取执业机构的年审记录/从业人员登记记录 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/ea473d22ada2d8c0.md) |
| `POST` | `/admin/practitioner/auditCompanyRegistration` | 审核执业机构年审 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_practitioner` ... | [✨ LLM](docs/462ac72c5ffd5157.md) |
| `POST` | `/admin/practitioner/updateRegistration` | 修改登记记录 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/b9d6f5481337e3f6.md) |
| `POST` | `/admin/practitioner/deleteRegistration` | 删除登记记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_practitioner_registration` | [✨ LLM](docs/16050e5757f21839.md) |
| `GET` | `/admin/practitioner/levelList` | 从业评价等级列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_practitioner_evaluation_level` | [✨ LLM](docs/740a5f188f2d4b9a.md) |
| `POST` | `/admin/practitioner/saveLevel` | 保存从业评价等级 | `admin_required` | `BRANCHED` | `xhy_practitioner_evaluation_level` | [✨ LLM](docs/1b23a171c5d6e1b0.md) |
| `POST` | `/admin/practitioner/deleteLevel` | 删除从业评价等级 | `admin_required` | `BRANCHED` | `xhy_practitioner_evaluation_level` | [✨ LLM](docs/65febdc2c623759b.md) |
| `GET` | `/admin/practitioner/getImportTemplate` | 获取从业导入模板 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_no_rule` ... | [✨ LLM](docs/8f5be82861ec097d.md) |
| `POST` | `/admin/practitioner/importPreview` | 导入从业预检 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_classification`, `xhy_form_field` ... | [✨ LLM](docs/bd56764a0aae444e.md) |
| `POST` | `/admin/practitioner/import` | 导入从业 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/df07f1aa8e394521.md) |
| `POST` | `/admin/practitioner/auditRegistration` | 审核登记记录 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/0dec37db2cd2c16b.md) |
| `GET` | `/admin/practitioner/equipment/list` | 从业机构仪器设备列表 | `admin_required` | `BRANCHED` | `xhy_practitioner`, `xhy_practitioner_equipment` | [✨ LLM](docs/74b4f2ce632ff92e.md) |
| `POST` | `/admin/practitioner/equipment/upsert` | 新增/编辑从业机构仪器设备 | `admin_required` | `COMPLEX` | `xhy_practitioner`, `xhy_practitioner_equipment` | [✨ LLM](docs/030ebb91f579807e.md) |
| `POST` | `/admin/practitioner/equipment/remove` | 删除从业机构仪器设备 | `admin_required` | `COMPLEX` | `xhy_practitioner_equipment` | [✨ LLM](docs/9bdd5a2cc29657e5.md) |

## AdminPractitionerEvaluationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/practitionerEvaluation/getEvaluationRecordList` | 获取从业人员评价记录列表 | `admin_required` | `COMPLEX` | `xhy_practitioner_evaluation_level`, `xhy_practitioner_evaluation_record` | [✨ LLM](docs/e204251f8da39182.md) |
| `GET` | `/admin/practitionerEvaluation/getEvaluationRecordDetail` | 获取评价记录的详情 | `admin_required` | `BRANCHED` | `xhy_practitioner_evaluation_record` | [✨ LLM](docs/b2cfe79a0cd2dbef.md) |
| `POST` | `/admin/practitionerEvaluation/removeEvaluationRecord` | 删除评价记录 | `admin_required` | `COMPLEX` | `xhy_practitioner_evaluation_record` | [✨ LLM](docs/9a4cf8d9c5ead853.md) |

## AdminPractitionerTypeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/practitionerType/typeList` | 类型+从业配置列表（只含已开启登记的类型）, subjectType 1人员 2单位 | `admin_required` | `SIMPLE_CRUD` | `xhy_actor_type`, `xhy_practitioner_type_config`, `zp_cert` | [✨ LLM](docs/8218eb4b2af1f66d.md) |
| `GET` | `/admin/practitionerType/getTypeInfo` | 按 id 读类型+从业配置（含是否已开登记） | `admin_required` | `BRANCHED` | `xhy_actor_type`, `xhy_practitioner_type_config`, `zp_cert` | [✨ LLM](docs/9a561cfd9aef5ab2.md) |
| `POST` | `/admin/practitionerType/saveConfig` | 保存从业配置（开关登记/年审、证书、管理机构、评价、基础分） | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_dynamic_field_show`, `xhy_form` ... | [✨ LLM](docs/a13c7e5a3159548b.md) |

## AdminProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/process/exportProcessLog2Doc` | 导出流程审批日志 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/f3926d9840e37e04.md) |
| `GET` | `/admin/process/getMyTodoNew` | 我的待办列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/2b0878437f6d1055.md) |
| `GET` | `/admin/process/getMyDeal` | 我处理过的 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/a250dacad07fa6fb.md) |
| `GET` | `/admin/process/getMyCc` | 抄送给我的 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/2d894c1fe6fbc6ec.md) |
| `POST` | `/admin/process/rollback` | 流程回退 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/e407f0ced3e410c5.md) |
| `GET` | `/admin/process/template/list` | 流程模版列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_template` | [✨ LLM](docs/27510a7da1ce8e83.md) |
| `GET` | `/admin/process/getNodesByTemplateId` | 流程模版节点 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/1ef0f882a5bf1819.md) |
| `GET` | `/admin/process/getMemberApplyNodes` | 入会申请流程节点 | `admin_required` | `COMPLEX` | `xhy_global_process_config`, `xhy_process_node` | [✨ LLM](docs/94ef2902de4ff729.md) |
| `POST` | `/admin/process/addOrUpdateProcessTemplate` | 创建流程模板 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template` | [✨ LLM](docs/80c3595ab7040058.md) |
| `POST` | `/admin/process/delProcessTemplate` | 删除流程模板 | `admin_required` | `BRANCHED` | `xhy_process_template` | [✨ LLM](docs/77a352f2948d7104.md) |
| `GET` | `/admin/process/userGroupList` | 用户组列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/fc66434441a32012.md) |
| `GET` | `/admin/process/groupUsers` | 流程用户列表 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_secretariat_dept` ... | [✨ LLM](docs/dd19ab44efd71165.md) |
| `GET` | `/admin/process/groupCompanyList` | 流程单位列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_group` | [✨ LLM](docs/fd5b36e4af8662fb.md) |
| `GET` | `/admin/process/branchOperateOptions` | 分支机构操作人选项 | `admin_required` | `COMPLEX` | `zp_job` | [✨ LLM](docs/816ea4331633c8d5.md) |
| `GET` | `/admin/process/groupDetail` | 流程组详情 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/2515d8fcd39ff303.md) |
| `GET` | `/admin/process/searchUser` | 搜索用户 | `admin_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/e83a92449a94dbbd.md) |
| `GET` | `/admin/process/searchProcessLogs` | 查询审批记录 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/dfadcdfc0c7949cb.md) |
| `GET` | `/admin/process/getProcessNodes` | 获取流程节点 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/b7f54d413988ac7e.md) |
| `POST` | `/admin/process/delGroup` | 删除流程用户组 | `admin_required` | `BRANCHED` | `xhy_process_group` | [✨ LLM](docs/5cdbf286ae3f9b30.md) |
| `POST` | `/admin/process/saveGroupUser` | 保存组员信息 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/0a06fef1af872224.md) |
| `POST` | `/admin/process/audit` | 流程审批 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/ffd617feb679f7cd.md) |
| `POST` | `/admin/process/batchAudit` | 批量审批 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/f91bb255b58700db.md) |
| `POST` | `/admin/process/batchFinish` | 秘书处批量结束流程 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/0b804f4789b91933.md) |
| `POST` | `/admin/process/finish` | 秘书处结束流程 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/a214973286bc31be.md) |
| `POST` | `/admin/process/createForm` | 创建流程表单 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/b49d543798722a67.md) |
| `POST` | `/admin/process/updateForm` | 编辑流程表单 | `admin_required` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/003e58accc0e4c4b.md) |
| `POST` | `/admin/process/deleteForm` | 编辑流程表单 | `admin_required` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/467291c0ed86c3cc.md) |
| `POST` | `/admin/process/formList` | 流程表单列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form` | [✨ LLM](docs/d1d8b850c268579b.md) |
| `POST` | `/admin/process/addProcessNode` | 创建流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/34b9d940463d1888.md) |
| `POST` | `/admin/process/updateProcessNode` | 编辑流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/3e0cb084a88b8f7a.md) |
| `POST` | `/admin/process/updateProcessCc` | 编辑流程抄送人 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_template` | [✨ LLM](docs/6807fe0a652d5b88.md) |
| `POST` | `/admin/process/changeNodeSort` | 交换节点顺序 | `admin_required` | `BRANCHED` | `xhy_process_node` | [✨ LLM](docs/38426d7499492334.md) |
| `POST` | `/admin/process/deleteProcessNode` | 删除流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node` | [✨ LLM](docs/b148e254e9a6abda.md) |
| `GET` | `/admin/process/templateDetail` | 流程模板详情 | `admin_required` | `BRANCHED` | `xhy_process_template` | [✨ LLM](docs/9b925caf7508ecf8.md) |
| `GET` | `/admin/process/getLogById` | 获取单条日志详情 | `admin_required` | `BRANCHED` | `xhy_process`, `xhy_process_log` | [✨ LLM](docs/e73c56a7c497c027.md) |
| `GET` | `/admin/process/getProcessNodeUsers` | 查询指定流程节点的审核用户 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/07c08c1f59a300af.md) |
| `GET` | `/admin/process/exportProcessNodeLogs` | 导出某个节点的审批记录 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_process_log` ... | [✨ LLM](docs/342ba23ba84636b5.md) |
| `GET` | `/admin/process/getFirstNode` | 获取开始节点之后的第一个节点 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_process_node` | [✨ LLM](docs/b354d722323eb543.md) |

## AdminProductController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/product/list` | 产品列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_product`, `zp_article_interactive` ... | [✨ LLM](docs/3ea68aec0fe6facd.md) |
| `POST` | `/admin/product/create` | 创建产品 | `admin_required` | `COMPLEX` | `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/6934888d367182ab.md) |
| `POST` | `/admin/product/update` | 编辑产品 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/e5b89b25b2599f1f.md) |
| `GET` | `/admin/product/detail` | 产品详情 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/eb8d350846eab498.md) |
| `POST` | `/admin/product/audit` | 产品审核 | `admin_required` | `BRANCHED` | `xhy_product` | [✨ LLM](docs/d4a5956144cda7fb.md) |
| `POST` | `/admin/product/online` | 产品上下线 | `admin_required` | `BRANCHED` | `xhy_product` | [✨ LLM](docs/a4a9265652eff52f.md) |
| `POST` | `/admin/product/onTop` | 产品置顶 | `admin_required` | `BRANCHED` | `xhy_product` | [✨ LLM](docs/7cbd4b6ea89cf6ff.md) |
| `POST` | `/admin/product/delete` | 产品删除 | `admin_required` | `COMPLEX` | `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/92e259850c6e91c6.md) |

## AdminProductLibController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/productLib/list` | 产品库列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/cb93f8517ff4da5f.md) |
| `GET` | `/admin/productLib/detail` | 产品详情 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_product_lib` | [✨ LLM](docs/2bbbe32d3524fb1a.md) |
| `POST` | `/admin/productLib/create` | 秘书处新增产品（免审） | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/5455b806ff9c8338.md) |
| `POST` | `/admin/productLib/update` | 编辑产品 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/43cdf0a73ddcd816.md) |
| `POST` | `/admin/productLib/audit` | 审核：通过需填产品编号，驳回需填原因 | `admin_required` | `COMPLEX` | `xhy_product_lib` | [✨ LLM](docs/face1ea55e1f3161.md) |
| `POST` | `/admin/productLib/online` | 上下线 | `admin_required` | `BRANCHED` | `xhy_product_lib` | [✨ LLM](docs/11f2010b3506ae3c.md) |
| `POST` | `/admin/productLib/onTop` | 置顶 | `admin_required` | `BRANCHED` | `xhy_product_lib` | [✨ LLM](docs/d1071e3c8befd667.md) |
| `POST` | `/admin/productLib/delete` | 删除 | `admin_required` | `BRANCHED` | `xhy_product_lib` | [✨ LLM](docs/b5cba538bf45fb25.md) |

## AdminQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/qr/qrCode` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/8889435b894d49e7.md) |
| `POST` | `/qr/qrStatus/{ticket}` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/fddb2eb7c5c898a3.md) |
| `POST` | `/qr/checkMobile` |  | `public_ignore_path` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/bd36e7c43cad5517.md) |

## AdminQuestionnaireController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/questionnaire/questionnaireList` | 问卷列表 | `admin_required` | `BRANCHED` | `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/382f333a5b3255a5.md) |
| `POST` | `/admin/questionnaire/{id}/questionnaireDelete` | 删除问卷 | `admin_required` | `COMPLEX` | `xhy_point_relation`, `zp_questionnaire` | [✨ LLM](docs/9591a7db11efc529.md) |
| `POST` | `/admin/questionnaire/preBatchAdd` | 批量插入题目预检 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/45eadf7070740f78.md) |
| `POST` | `/admin/questionnaire/batchAdd` | 批量插入题目 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/73ef7fcf4ab3090f.md) |
| `GET` | `/admin/questionnaire/questionnaireDetail` | 问卷详情 | `admin_required` | `BRANCHED` | `xhy_point_relation`, `zp_questionnaire` | [✨ LLM](docs/c883c0c0575ef23f.md) |
| `POST` | `/admin/questionnaire/updateQuestionnaire` | 编辑问卷 | `admin_required` | `COMPLEX` | `xhy_point_relation`, `xhy_user_attend`, `zp_questionnaire` | [✨ LLM](docs/38db0c5905cf85bd.md) |
| `POST` | `/admin/questionnaire/addQuestionnaire` | 添加问卷 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/4965a461bec9c9ba.md) |
| `GET` | `/admin/questionnaire/questionnaireUserList` | 指定人员列表 | `admin_required` | `BRANCHED` | `xhy_questionnaire_user`, `zp_questionnaire` | [✨ LLM](docs/1ab722e4016fadfd.md) |
| `POST` | `/admin/questionnaire/addQuestionnaireUser` | 添加指定人员 | `admin_required` | `COMPLEX` | `xhy_questionnaire_user`, `zp_questionnaire` | [✨ LLM](docs/67581729bf316713.md) |
| `GET` | `/admin/questionnaire/updateQuestionnaireUser` | 更新指定人员状态（启用/禁用、备注） | `admin_required` | `BRANCHED` | `xhy_questionnaire_user`, `zp_questionnaire` | [✨ LLM](docs/5af19a1f003a5848.md) |
| `POST` | `/admin/questionnaire/removeQuestionnaireUser` | 删除指定人员 | `admin_required` | `BRANCHED` | `xhy_questionnaire_user` | [✨ LLM](docs/df91a59037f7025e.md) |
| `GET` | `/admin/questionnaire/questionsList` | 题目列表 | `admin_required` | `BRANCHED` | `zp_questionnaire`, `zp_questionnaire_questions` | [✨ LLM](docs/a9f75f18e49432ce.md) |
| `GET` | `/admin/questionnaire/exportQuestions` | 导出题目列表（异步） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/c231e7b86e999a2d.md) |
| `POST` | `/admin/questionnaire/deleteQuestion` | 删除题目 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/2cf616f26ffebd09.md) |
| `POST` | `/admin/questionnaire/batchDeleteQuestion` | 批量删除题目 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/e5f936b8756990f2.md) |
| `GET` | `/admin/questionnaire/questionDetail` | 题目详情及选项列表 | `admin_required` | `BRANCHED` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/60ce23dd82d75dd0.md) |
| `POST` | `/admin/questionnaire/addQuestionOption` | 添加题目及选项 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/474a8ac1da1ce817.md) |
| `POST` | `/admin/questionnaire/question/move` | 投票问题列表问题sortOrder排序移动 | `admin_required` | `COMPLEX` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/12976d9e8c4b0e64.md) |
| `POST` | `/admin/questionnaire/updateQuestionOption` | 修改题目及选项 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/0ab35d2c3a680eb2.md) |
| `GET` | `/admin/questionnaire/optionDetail` | 获取投票项详情 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/006deef6d6dd4ff9.md) |
| `POST` | `/admin/questionnaire/updateOptionSort` | 修改投票项排序号 | `admin_required` | `COMPLEX` | `zp_questionnaire_options` | [✨ LLM](docs/879f541ae7d1ff13.md) |
| `POST` | `/admin/questionnaire/saveOptionSingle` | 新增/修改投票选项 | `admin_required` | `COMPLEX` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/209b9d2bcb94f3ab.md) |
| `POST` | `/admin/questionnaire/deleteOption` | 删除投票选项 | `admin_required` | `COMPLEX` | `zp_questionnaire_options` | [✨ LLM](docs/f39a966eb65cba9f.md) |
| `POST` | `/admin/questionnaire/publish` | 问卷上下线 | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_questionnaire`, `zp_questionnaire_questions` | [✨ LLM](docs/19603f019cd5f43b.md) |
| `GET` | `/admin/questionnaire/preview` | 获取题目预览列表 | `admin_required` | `BRANCHED` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/e761d8e4259af211.md) |
| `POST` | `/admin/questionnaire/getUserListByQuestionnaireId` | 获得参与人员列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/c1691a2ff4dda9e4.md) |
| `POST` | `/admin/questionnaire/getNotCommit` | 获得未参与人员列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_questionnaire_user` ... | [✨ LLM](docs/062ea551f06e5178.md) |
| `POST` | `/admin/questionnaire/getLatestCommit` | 获取最新一条提交记录 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/3004a294ef6ecc6f.md) |
| `POST` | `/admin/questionnaire/exportNotCommit` | 导出未参与人员列表 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_questionnaire_user` ... | [✨ LLM](docs/9179455717106be0.md) |
| `POST` | `/admin/questionnaire/deleteAnswer` | 删除提交答案 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/06e28d0b86814768.md) |
| `GET` | `/admin/questionnaire/statisticalData` | 投票数据统计 | `admin_required` | `COMPLEX` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/5c0892457cfb5f3b.md) |
| `GET` | `/admin/questionnaire/questionsWithOptions` | 获取投票题目以及投票项得票数 | `admin_required` | `BRANCHED` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/ba0534f66fedbbe7.md) |
| `POST` | `/admin/questionnaire/updateVoteCount` | 修改投票次数 | `admin_required` | `BRANCHED` | `zp_questionnaire`, `zp_questionnaire_options` | [✨ LLM](docs/d9a52b682430264d.md) |
| `POST` | `/admin/questionnaire/changeRequireState` | 切换必/选填状态 | `admin_required` | `BRANCHED` | `zp_questionnaire_questions` | [✨ LLM](docs/f24ec4d891954c39.md) |
| `POST` | `/admin/questionnaire/importQuestionnaire` | 导入题目及选项 | `admin_required` | `BRANCHED` | `zp_questionnaire` | [✨ LLM](docs/6d75832a37417e39.md) |
| `POST` | `/admin/questionnaire/copyQuestionnaire` | 复制问卷 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/30da00908d0a8815.md) |
| `POST` | `/admin/questionnaire/questionnaireCommit` | 秘书处添加/编辑答案 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/71102497d75a47c5.md) |
| `GET` | `/admin/questionnaire/markProblem` | 标识题目是否有问题 | `admin_required` | `BRANCHED` | `zp_questionnaire_questions` | [✨ LLM](docs/fb68163a4f6fa9ed.md) |
| `POST` | `/admin/questionnaire/exportCommitRecordWithSearch` | 导出参与记录（带条件） | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` ... | [✨ LLM](docs/b316aacc3906ee22.md) |
| `GET` | `/admin/questionnaire/getImportTemplate` | 获取导入模板 | `admin_required` | `COMPLEX` | `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/48d067266733ec8e.md) |
| `POST` | `/admin/questionnaire/importAnswer` | 导入答案 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/daba359c28754286.md) |

## AdminReceiptMessageController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/receiptMessage/list` | 已发送的通知列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_user_message`, `zp_receipt_message` | [✨ LLM](docs/a6fd0ea5ad8925bb.md) |
| `POST` | `/admin/receiptMessage/create` | 创建回执消息 | `admin_required` | `COMPLEX` | `zp_receipt_message` | [✨ LLM](docs/3cdafd06e047aaf4.md) |
| `POST` | `/admin/receiptMessage/update` | 编辑回执消息 | `admin_required` | `COMPLEX` | `zp_receipt_message` | [✨ LLM](docs/77b956333cd1c4a2.md) |
| `GET` | `/admin/receiptMessage/detail` | 回执消息详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/24d4c72ee4c76333.md) |
| `POST` | `/admin/receiptMessage/delete` | 删除回执消息 | `admin_required` | `COMPLEX` | `zp_receipt_message` | [✨ LLM](docs/dfed709053736346.md) |
| `POST` | `/admin/receiptMessage/userList` | 获取通知对象列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_global_config` ... | [✨ LLM](docs/bbba7cf866637e9a.md) |
| `POST` | `/admin/receiptMessage/activityMemberList` | 活动通知-会员维度对象列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_global_config` ... | [✨ LLM](docs/bd8d035303529a55.md) |
| `POST` | `/admin/receiptMessage/activityUsers` | 活动进行中的通知对象列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/5364af7df69d6d50.md) |
| `GET` | `/admin/receiptMessage/noticeUsers` | 资源分配中的通知对象列表 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/948cf27f3fac1f4f.md) |
| `POST` | `/admin/receiptMessage/noticeUsersSend` | 发送通知 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ad2c4dfdf0f512f9.md) |
| `GET` | `/admin/receiptMessage/getSendUserInfos` | 根据userId获取发送消息的用户信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/b5b3126582777209.md) |
| `POST` | `/admin/receiptMessage/uploadMessageTemplate` | 消息通知支持excel模板 导入Excel获取 发送消息的对象，以及优惠码作为内容 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/43def44e36d79f9d.md) |
| `POST` | `/admin/receiptMessage/uploadSmsTemplate` | 发送短信支持excel模板 导入Excel获取 发送短信的对象，以及内容 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/5055100eb616f049.md) |
| `POST` | `/admin/receiptMessage/send` | 发送消息 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/005d2acc12a1fcdf.md) |
| `GET` | `/admin/receiptMessage/receiptList` | 通知结果列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/af81d05a30b90a36.md) |
| `GET` | `/admin/receiptMessage/notifyAgain` | 重新发送通知 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/d71ec7c294824f29.md) |

## AdminRegionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/region/regionList` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/c5a9e598ea4806ca.md) |
| `GET` | `/admin/region/getChildren` |  | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/27ae34f7b7992d70.md) |
| `GET` | `/admin/region/allAreaMobileCode` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/1f61a3cfba57530c.md) |

## AdminRoleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/role/list` | 角色列表 | `admin_required` | `BRANCHED` | `zp_role` | [✨ LLM](docs/d0b11412a10fcaef.md) |
| `GET` | `/admin/role/resourceList` | 获取资源列表 | `admin_required` | `SIMPLE_CRUD` | `zp_resource` | [✨ LLM](docs/c01a2fb42d39b0ae.md) |
| `GET` | `/admin/role/getResourceSettings` | 获取资源权限设置 | `admin_required` | `SIMPLE_CRUD` | `zp_role_resource` | [✨ LLM](docs/8414dc762cd417d6.md) |
| `POST` | `/admin/role/updateResourceSetting` | 修改资源权限设置 | `admin_required` | `BRANCHED` | `zp_role`, `zp_role_resource` | [✨ LLM](docs/5a0bb98240cfc39a.md) |
| `POST` | `/admin/role/updateRole` | 修改会员角色名称 | `admin_required` | `BRANCHED` | `zp_role` | [✨ LLM](docs/abfffe76fbacbbe9.md) |

## AdminRoleRouteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/adminRole/listRoleWithRoutes` | 获取管理角色和路由 | `admin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_route` | [✨ LLM](docs/32418cb3c8cc207a.md) |
| `GET` | `/admin/adminRole/allRoutes` | 获取所有路由 | `admin_required` | `COMPLEX` | `xhy_route`, `xhy_route_package`, `zp_chamber` | [✨ LLM](docs/b353d180c4819a11.md) |
| `GET` | `/admin/adminRole/listAdminRoles` | 获取某个商会的管理角色 | `admin_required` | `SIMPLE_CRUD` | `xhy_admin_role` | [✨ LLM](docs/b4e7c577b3ec827b.md) |
| `POST` | `/admin/adminRole/addAdminRole` | 新增角色及其路由 | `admin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_route` | [✨ LLM](docs/49a171eda72aae73.md) |
| `POST` | `/admin/adminRole/removeAdminRole` | 删除角色及其路由 | `admin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_admin_user_role` | [✨ LLM](docs/a5c1168ed440bc12.md) |
| `POST` | `/admin/adminRole/updateAdminRole` | 更新角色及其路由 | `admin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_route` | [✨ LLM](docs/23b1b6e7a949ca79.md) |

## AdminSecretariatDeptController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/secretariatDept/list` | 部门列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_secretariat_dept`, `xhy_secretariat_dept_member` | [✨ LLM](docs/36c1e3ea8d925f9d.md) |
| `GET` | `/admin/secretariatDept/all` | 部门清单（不分页，项目申报管理部门下拉用） | `admin_required` | `SIMPLE_CRUD` | `xhy_secretariat_dept` | [✨ LLM](docs/4290d933bb022c4d.md) |
| `POST` | `/admin/secretariatDept/add` | 新增部门 | `admin_required` | `COMPLEX` | `xhy_secretariat_dept` | [✨ LLM](docs/03c0ac07f4f8cda6.md) |
| `POST` | `/admin/secretariatDept/{id}/update` | 编辑部门名称 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_secretariat_dept` | [✨ LLM](docs/be7b421cdb113e74.md) |
| `POST` | `/admin/secretariatDept/{id}/delete` | 删除部门 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_secretariat_dept`, `xhy_secretariat_dept_member` | [✨ LLM](docs/b8f0672f5e26d300.md) |
| `GET` | `/admin/secretariatDept/{id}/members` | 部门成员列表 | `admin_required` | `BRANCHED` | `xhy_secretariat_dept`, `xhy_secretariat_dept_member`, `xhy_user` | [✨ LLM](docs/a9862ecc1b1367db.md) |
| `POST` | `/admin/secretariatDept/{id}/member/add` | 添加部门成员 | `admin_required` | `COMPLEX` | `xhy_secretariat_dept`, `xhy_secretariat_dept_member` | [✨ LLM](docs/84e37265cd31b093.md) |
| `POST` | `/admin/secretariatDept/member/{memberId}/update` | 编辑部门成员（仅部门职务） | `admin_required` | `BRANCHED` | `xhy_secretariat_dept_member` | [✨ LLM](docs/ea58a06e1f40b17b.md) |
| `POST` | `/admin/secretariatDept/member/{memberId}/remove` | 移除部门成员 | `admin_required` | `BRANCHED` | `xhy_secretariat_dept_member` | [✨ LLM](docs/9eb7e4948d2ca901.md) |

## AdminServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/admin/getByUserId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_admin`, `xhy_user` | [✨ LLM](docs/56148c488bb2feea.md) |
| `GET` | `/server/admin/listDeptIdsByUserId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_secretariat_dept_member` | [✨ LLM](docs/a4f64e11c0072df8.md) |
| `GET` | `/server/admin/listDeptIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_secretariat_dept` | [✨ LLM](docs/f46eb59b2981e073.md) |
| `GET` | `/server/admin/hasMenu` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role_routing`, `xhy_admin_user_role` ... | [✨ LLM](docs/0fe4775202b023a6.md) |

## AdminSetupChecklistController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/setupChecklist/detail` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_setup_checklist` | [✨ LLM](docs/54c4197eaa198b00.md) |
| `POST` | `/admin/setupChecklist/submit` |  | `admin_required` | `COMPLEX` | `xhy_setup_checklist` | [✨ LLM](docs/21c73f7b45fcb7d7.md) |

## AdminSignQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/sign/qr/create` | 创建签名码 | `admin_required` | `COMPLEX` | `xhy_user`, `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/4b66d007aacb2fb5.md) |
| `GET` | `/admin/sign/qr/status` | 轮询签名状态 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/1d37cb3a1a8730d6.md) |

## AdminSignUpController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/signUp/certFields` | 获取证书字段，包含报名信息结果集映射 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/f64da557d03fe2de.md) |
| `GET` | `/admin/signUp/feeList` | 报名费用列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee_type`, `xhy_sign_up_fee` | [✨ LLM](docs/2653fe5efaf15a2b.md) |
| `POST` | `/admin/signUp/updateFeeSort` | 修改费用排序 | `admin_required` | `BRANCHED` | `xhy_sign_up_fee` | [✨ LLM](docs/b6a51cbe1da2e37f.md) |
| `POST` | `/admin/signUp/createFee` | 创建报名费用 | `admin_required` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info` | [✨ LLM](docs/2bb6667d05b877e0.md) |
| `GET` | `/admin/signUp/checkRecord` | 签到记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_check_record` | [✨ LLM](docs/b79910eaffaa1a18.md) |
| `POST` | `/admin/signUp/updateSingleFieldAns` | 修改单个报名表单字段答案 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/d64079141c4a35c6.md) |
| `GET` | `/admin/signUp/signUpModifyLogs` | 报名修改日志列表 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `xhy_user`, `zp_user_log_detail` ... | [✨ LLM](docs/aa772d358d036166.md) |
| `POST` | `/admin/signUp/updateFee` | 编辑报名费用 | `admin_required` | `BRANCHED` | `xhy_sign_up_fee`, `xhy_sign_up_info` | [✨ LLM](docs/ae4124adebed2ae0.md) |
| `POST` | `/admin/signUp/updateFeeOnline` | 修改报名票种上下线状态 | `admin_required` | `BRANCHED` | `xhy_sign_up_fee` | [✨ LLM](docs/9184dc77d4fa909d.md) |
| `GET` | `/admin/signUp/lastSignInfos` | 最近的十条报名事项 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_info` | [✨ LLM](docs/eced35fe19882f20.md) |
| `POST` | `/admin/signUp/generateDisCode` | 生成分销码 | `admin_required` | `BRANCHED` | `xhy_sign_up_code` | [✨ LLM](docs/4cf665dfd5d95f41.md) |
| `GET` | `/admin/signUp/signInfo` | 报名配置详情 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/c59c27c473fc7520.md) |
| `POST` | `/admin/signUp/updateSignInfo` | 修改报名配置 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/3e582867a19b7fdf.md) |
| `GET` | `/admin/signUp/requestList` | 报名审核列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/8ace48ac53dbaafa.md) |
| `GET` | `/admin/signUp/requestInfo` | 报名信息 | `admin_required` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_request`, `xhy_sign_up_user` ... | [✨ LLM](docs/7390837dcc71b2f2.md) |
| `GET` | `/admin/signUp/requestOrder` | 报名订单信息 | `admin_required` | `COMPLEX` | `xhy_fee_type`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/c57fbcf304812703.md) |
| `GET` | `/admin/signUp/requestUserDetail` | 报名用户详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/6743105493e0efea.md) |
| `GET` | `/admin/signUp/exportRequestList` | 导出报名审核列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_request_fee`, `xhy_sign_up_fee` ... | [✨ LLM](docs/bc68c4ee5aab53e6.md) |
| `GET` | `/admin/signUp/exportSignUpUser` | 导出报名人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_fee_type` ... | [✨ LLM](docs/105b3a3f57bfc7ee.md) |
| `POST` | `/admin/signUp/auditRequest` | 报名请求审核 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company_business`, `xhy_continue_education` ... | [✨ LLM](docs/12ca2ecdabd0a032.md) |
| `POST` | `/admin/signUp/updateNote` | 修改审核备注 | `admin_required` | `BRANCHED` | `xhy_sign_up_request` | [✨ LLM](docs/b372f70bb974226d.md) |
| `POST` | `/admin/signUp/updateShareUser` | 修改渠道来源 | `admin_required` | `COMPLEX` | `xhy_sign_up_request`, `xhy_user` | [✨ LLM](docs/cad27b2eff84a6ef.md) |
| `POST` | `/admin/signUp/cancelRequest` | 取消报名 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/a0e5ccac210cf6c5.md) |
| `POST` | `/admin/signUp/cancelRefuse` | 拒绝取消报名 | `admin_required` | `COMPLEX` | `xhy_sign_up_request`, `zp_pay_notify` | [✨ LLM](docs/a45f56cce73cd91c.md) |
| `POST` | `/admin/signUp/batchAuditRequest` | 批量审核报名列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company_business`, `xhy_continue_education` ... | [✨ LLM](docs/4b6d3d342e52802e.md) |
| `GET` | `/admin/signUp/signUpDetail` | 报名请求详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/bf1108f97e7bc495.md) |
| `GET` | `/admin/signUp/signUpUserList` | 报名用户详情 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_sign_up_code` ... | [✨ LLM](docs/bf109668515a3b61.md) |
| `GET` | `/admin/signUp/getSignUpDetailByDisCodeId` | 根据分销码获取报名请求详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/1b32811d16c6a23b.md) |
| `POST` | `/admin/signUp/deleteSignRequest` | 删除报名请求 | `admin_required` | `COMPLEX` | `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/d6fc882bd7c00b16.md) |
| `GET` | `/admin/signUp/getGroupByIdCard` | 根据身份证获取赛事组别 | `admin_required` | `BRANCHED` | `xhy_activity`, `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/f3f808de3ba2bdc5.md) |
| `POST` | `/admin/signUp/toPassCardShow` | 添加/隐藏报名字段到通行证 | `admin_required` | `BRANCHED` | `xhy_sign_up_card_show`, `xhy_sign_up_info` | [✨ LLM](docs/82f00388dac8f0d4.md) |
| `POST` | `/admin/signUp/updatePassCardStar` | 更新报名字段的星星状态 | `admin_required` | `BRANCHED` | `xhy_sign_up_card_show`, `xhy_sign_up_info` | [✨ LLM](docs/b596e31893738ddd.md) |
| `GET` | `/admin/signUp/passCardShowIds` | 获取通行证展示的报名字段id | `admin_required` | `BRANCHED` | `xhy_sign_up_card_show`, `xhy_sign_up_info` | [✨ LLM](docs/08983207face3558.md) |
| `GET` | `/admin/signUp/passCardShowIdsStar` | 获取通行证展示的报名字段id(星星) | `admin_required` | `BRANCHED` | `xhy_sign_up_card_show`, `xhy_sign_up_info` | [✨ LLM](docs/f1f0f7552814f329.md) |
| `POST` | `/admin/signUp/givenTicket` | 赠送企业码 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/963db1260921c3e7.md) |
| `POST` | `/admin/signUp/batchGivenTicket` | 批量赠送企业码 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_sign_request_fee` ... | [✨ LLM](docs/1e81cf8ccc770617.md) |
| `GET` | `/admin/signUp/givenList` | 企业码列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_request_fee`, `xhy_sign_up_code` ... | [✨ LLM](docs/bc8fd056f7f829e2.md) |
| `POST` | `/admin/signUp/deleteCode` | 删除分销码 | `admin_required` | `COMPLEX` | `xhy_sign_up_code`, `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/091cd2f08eb62f42.md) |
| `GET` | `/admin/signUp/getSignUsersByCompanyName` | 查询报名事项中同单位人员 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `xhy_user` | [✨ LLM](docs/dd3d94b794540b8c.md) |
| `POST` | `/admin/signUp/deleteUser` | 删除报名人员 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_sign_up_info` ... | [✨ LLM](docs/b1cbc95ab41c68de.md) |
| `POST` | `/admin/signUp/batchDeleteUser` | 批量删除报名人员 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_sign_up_info` ... | [✨ LLM](docs/6163764df573b19a.md) |
| `POST` | `/admin/signUp/updateExpireTime` | 修改报名人员到期时间 | `admin_required` | `BRANCHED` | `xhy_sign_up_user` | [✨ LLM](docs/029bbe359bf12879.md) |
| `GET` | `/admin/signUp/existTags` | 获取当前报名已有的活动身份 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `xhy_sign_user_tag`, `xhy_user` ... | [✨ LLM](docs/0495e31c481cf3b8.md) |
| `POST` | `/admin/signUp/sortByTag` | 根据活动身份整理排序号 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `xhy_sign_user_tag` | [✨ LLM](docs/2ec66bcfb6a6b2cc.md) |
| `POST` | `/admin/signUp/updateSort` | 修改报名人员排序号 | `admin_required` | `COMPLEX` | `xhy_sign_up_user`, `xhy_sign_user_tag`, `xhy_user` ... | [✨ LLM](docs/7266c65c14be3676.md) |
| `GET` | `/admin/signUp/getImportExcel` | 动态获取导入模板 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_sign_up_info` | [✨ LLM](docs/2dd2c43a0b738f91.md) |
| `POST` | `/admin/signUp/batchSignUpByAdmin` | 批量代报名 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM ⚠️截断](docs/f4661c39d4299879.md) |
| `POST` | `/admin/signUp/importSignUpInfo` | 批量代报名导入人员信息 | `admin_required` | `BRANCHED` | `xhy_sign_up_info` | [✨ LLM](docs/4f125a031be59d28.md) |
| `GET` | `/admin/signUp/getFieldInfoImportExcel` | 下载报名信息导入模板（匹配键列 + 该活动对 C 端隐藏的字段列） | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_sign_up_info` | [✨ LLM](docs/86511cdf2a4c658b.md) |
| `POST` | `/admin/signUp/precheckFieldInfoImport` | 报名信息导入预检（只校验不落库，返回逐行匹配与值变化） | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_sign_up_info`, `xhy_user` | [✨ LLM](docs/db8a61289084dd96.md) |
| `POST` | `/admin/signUp/importFieldInfo` | 导入报名信息（回填/覆盖该活动对 C 端隐藏的字段，可选通知） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/5e983c475f78d727.md) |
| `POST` | `/admin/signUp/importAdminRemark` | 批量导入管理员备注信息 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/63ab29d086e47196.md) |
| `POST` | `/admin/signUp/updateBuyNum` | 修改企业码名额 | `admin_required` | `COMPLEX` | `xhy_sign_up_code`, `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/7158121bfc54b7e8.md) |
| `GET` | `/admin/signUp/materials` | 获取报名物料列表 | `admin_required` | `BRANCHED` | `xhy_sign_up_material`, `xhy_sign_up_material_receive` | [✨ LLM](docs/b1edd1d60944ad19.md) |
| `GET` | `/admin/signUp/getCheckFees` | 获取验票票种列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee_type`, `xhy_sign_up_fee` | [✨ LLM](docs/14ac8b17e446deb9.md) |
| `GET` | `/admin/signUp/getCheckAgendas` | 获取环节码可选环节列表 | `admin_required` | `BRANCHED` | `xhy_sign_up_info`, `zp_activity_agenda` | [✨ LLM](docs/f949a3b49716e03b.md) |
| `POST` | `/admin/signUp/addMaterials` | 添加报名物料 | `admin_required` | `COMPLEX` | `xhy_sign_up_material`, `zp_chamber` | [✨ LLM](docs/de51b25e4370f8da.md) |
| `POST` | `/admin/signUp/updateMaterials` | 编辑报名物料 | `admin_required` | `BRANCHED` | `xhy_sign_up_material` | [✨ LLM](docs/e508e920d1298fb5.md) |
| `POST` | `/admin/signUp/deleteMaterials` | 删除报名物料 | `admin_required` | `BRANCHED` | `xhy_sign_up_material` | [✨ LLM](docs/75ccfea3552ef446.md) |
| `GET` | `/admin/signUp/materialReceives` | 物料领取列表/验票记录列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_material`, `xhy_sign_up_material_receive` ... | [✨ LLM](docs/f30b56b43e5c9d73.md) |
| `POST` | `/admin/signUp/changeSignUser` | 更换报名人员 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_continue_education` ... | [✨ LLM](docs/20b20156b4e1bc67.md) |
| `POST` | `/admin/signUp/getUserFee` | 获取代报名用户当前需要支付的金额以及折扣信息 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_fee_type` ... | [✨ LLM](docs/145d242e590ef785.md) |
| `POST` | `/admin/signUp/payByAdmin` | 秘书处代缴费 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_continue_education` ... | [✨ LLM](docs/cef1965766fd8ccc.md) |
| `POST` | `/admin/signUp/modifyTotalFee` | 秘书处修改订单金额 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_request` ... | [✨ LLM](docs/1b9d12403a0f5505.md) |
| `GET` | `/admin/signUp/updateAddFeeRequiredConfig` |  | `admin_required` | `BRANCHED` | `xhy_sign_up_info` | [✨ LLM](docs/5373fd1fabc84541.md) |
| `GET` | `/admin/signUp/signUpExpertList` | 活动关联专家列表（分页） | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_expert`, `xhy_user`, `zp_expert_info` | [✨ LLM](docs/ccfed2c033077e33.md) |
| `GET` | `/admin/signUp/exportSignUpExperts` | 导出活动专家表单信息 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/3e15772fe00c7cc0.md) |
| `GET` | `/admin/signUp/signUpInfoBySuId` | 按报名事项 id 获取报名配置 | `admin_required` | `BRANCHED` | `xhy_sign_up_info` | [✨ LLM](docs/7b97b923663ab91b.md) |
| `POST` | `/admin/signUp/signUpExpertAdd` | 添加活动专家 | `admin_required` | `COMPLEX` | `xhy_sign_up_expert`, `xhy_sign_up_info` | [✨ LLM](docs/2cbc732b01de7c2a.md) |
| `POST` | `/admin/signUp/signUpExpertUpdate` | 编辑活动专家任务信息 | `admin_required` | `COMPLEX` | `xhy_sign_up_expert`, `xhy_sign_up_info` | [✨ LLM](docs/3582cf37b6409e7b.md) |
| `POST` | `/admin/signUp/signUpExpertFlowConfigUpdate` | 修改活动专家后续流程开关 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/ad070f580cd5d6f5.md) |
| `POST` | `/admin/signUp/signUpExpertRemove` | 移除活动专家 | `admin_required` | `COMPLEX` | `xhy_sign_up_expert`, `xhy_sign_up_info` | [✨ LLM](docs/79ee71eaff007c17.md) |
| `POST` | `/admin/signUp/refreshExpertCommitCode` | 刷新专家提交码 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/0cc60b102753d477.md) |

## AdminSkillExamController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/skillExam/list` | 考试批次列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_skill_exam` | [✨ LLM](docs/b0f86979e16f4ffb.md) |
| `GET` | `/admin/skillExam/detail` | 考试批次详情 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/388396d10d8650cc.md) |
| `POST` | `/admin/skillExam/add` | 新增考试批次 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/0826325726375b0e.md) |
| `POST` | `/admin/skillExam/update` | 更新考试批次 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/f546c956c0459bee.md) |
| `POST` | `/admin/skillExam/delete` | 删除考试批次 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/f89e26e6ab4be62e.md) |
| `POST` | `/admin/skillExam/online` | 上下线 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/7d15bf97a713973a.md) |
| `POST` | `/admin/skillExam/copy` | 复制考试批次（含考卷打分表单与报名配置，不含考评员/报名考生） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_fee_type`, `xhy_form` ... | [✨ LLM](docs/c7b6766cb287d874.md) |
| `GET` | `/admin/skillExam/paper/list` | 考卷列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_skill_exam_paper` | [✨ LLM](docs/3e4f1c17b8d5a7ea.md) |
| `GET` | `/admin/skillExam/paper/detail` | 考卷详情 | `admin_required` | `BRANCHED` | `xhy_skill_exam_paper` | [✨ LLM](docs/850a4b04ef02987b.md) |
| `POST` | `/admin/skillExam/paper/add` | 新增考卷 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form`, `xhy_form_page` ... | [✨ LLM](docs/7962694ce63eb578.md) |
| `POST` | `/admin/skillExam/paper/update` | 更新考卷 | `admin_required` | `COMPLEX` | `xhy_skill_exam_paper` | [✨ LLM](docs/4bbc92632335edcc.md) |
| `POST` | `/admin/skillExam/paper/delete` | 删除考卷 | `admin_required` | `COMPLEX` | `xhy_skill_exam_paper` | [✨ LLM](docs/66b0cf02cbd7f1e1.md) |
| `GET` | `/admin/skillExam/examiner/list` | 批次考评员列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_skill_examiner` | [✨ LLM](docs/7562d7ecfb2620ca.md) |
| `POST` | `/admin/skillExam/examiner/add` | 添加批次考评员（系统用户，不要求专家身份） | `admin_required` | `COMPLEX` | `xhy_skill_exam`, `xhy_skill_examiner` | [✨ LLM](docs/4ba740782c39cfcc.md) |
| `GET` | `/admin/skillExam/examiner/importTemplate` | 考评员导入模板（姓名、手机号） | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/07aedc9477484b75.md) |
| `POST` | `/admin/skillExam/examiner/import` | 导入考评员（Excel，按手机号匹配系统用户） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/b2adfaec44e79e6e.md) |
| `POST` | `/admin/skillExam/examiner/delete` | 删除考评员 | `admin_required` | `COMPLEX` | `xhy_skill_examiner` | [✨ LLM](docs/30ac7db4841edfdd.md) |
| `GET` | `/admin/skillExam/candidate/list` | 报名考生列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/56451094baad166a.md) |
| `POST` | `/admin/skillExam/candidate/import` | 导入考生（创建用户 + 报名关联 + 表单答案） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM ⚠️截断](docs/0e7da3b09bdf84db.md) |
| `POST` | `/admin/skillExam/candidate/delete` | 删除报名考生 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/eab86f8998ce2314.md) |
| `GET` | `/admin/skillExam/paper/pages` | 考卷试题（只读：页+字段+答案） | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/02bdd1497df6a14e.md) |
| `GET` | `/admin/skillExam/scoreResult/list` | 考试成绩列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/61887742e2e1503a.md) |
| `GET` | `/admin/skillExam/scoreResult/export` | 导出考试成绩（按筛选条件，含通过/未通过） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/aad30edd295038c7.md) |
| `GET` | `/admin/skillExam/score/list` | 考生大题评分明细 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_skill_exam_paper` ... | [✨ LLM](docs/d99b5d66c6ef608b.md) |
| `GET` | `/admin/skillExam/score/detail` | 评分详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/8d188ddc1bfe8f9d.md) |
| `POST` | `/admin/skillExam/score/modify` | 秘书处修改大题页评分 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/06da4f3b261f9754.md) |
| `GET` | `/admin/skillExam/score/log/list` | 考评记录（评分提交/修改日志） | `admin_required` | `SIMPLE_CRUD` | `xhy_skill_exam_score_log` | [✨ LLM](docs/e2ba8f8a8dc1a067.md) |
| `GET` | `/admin/skillExam/score/log/detail` | 考评记录详情（修改前/后对比） | `admin_required` | `BRANCHED` | `xhy_skill_exam_score_log` | [✨ LLM](docs/ebe285fa75dc0fcd.md) |

## AdminSmsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/sms/recharge_list` | 获取充值短信记录 | `admin_required` | `SIMPLE_CRUD` | `zp_sms_recharge` | [✨ LLM](docs/8d737d3565d31f23.md) |
| `GET` | `/admin/sms/record_list` | 获取短信发送记录 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/74fe6b1979034e9d.md) |
| `POST` | `/admin/sms/exportRecords` | 导出短信发送记录 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/05ccd70d8c057c70.md) |
| `GET` | `/admin/sms/batch_list` | 获取短信批次列表 | `admin_required` | `SIMPLE_CRUD` | `zp_sms_batch`, `zp_sms_record` | [✨ LLM](docs/29fbe6f423e709d4.md) |
| `GET` | `/admin/sms/batch_detail` | 获取短信批次详情 | `admin_required` | `BRANCHED` | `zp_sms_batch`, `zp_sms_record` | [✨ LLM](docs/a150bf33f23f3a6e.md) |
| `POST` | `/admin/sms/batch_resend` | 失败短信重发 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/d2f41202e4f53e21.md) |
| `GET` | `/admin/sms/getShortLink` | 获取小程序页面短链接 | `admin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/a7353e1a60724788.md) |
| `GET` | `/admin/sms/getWxCode` | 生成小程序码--无数量限制，参数为scene | `admin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/cf4199b7538c2d3e.md) |
| `POST` | `/admin/sms/foreach_notice` | 批量发送短信 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/0be835272c330f94.md) |
| `POST` | `/admin/sms/sendPassword` | 短信发送密码 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/75cba6517bf1496f.md) |
| `GET` | `/admin/sms/getRecordCountByType` | 短信统计 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_sms_record` | [✨ LLM](docs/ca43f3e0af3fafc8.md) |
| `POST` | `/admin/sms/updateSmsCloseById` | 修改某类短信的开关状态 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/408c2824121eb198.md) |
| `POST` | `/admin/sms/dhNotify` | 短信回执回调 | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_sms_record` | [✨ LLM](docs/5ac7b0f55f000177.md) |

## AdminSpecialFileController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/specialFile/list` | 文件列表 | `admin_required` | `COMPLEX` | `xhy_tag`, `zp_article_interactive`, `zp_role` ... | [✨ LLM](docs/b896b52a42893c15.md) |
| `GET` | `/admin/specialFile/roleCodes` | 可见角色范围 | `admin_required` | `SIMPLE_CRUD` | `zp_role` | [✨ LLM](docs/f2d4aee035ac4955.md) |
| `GET` | `/admin/specialFile/initSort` | 根据shId初始化文件库中的排序号 | `admin_required` | `SIMPLE_CRUD` | `zp_special_file` | [✨ LLM](docs/9aa06f85474299ef.md) |
| `POST` | `/admin/specialFile/save` | 保存文件 | `admin_required` | `COMPLEX` | `xhy_tag`, `zp_role`, `zp_special_file` | [✨ LLM](docs/375db444d5bd51df.md) |
| `POST` | `/admin/specialFile/batchSave` | 批量保存文件 | `admin_required` | `COMPLEX` | `xhy_tag`, `zp_role`, `zp_special_file` | [✨ LLM](docs/441c6291be2c3bfb.md) |
| `GET` | `/admin/specialFile/delete` | 删除文件 | `admin_required` | `BRANCHED` | `zp_special_file` | [✨ LLM](docs/25aab22486957af0.md) |
| `POST` | `/admin/specialFile/batchDelete` | 批量删除文件 | `admin_required` | `COMPLEX` | `zp_special_file` | [✨ LLM](docs/538510bce2c96612.md) |
| `POST` | `/admin/specialFile/move` | 调整文件排序 | `admin_required` | `COMPLEX` | `zp_special_file` | [✨ LLM](docs/3aa07ea70b07245d.md) |

## AdminStageController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/stage/init` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_stage` ... | [✨ LLM](docs/d2f60a5cd9a124ee.md) |
| `GET` | `/admin/stage/list` |  | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_stage`, `xhy_stage_task` | [✨ LLM](docs/1f0b575892f558c3.md) |
| `POST` | `/admin/stage/save` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_stage`, `xhy_stage_task` | [✨ LLM](docs/e7a03c66cb726759.md) |
| `POST` | `/admin/stage/delete` |  | `admin_required` | `COMPLEX` | `xhy_stage`, `xhy_stage_task` | [✨ LLM](docs/1b5949fcad508ab6.md) |
| `GET` | `/admin/stage/inflightDiff` |  | `admin_required` | `COMPLEX` | `xhy_stage`, `xhy_stage_instance`, `xhy_stage_task` | [✨ LLM](docs/bea7a188d891cc9c.md) |

## AdminStageInstanceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/stage/instance/detail` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_instance_task_snapshot` | [✨ LLM](docs/61df8d72a531378a.md) |
| `GET` | `/admin/stage/instance/stageTaskList` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_task_snapshot`, `xhy_stage_task_submit` | [✨ LLM](docs/643fe26537f90756.md) |
| `GET` | `/admin/stage/instance/records` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_instance_task_snapshot` ... | [✨ LLM](docs/f06a667f8b70c713.md) |
| `POST` | `/admin/stage/instance/task/submit` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/428f0ea781fa8b51.md) |
| `POST` | `/admin/stage/instance/task/draft/save` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/1670880da1fae50f.md) |
| `GET` | `/admin/stage/instance/task/draft` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_task_snapshot`, `xhy_stage_task_submit` | [✨ LLM](docs/ea2a8cb436587883.md) |
| `POST` | `/admin/stage/instance/task/draft/delete` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/2877487dc9da0253.md) |
| `POST` | `/admin/stage/instance/task/confirm` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_task_snapshot`, `xhy_stage_log` ... | [✨ LLM](docs/41d1190ab4fe86ea.md) |
| `POST` | `/admin/stage/instance/task/reject` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_task_snapshot`, `xhy_stage_log` ... | [✨ LLM](docs/654e9df97fed5eb0.md) |
| `POST` | `/admin/stage/instance/stage/advance` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_instance_task_snapshot` ... | [✨ LLM](docs/b373978af5b04593.md) |
| `POST` | `/admin/stage/instance/stage/rollback` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_log` | [✨ LLM](docs/dc1fbcb5b88e2bfd.md) |
| `POST` | `/admin/stage/instance/finish` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_log` | [✨ LLM](docs/baa66bcccadb8007.md) |
| `GET` | `/admin/stage/instance/stageCount` |  | `admin_required` | `COMPLEX` | `xhy_stage`, `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot` ... | [✨ LLM](docs/5f44e55425b4b962.md) |
| `GET` | `/admin/stage/instance/log` |  | `admin_required` | `COMPLEX` | `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot`, `xhy_stage_log` | [✨ LLM](docs/d294da631b2d1556.md) |
| `GET` | `/admin/stage/instance/syncPreview` |  | `admin_required` | `COMPLEX` | `xhy_stage`, `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot` ... | [✨ LLM](docs/5a8422433eec883c.md) |
| `POST` | `/admin/stage/instance/sync` |  | `admin_required` | `COMPLEX` | `xhy_stage`, `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot` ... | [✨ LLM](docs/e4f902b5a2257e23.md) |
| `POST` | `/admin/stage/instance/supplement/add` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_stage_instance`, `xhy_stage_instance_stage_snapshot` ... | [✨ LLM](docs/e1b2ed2e8974a178.md) |
| `POST` | `/admin/stage/instance/supplement/delete` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_stage_instance`, `xhy_stage_instance_task_snapshot` ... | [✨ LLM](docs/58fa4733a2a350e8.md) |

## AdminStatController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/stat/jobs` |  | `admin_required` | `SIMPLE_CRUD` | `zp_job` | [✨ LLM](docs/94a1bdde123b212a.md) |
| `GET` | `/admin/stat/memberFeeResults` |  | `admin_required` | `COMPLEX` | `xhy_member`, `zp_chamber_branch`, `zp_job` ... | [✨ LLM](docs/5514e1f9af81e54b.md) |
| `GET` | `/admin/stat/statMemberFee` |  | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/45b76c7662a48cea.md) |
| `GET` | `/admin/stat/exportStatMemberFee` |  | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/a4e64add6874e378.md) |
| `GET` | `/admin/stat/getPayListByDuration` | 按时间统计会员缴费列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_membership_payment` ... | [✨ LLM](docs/d4d4f149f15a538d.md) |
| `GET` | `/admin/stat/getPayListByMemberId` | 会员时间段内的缴费详情 | `admin_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/80e7b098cbb7ba68.md) |
| `GET` | `/admin/stat/getFeeInfoByDuration` | 按届数统计会员缴费总数 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/d8979a73a4334cbc.md) |
| `GET` | `/admin/stat/fields` | 可统计的字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` | [✨ LLM](docs/e1f416c5f02e58c6.md) |
| `GET` | `/admin/stat/fieldStat` | 字段统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/5a0b4de7b6cf7209.md) |
| `GET` | `/admin/stat/activityStat` | 活动统计 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/a8b8ca9333ea3f3a.md) |
| `GET` | `/admin/stat/activityStatExport` | 活动统计导出 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/1fd14e84f4aed198.md) |
| `GET` | `/admin/stat/statMemberFeeByJob` | 会费缴纳 按会员等级统计 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_membership_payment` ... | [✨ LLM](docs/796ab4707cd0b89c.md) |
| `GET` | `/admin/stat/expertFields` | 专家可统计的字段 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/a7c37d8789cb15a1.md) |
| `GET` | `/admin/stat/expertFieldStat` | 专家字段统计结果 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/43f8b8aaa4554418.md) |
| `GET` | `/admin/stat/memberActivityStatExport` | 会员参与活动次数统计导出 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/9896587d1c55041a.md) |
| `POST` | `/admin/stat/exportMemberShipStatusList` | 会费缴纳统计-按年导出 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/b018dffd6acef585.md) |
| `POST` | `/admin/stat/exportPayListByDuration` | 会费缴纳统计-按届导出 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/aa87496ca74b6641.md) |

## AdminSubjectServiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/subjectService/getServiceIdByType` | 根据协会id和主体类型查询绑定的服务窗口id | `admin_required` | `SIMPLE_CRUD` | `xhy_subject_service` | [✨ LLM](docs/47c39eeb5cc2c759.md) |
| `POST` | `/admin/subjectService/updateSubjectService` | 添加或更新某个协会的某个主体绑定的服务窗口 | `admin_required` | `BRANCHED` | `xhy_subject_service` | [✨ LLM](docs/7a03e7babef36d9f.md) |

## AdminSupplyDemandController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/supplyDemand/list` | 供求列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/0205c7f2050baf4a.md) |
| `POST` | `/admin/supplyDemand/updateViewDisplay` | 修改浏览显示 | `admin_required` | `BRANCHED` | `zp_supply_demand` | [✨ LLM](docs/c28e628f9a15d262.md) |
| `GET` | `/admin/supplyDemand/detail/{id}` | 供求详情 | `admin_required` | `BRANCHED` | `xhy_classification`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/55acf61bf825782b.md) |
| `POST` | `/admin/supplyDemand/update` | 编辑供求 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/f0bf3dfa9a8f9150.md) |
| `POST` | `/admin/supplyDemand/create` | 创建供求 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/f5230a98da88f681.md) |
| `POST` | `/admin/supplyDemand/online` | 上下线 | `admin_required` | `BRANCHED` | `zp_supply_demand` | [✨ LLM](docs/5c4cf63fb99e4806.md) |
| `POST` | `/admin/supplyDemand/onTop` | 置顶 | `admin_required` | `BRANCHED` | `zp_supply_demand` | [✨ LLM](docs/e0b231a37dd37334.md) |
| `POST` | `/admin/supplyDemand/audit` | 审核 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_score_config`, `xhy_member` ... | [✨ LLM](docs/f363ec2cb3740613.md) |
| `POST` | `/admin/supplyDemand/delete` | 删除 | `admin_required` | `COMPLEX` | `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/e6ee4094d1b95bf5.md) |

## AdminSupplyTagController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/supplyTag/list` | 标签列表 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/4554d3182512a3d5.md) |
| `GET` | `/admin/supplyTag/tagTree` | 标签树形结构 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/6b6451ebbe5a581b.md) |
| `POST` | `/admin/supplyTag/add` | 添加标签 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/ffa3da47cf5ee787.md) |
| `POST` | `/admin/supplyTag/update` | 编辑标签 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/71a54e78f57b64f2.md) |
| `POST` | `/admin/supplyTag/saveTagSort` | 标签排序保存 | `admin_required` | `BRANCHED` | `xhy_classification` | [✨ LLM](docs/2b3bbe8226fa6a17.md) |
| `POST` | `/admin/supplyTag/delete` | 删除标签 | `admin_required` | `COMPLEX` | `xhy_classification`, `zp_supply_demand_tag` | [✨ LLM](docs/63543ce49cca5b5a.md) |
| `POST` | `/admin/supplyTag/move` | 调整标签排序号 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/840e2ca3ce448e63.md) |

## AdminTagController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/tag/groupList` | 获取标签分组，带组内标签信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_tag`, `xhy_tag_group` | [✨ LLM](docs/27d8d26078a403b8.md) |
| `POST` | `/admin/tag/addGroup` | 添加标签组 | `admin_required` | `BRANCHED` | `xhy_tag_group` | [✨ LLM](docs/0137f08a5c912c30.md) |
| `POST` | `/admin/tag/updateGroup` | 编辑标签组 | `admin_required` | `BRANCHED` | `xhy_tag_group` | [✨ LLM](docs/1283ac6bdb9e7a77.md) |
| `POST` | `/admin/tag/deleteGroup` | 删除标签组 | `admin_required` | `COMPLEX` | `xhy_tag`, `xhy_tag_group`, `xhy_tag_subject` | [✨ LLM](docs/2ac684f837ef6501.md) |
| `POST` | `/admin/tag/moveGroup` | 调整分组排序 | `admin_required` | `SIMPLE_CRUD` | `xhy_tag_group` | [✨ LLM](docs/fe40f3acb2975d94.md) |
| `POST` | `/admin/tag/addTag` | 添加标签 | `admin_required` | `BRANCHED` | `xhy_tag` | [✨ LLM](docs/43c5b8fea402c728.md) |
| `POST` | `/admin/tag/updateTag` | 编辑标签 | `admin_required` | `BRANCHED` | `xhy_tag` | [✨ LLM](docs/de0f18a67fd1562a.md) |
| `POST` | `/admin/tag/deleteTag` | 删除标签 | `admin_required` | `COMPLEX` | `xhy_tag`, `xhy_tag_subject` | [✨ LLM](docs/e8fe99cc44784dde.md) |
| `POST` | `/admin/tag/addSubjectTag` | 给主体添加标签,subjectType 1会员 2单位 3个人 | `admin_required` | `COMPLEX` | `xhy_tag`, `xhy_tag_subject` | [✨ LLM](docs/fa3838b0232a750f.md) |
| `POST` | `/admin/tag/batchAddSubjectTags` | 批量给主体添加标签,subjectType 1会员 2单位 3个人 | `admin_required` | `COMPLEX` | `xhy_tag`, `xhy_tag_subject` | [✨ LLM](docs/9596ce90cc94b17f.md) |
| `POST` | `/admin/tag/deleteSubjectTag` | 删除主体标签 | `admin_required` | `BRANCHED` | `xhy_tag_subject` | [✨ LLM](docs/ae63029864722dc7.md) |
| `POST` | `/admin/tag/batchDeleteSubjectTags` | 批量删除主体标签 | `admin_required` | `BRANCHED` | `xhy_tag`, `xhy_tag_subject` | [✨ LLM](docs/6a90303347f7c135.md) |
| `GET` | `/admin/tag/getSubjectTags` | 获取主体标签信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_tag`, `xhy_tag_subject` | [✨ LLM](docs/74ebab9ed7620f98.md) |
| `GET` | `/admin/tag/batchGetSubjectTags` | 批量获取主体标签信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_tag_subject` | [✨ LLM](docs/ede3cdb1c4c0b778.md) |

## AdminTaskController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/task/taskList` | 任务列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_task` | [✨ LLM](docs/11d5efcc635ff14e.md) |
| `GET` | `/admin/task/detail` | 任务详情 | `admin_required` | `BRANCHED` | `xhy_task` | [✨ LLM](docs/5bcba0638fed7701.md) |
| `POST` | `/admin/task/create` | 创建任务 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/b5d3fb605ace86ae.md) |
| `POST` | `/admin/task/delete` | 删除任务 | `admin_required` | `COMPLEX` | `xhy_task`, `xhy_task_executor` | [✨ LLM](docs/8836af263318f658.md) |
| `POST` | `/admin/task/updateTakTitle` | 修改任务标题 | `admin_required` | `BRANCHED` | `xhy_task` | [✨ LLM](docs/b7fa733d2760d939.md) |
| `POST` | `/admin/task/updateStartTime` | 修改任务开始时间 | `admin_required` | `BRANCHED` | `xhy_task` | [✨ LLM](docs/d876d2c783b4ed81.md) |
| `POST` | `/admin/task/updateEndTime` | 修改任务结束时间 | `admin_required` | `BRANCHED` | `xhy_task` | [✨ LLM](docs/bdece7116700b5d0.md) |
| `GET` | `/admin/task/executorList` | 任务接收人列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/a5c08b7748f6a8c7.md) |
| `POST` | `/admin/task/executorDetail` | 任务执行详情 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/93bb2bd52ed7664f.md) |
| `POST` | `/admin/task/noticeAll` | 一键通知未完成会员 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/750f68d7595fdb02.md) |
| `POST` | `/admin/task/noticeSingle` | 单独通知某个会员 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/67b6d9be6e464822.md) |
| `POST` | `/admin/task/noticeBatch` | 批量通知勾选的执行人 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/ad27e4eb716c6cb9.md) |
| `GET` | `/admin/task/messageRecord` | 消息通知记录 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_task` ... | [✨ LLM](docs/74b9fe5befb715b9.md) |

## AdminTencentMeetingController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/tencentMeeting/list` | 获取腾讯会议列表 | `admin_required` | `BRANCHED` | `zp_tencent_meeting`, `zp_training_course` | [✨ LLM](docs/c9c68ef240dd1c39.md) |
| `POST` | `/admin/tencentMeeting/bindingSection` | 腾讯会议批量绑定章节 | `admin_required` | `BRANCHED` | `zp_tencent_meeting` | [✨ LLM](docs/5c27b6c0598edc5b.md) |
| `POST` | `/admin/tencentMeeting/create` | 创建腾讯会议 | `admin_required` | `COMPLEX` | `zp_tencent_meeting`, `zp_training_course` | [✨ LLM](docs/9e02c0d140c639dc.md) |
| `POST` | `/admin/tencentMeeting/update` | 编辑腾讯会议 | `admin_required` | `COMPLEX` | `zp_tencent_meeting`, `zp_training_course` | [✨ LLM](docs/8f7c7037147ef6d3.md) |
| `GET` | `/admin/tencentMeeting/detail` | 腾讯会议详情 | `admin_required` | `BRANCHED` | `zp_tencent_meeting` | [✨ LLM](docs/2e2535bc73d579b3.md) |

## AdminTrainingCourseController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/training/courseList` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_sign_up_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/d09281afb834ef42.md) |
| `GET` | `/admin/training/courseDetail` | 培训课程详情 | `admin_required` | `COMPLEX` | `xhy_user`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/f12c0c95f08a7a81.md) |
| `GET` | `/admin/training/sections` | 培训章节列表 | `admin_required` | `BRANCHED` | `xhy_training_section`, `zp_training_course` | [✨ LLM](docs/4f4eec694093bac7.md) |
| `POST` | `/admin/training/addSection` | 添加章节 | `admin_required` | `COMPLEX` | `xhy_training_section`, `zp_training_course` | [✨ LLM](docs/96226a114625f779.md) |
| `POST` | `/admin/training/updateSection` | 编辑章节 | `admin_required` | `BRANCHED` | `xhy_training_section`, `zp_training_course` | [✨ LLM](docs/4e9efcaea735ad06.md) |
| `POST` | `/admin/training/deleteSection` | 删除章节 | `admin_required` | `BRANCHED` | `xhy_training_section` | [✨ LLM](docs/3d913bbf9b1b25fc.md) |
| `POST` | `/admin/training/trainingUsers` | 报名人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7eec85488d731bb7.md) |
| `POST` | `/admin/training/onlineClassroom/create` | 创建培训内容 | `admin_required` | `COMPLEX` | `xhy_compress_url`, `xhy_exercise`, `zp_online_classroom` ... | [✨ LLM](docs/43839e91628edc81.md) |
| `POST` | `/admin/training/onlineClassroom/update` | 修改培训内容 | `admin_required` | `COMPLEX` | `xhy_compress_url`, `xhy_exercise`, `zp_online_classroom` ... | [✨ LLM](docs/5f11c73fec8d3695.md) |
| `GET` | `/admin/training/onlineClassroom/detail` | 培训内容详情 | `admin_required` | `COMPLEX` | `xhy_exercise`, `zp_article_interactive`, `zp_online_classroom` | [✨ LLM](docs/e44a17ed6524bc52.md) |
| `POST` | `/admin/training/createExamination` | 创建考试 | `admin_required` | `COMPLEX` | `xhy_exercise`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/7b3ad7b19ed89a95.md) |
| `POST` | `/admin/training/updateExamination` | 更新考试 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_exercise` ... | [✨ LLM](docs/700e8a8a2880e13d.md) |
| `GET` | `/admin/training/examinationResultList` | 考试结果列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/00a5a9f06c7a79db.md) |
| `POST` | `/admin/training/exportUsers` | 报名人员导出 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/833f2b1f116b5b08.md) |
| `POST` | `/admin/training/course/create` | 创建培训课程 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/48f9e9363f458e89.md) |
| `POST` | `/admin/training/course/update` | 编辑培训课程 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/f5efa959fe2cf03a.md) |
| `POST` | `/admin/training/course/online` | 培训课程上下线 | `admin_required` | `BRANCHED` | `zp_training_course` | [✨ LLM](docs/e81b6dfed202319d.md) |
| `POST` | `/admin/training/course/delete` | 删除培训课程 | `admin_required` | `COMPLEX` | `xhy_point_relation`, `xhy_sign_up_info`, `xhy_sign_up_request` ... | [✨ LLM](docs/3888f2dbf3d2c057.md) |
| `POST` | `/admin/training/course/move` | 培训课程调整排序号 | `admin_required` | `COMPLEX` | `zp_training_course` | [✨ LLM](docs/423b19af74d47faf.md) |
| `POST` | `/admin/training/course/copy` | 复制培训课程 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_exercise`, `xhy_fee_type` ... | [✨ LLM](docs/24339e0f74293a56.md) |
| `POST` | `/admin/training/course/reference` | 课程内容引用 | `admin_required` | `COMPLEX` | `xhy_training_section`, `zp_online_classroom`, `zp_tencent_meeting` ... | [✨ LLM](docs/384586d2a3a2c761.md) |
| `POST` | `/admin/training/course/unreference` | 取消课程内容引用 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/aeb81f25b5f01590.md) |
| `POST` | `/admin/training/batchCreateCert` | 批量发证 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_auto_gen_record`, `xhy_company` ... | [✨ LLM](docs/6c22254384a7ab0d.md) |
| `GET` | `/admin/training/getSignUpCode` | 获取报名二维码 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_user`, `zp_activity_wxacode` ... | [✨ LLM](docs/2fa8ee990f50e958.md) |
| `POST` | `/admin/training/changeSignUser` | 更换报名人员 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_continue_education` ... | [✨ LLM](docs/67fd62475fb271b3.md) |

## AdminTrainingStudentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/training/student/list` | 学员列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/d7177cd6dc35b24d.md) |
| `GET` | `/admin/training/student/profile` | 学员详情页头 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/41928d52a65c2400.md) |
| `GET` | `/admin/training/student/trainingRecords` | 学员培训记录 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/dfd3e16f12778e69.md) |
| `GET` | `/admin/training/student/courseProgress` | 学员课程进度 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/492b276c45b22d1f.md) |
| `GET` | `/admin/training/student/examRecords` | 学员考试记录 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/04870274ff8d19c0.md) |

## AdminUserIndustryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/user/industry/industryStat` | 会员按行业统计 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/076d478121aaef36.md) |

## AdminUserManageController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/user/manage/getPersonList` | 获取用户管理个人列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/839966daa32ed1e4.md) |
| `GET` | `/admin/user/manage/getUserInfo` | 获取个人信息 | `admin_required` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/74a8b7e23f8fd084.md) |
| `POST` | `/admin/user/manage/updateAvatar` | 修改用户头像 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/fe7eb4b19224c463.md) |
| `GET` | `/admin/user/manage/getCompanyList` | 获取单位列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/edf829adf48ab19a.md) |
| `GET` | `/admin/user/manage/getCompanyDetail` | 根据companyId获取单位详情 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/050fa3c654404ebc.md) |
| `POST` | `/admin/user/manage/changeCompanyAdmin` | 更换单位管理员 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_user` | [✨ LLM](docs/e0233e5689e7d3e0.md) |
| `POST` | `/admin/user/manage/markReception` | 设置接待员 | `admin_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/59f6804a1ebe3f8d.md) |
| `POST` | `/admin/user/manage/updatePersonInfo` | 添加或修改个人信息 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7d741dcbda041e2a.md) |
| `GET` | `/admin/user/manage/userFields` | 获取用户字段及其值 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/39e3fe41255e29db.md) |
| `POST` | `/admin/user/manage/updateCompanyInfo` | 添加或修改单位信息 | `admin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/81d8ff9631092d45.md) |
| `GET` | `/admin/user/manage/companyFields` | 获取单位字段及其值 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/e5ecf582568b3eb4.md) |
| `POST` | `/admin/user/manage/deletePerson` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/bb3655c97e2bdc96.md) |
| `POST` | `/admin/user/manage/deleteCompany` |  | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/8f547f0a83f404ae.md) |
| `POST` | `/admin/user/manage/exportPersonList` | 导出个人列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/37a82427c4c19157.md) |
| `GET` | `/admin/user/manage/exportCompanyList` | 导出单位列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/5d2a3cbaa4477145.md) |
| `GET` | `/admin/user/manage/getAssociatedCompanyName` | 获取用户关联的单位名称 | `admin_required` | `BRANCHED` | `xhy_company`, `xhy_user` | [✨ LLM](docs/5b9f41d94a3b4336.md) |
| `GET` | `/admin/user/manage/getAssociatedCompanyId` | 获取用户关联的companyId | `admin_required` | `BRANCHED` | `xhy_user` | [✨ LLM](docs/b3686ff87fd4f7ab.md) |
| `GET` | `/admin/user/manage/getCompanyListForSelect` | 获取用于关联的单位列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `xhy_user` | [✨ LLM](docs/306a3dee1fb84939.md) |
| `POST` | `/admin/user/manage/associateUser` | 关联用户成为单位员工 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_user` | [✨ LLM](docs/ab164ee0f818c5c3.md) |
| `GET` | `/admin/user/manage/user/excelTemplate` | 获取用户导入模板 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/652f6996b9c1829a.md) |
| `POST` | `/admin/user/manage/user/importPreview` | 用户导入预检 | `admin_required` | `BRANCHED` | - | [✨ LLM](docs/26feddb291072418.md) |
| `POST` | `/admin/user/manage/user/import` | 用户导入 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/70ae028f00b57d3f.md) |
| `GET` | `/admin/user/manage/company/excelTemplate` | 获取单位导入模板 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/6581e40e476f9693.md) |
| `POST` | `/admin/user/manage/company/importPreview` | 单位导入预检 | `admin_required` | `COMPLEX` | `xhy_classification` | [✨ LLM](docs/e5e84a739ff416f1.md) |
| `POST` | `/admin/user/manage/company/import` | 单位导入 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/0987a5072ad2be62.md) |
| `POST` | `/admin/user/manage/company/updateInitPwd` | 修改单位初始化密码 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_config` | [✨ LLM](docs/377a33a2dd54c8d1.md) |
| `POST` | `/admin/user/manage/company/resetPwd` | 重置单位密码 | `admin_required` | `COMPLEX` | `xhy_company` | [✨ LLM](docs/28c2b0c0b30cc820.md) |
| `POST` | `/admin/user/manage/user/updateInitPwd` | 修改个人初始化密码 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_user` | [✨ LLM](docs/4d37e15f75aa62ef.md) |
| `POST` | `/admin/user/manage/user/resetPwd` | 重置个人密码 | `admin_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/00389b83a8616f87.md) |

## AdminUserMessageController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/message/poll` | 检查当前管理员提醒并取得消息摘要 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_oa_apply`, `xhy_process` ... | [✨ LLM](docs/2baf8b65b0505b57.md) |
| `GET` | `/admin/message/list` | 当前管理员收件列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_oa_apply`, `xhy_process` ... | [✨ LLM](docs/37b2cdc7406d8ac5.md) |
| `POST` | `/admin/message/{id}/read` | 阅读当前管理员的一条消息 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_oa_apply`, `xhy_process` ... | [✨ LLM](docs/e5f89b3e491a0565.md) |
| `GET` | `/admin/message/{id}/detail` | 当前收件消息及有权处理的 OA 详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/d12de489c2590179.md) |

## AdminUserPointController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/point/pointList` | 会员积分汇总记录 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_point` ... | [✨ LLM](docs/2ae3566e235c0fdd.md) |
| `GET` | `/admin/point/searchPoint` | 单个会员积分明细记录 | `admin_required` | `SIMPLE_CRUD` | `xhy_point`, `xhy_point_rule_new` | [✨ LLM](docs/fb79f3244db51c38.md) |
| `POST` | `/admin/point/addPoint` | 添加积分明细 | `admin_required` | `COMPLEX` | `xhy_global_score_config`, `xhy_point`, `xhy_point_rule_new` | [✨ LLM](docs/8ea425bb6337ff3e.md) |
| `POST` | `/admin/point/calPoint` | 积分计算 | `admin_required` | `BRANCHED` | `xhy_point_rule_new` | [✨ LLM](docs/8a3f1d15328db402.md) |
| `POST` | `/admin/point/deletePoint` | 删除积分明细 | `admin_required` | `COMPLEX` | `xhy_point` | [✨ LLM](docs/8e84306bb107d990.md) |
| `POST` | `/admin/point/updatePointContent` | 编辑积分事项 | `admin_required` | `BRANCHED` | `xhy_point` | [✨ LLM](docs/7d545c010e0542ad.md) |
| `POST` | `/admin/point/updatePointExpire` | 批量修改积分有效期 | `admin_required` | `COMPLEX` | `xhy_point` | [✨ LLM](docs/e22436c1dc866125.md) |
| `POST` | `/admin/point/excelImport` | 导入积分明细 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/43e511bcdbef2d47.md) |
| `GET` | `/admin/point/excelExport` | 导出积分明细 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_point` ... | [✨ LLM](docs/09f9699536ac85fb.md) |
| `GET` | `/admin/point/ruleList` | 积分规则列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_point_rule_new` | [✨ LLM](docs/36c190292db3f772.md) |
| `GET` | `/admin/point/ruleDetail` | 积分规则详情 | `admin_required` | `BRANCHED` | `xhy_point_rule_new` | [✨ LLM](docs/461145ba041e894b.md) |
| `POST` | `/admin/point/addRule` | 添加积分规则 | `admin_required` | `BRANCHED` | `xhy_point_rule_new` | [✨ LLM](docs/cc96ab13bf79c10d.md) |
| `POST` | `/admin/point/updateRule` | 编辑积分规则 | `admin_required` | `BRANCHED` | `xhy_point_rule_new` | [✨ LLM](docs/b46463a19443291f.md) |
| `POST` | `/admin/point/deleteRule` | 删除积分规则 | `admin_required` | `COMPLEX` | `xhy_global_score_config`, `xhy_point_relation`, `xhy_point_rule_new` | [✨ LLM](docs/facd6781bb69acb9.md) |
| `GET` | `/admin/point/applyInfo` | 积分申请详情 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/24510810dcf65931.md) |

## AdminUserUpdateLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/modifyLog/memberModifyLogs` | 会员修改日列表，包含会员信息，单位信息，人员信息修改 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` ... | [✨ LLM](docs/4d96e18c61a5f261.md) |
| `POST` | `/admin/modifyLog/batchRead` | 批量已读 | `admin_required` | `SIMPLE_CRUD` | `zp_user_modify_log` | [✨ LLM](docs/375f44af6f21820b.md) |
| `GET` | `/admin/modifyLog/userModifyLogs` | 用户修改日志列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_user`, `zp_user_log_detail`, `zp_user_modify_log` | [✨ LLM](docs/6590888deaf4a76b.md) |
| `GET` | `/admin/modifyLog/logDetailList` | 日志详情 | `admin_required` | `SIMPLE_CRUD` | `zp_user_log_detail`, `zp_user_modify_log` | [✨ LLM](docs/787296ca29dce61d.md) |
| `POST` | `/admin/modifyLog/deleteLog` | 删除日志记录 | `admin_required` | `BRANCHED` | `zp_user_modify_log` | [✨ LLM](docs/55ce149ee89a1126.md) |
| `POST` | `/admin/modifyLog/updateLog` | 修改日志记录 | `admin_required` | `BRANCHED` | `zp_user_modify_log` | [✨ LLM](docs/ed7dadde2dbbcfae.md) |

## AdminViewRecordController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/views/list` | 浏览记录列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/fb822c645b18e770.md) |

## AdminVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/vote/groupList` | 分组列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_vote_group` | [✨ LLM](docs/6f39deebfd2a6924.md) |
| `GET` | `/admin/vote/groupDetail` | 分组详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/0d36c9727215b110.md) |
| `POST` | `/admin/vote/addGroup` | 创建分组 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/904dff80d51a5f7f.md) |
| `POST` | `/admin/vote/updateGroup` | 修改分组信息 | `admin_required` | `COMPLEX` | `xhy_task`, `xhy_vote_group` | [✨ LLM](docs/5c0bbfcc7367184a.md) |
| `POST` | `/admin/vote/updateGroupSwitch` | 修改分组开关（手写签字/禁止弃权/填写反对意见） | `admin_required` | `BRANCHED` | `xhy_vote_group` | [✨ LLM](docs/e37f429638ca3f09.md) |
| `POST` | `/admin/vote/freshVoteCode` | 刷新分组表决码 | `admin_required` | `COMPLEX` | `xhy_vote_group`, `zp_chamber` | [✨ LLM](docs/7099e07e25d63e8d.md) |
| `POST` | `/admin/vote/deleteGroup` | 删除分组 | `admin_required` | `COMPLEX` | `xhy_task`, `xhy_task_executor`, `xhy_vote_group` | [✨ LLM](docs/ac69cf99a2822770.md) |
| `GET` | `/admin/vote/list` | 表决列表 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_vote_group`, `zp_vote` ... | [✨ LLM](docs/1857d9fea35489fc.md) |
| `GET` | `/admin/vote/exportList` | 表决列表导出 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/3d7812a146ba236a.md) |
| `GET` | `/admin/vote/genQrCode` | 生成单个表决小程序码 | `admin_required` | `COMPLEX` | `zp_chamber`, `zp_vote` | [✨ LLM](docs/e96a3901a4130856.md) |
| `GET` | `/admin/vote/{id}/detail` | 表决详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/03f92cd4d80d93a0.md) |
| `POST` | `/admin/vote/add` | 创建表决 | `admin_required` | `COMPLEX` | `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/25b97b3a4138ee24.md) |
| `POST` | `/admin/vote/update` | 编辑表决 | `admin_required` | `BRANCHED` | `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/41cd68cbf5cffe17.md) |
| `POST` | `/admin/vote/move` | 修改分组内表决排序 | `admin_required` | `BRANCHED` | `zp_vote` | [✨ LLM](docs/68e6aacd9ac347db.md) |
| `POST` | `/admin/vote/{id}/sendVote` | 发送表决消息 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/dfb8c1aff4734189.md) |
| `GET` | `/admin/vote/{id}/messageUsers` | 收到表决消息的用户信息 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/f9257ee6042ea4b6.md) |
| `POST` | `/admin/vote/{id}/submitResult` | 投票结果： 2 已通过 -1 未通过 | `admin_required` | `COMPLEX` | `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/86f21905fd00e91a.md) |
| `POST` | `/admin/vote/{id}/online` | 上/下线 | `admin_required` | `BRANCHED` | `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/746b6b25de97eb34.md) |
| `POST` | `/admin/vote/{id}/delete` | 删除表决 | `admin_required` | `BRANCHED` | `zp_vote` | [✨ LLM](docs/0d839576dd7c4d11.md) |
| `POST` | `/admin/vote/batchDelete` | 批量删除表决 | `admin_required` | `BRANCHED` | `zp_vote` | [✨ LLM](docs/d067eb372da771a7.md) |
| `POST` | `/admin/vote/{id}/deploy` | 公布表决 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/5a5cb26713c70755.md) |
| `GET` | `/admin/vote/voteUserList` | 表决结果列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/afabefc84c477863.md) |
| `GET` | `/admin/vote/{id}/deleteVoteUser` | 删除表决结果 | `admin_required` | `BRANCHED` | `zp_vote_user` | [✨ LLM](docs/be5fe445b6e16afa.md) |
| `GET` | `/admin/vote/statVote` | 表决统计 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/e582785bc7c7b347.md) |
| `POST` | `/admin/vote/{id}/supervisorSign` | 保存监票员签名（首次保存后不可修改） | `admin_required` | `BRANCHED` | `zp_vote` | [✨ LLM](docs/8696f7eee4cb55e7.md) |
| `POST` | `/admin/vote/updateProceed` | 修改现场表决的进行状态 | `admin_required` | `BRANCHED` | `zp_vote` | [✨ LLM](docs/c181a14faea81e24.md) |
| `POST` | `/admin/vote/excelImport` | 导入表决 | `admin_required` | `BRANCHED` | `xhy_vote_group`, `zp_vote` | [✨ LLM](docs/38bee321f803b79b.md) |
| `GET` | `/admin/vote/export` | 表决导出 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/39107634aedb9c31.md) |
| `POST` | `/admin/vote/incrTicket` | 议事表决加票 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/d27f07f1c5907e69.md) |

## AdminVoucherController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/admin/voucher/givenToUser` | 发放代金券（个人或单位） | `admin_required` | `BRANCHED` | `xhy_company`, `xhy_voucher` | [✨ LLM](docs/42b17dc941903c80.md) |
| `POST` | `/admin/voucher/givenByJob` | 根据职务发放代金券（个人会员发放到个人，单位会员为单位内所有人共享） | `admin_required` | `BRANCHED` | `xhy_member`, `xhy_voucher` | [✨ LLM](docs/2e558e9922deb9ae.md) |
| `POST` | `/admin/voucher/delete` | 删除代金券 | `admin_required` | `BRANCHED` | `xhy_voucher` | [✨ LLM](docs/feaaa421cfb40fbb.md) |
| `POST` | `/admin/voucher/changeOwner` | 修改代金券所有人 | `admin_required` | `COMPLEX` | `xhy_voucher` | [✨ LLM](docs/058e6fd31041b759.md) |
| `GET` | `/admin/voucher/list` | 代金券列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_user` ... | [✨ LLM](docs/70e5695e7bc17862.md) |

## AdminWechatWorkController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/wechatWork/getTempAuthCodeUrl` | 获取授权页网址 | `admin_required` | `COMPLEX` | - | [✨ LLM](docs/ed1d17103bee997e.md) |
| `GET` | `/admin/wechatWork/getWechatWork` | 获取wechatWork信息 | `admin_required` | `SIMPLE_CRUD` | `zp_wechat_work` | [✨ LLM](docs/854e84c2dcce0a19.md) |
| `POST` | `/admin/wechatWork/updateContactSecret` | 绑定contactSecret | `admin_required` | `SIMPLE_CRUD` | `zp_wechat_work` | [✨ LLM](docs/d900a422292b773f.md) |

## AdminWorksCommissionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/worksCommission/list` | 投稿作品列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/f739d3b2a1988e8a.md) |
| `GET` | `/admin/worksCommission/detail` | 投稿作品详情 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/92be4f8e1db6c2d5.md) |
| `POST` | `/admin/worksCommission/delete` | 删除投稿作品 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/42a78b4294f365d6.md) |
| `POST` | `/admin/worksCommission/audit` | 审核投稿作品 | `admin_required` | `BRANCHED` | `xhy_works_commission` | [✨ LLM](docs/5750a0e7b048c6a7.md) |
| `GET` | `/admin/worksCommission/exportWorkCommissions` | 导出作品投稿记录 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/6f572fb5ebaa486c.md) |
| `GET` | `/admin/worksCommission/updateViewAndLikeDisplay` | 更新用于展示的浏览数和点赞数 | `admin_required` | `BRANCHED` | `zp_article_interactive` | [✨ LLM](docs/0b6cc86eb3b00614.md) |

## AdminWxMpController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/api/getAuthorizerInfo` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber`, `zp_wx_mp_authorize` | [✨ LLM](docs/c60bd5881c182236.md) |
| `GET` | `/admin/api/auth/goto_auth_url` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/202246c029e3d759.md) |
| `GET` | `/admin/api/auth/jump` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version`, `zp_wx_mp_authorize` | [✨ LLM](docs/7ebacef559a1c675.md) |
| `GET` | `/admin/api/getMpInfo` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_wx_mp_authorize` | [✨ LLM](docs/19e6c520e3fb094c.md) |
| `POST` | `/admin/api/bindingMiniApp` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/340e784e84d139d0.md) |
| `GET` | `/admin/api/getMiniApp` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/2a6df408fc7a72f3.md) |
| `GET` | `/admin/api/fansList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_wx_open_fans` | [✨ LLM](docs/520dd792e09edf23.md) |
| `GET` | `/admin/api/resetTemplateMsg` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/15cdfed544c2c5fd.md) |

## AiAgentServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/aiAgent/verifySuperAdmin` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/31d4b3affeb5cbe7.md) |
| `GET` | `/server/aiAgent/verifyAdmin` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/cb69120f643501a9.md) |

## CertServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/cert/saveImg` |  | `public_ignore_path` | `COMPLEX` | `xhy_cert_auto_gen_record`, `xhy_form_answer`, `zp_cert` ... | [✨ LLM](docs/83ad3924c8fe13a4.md) |
| `POST` | `/server/cert/certImgTaskComplete` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_cert_auto_gen_record` | [✨ LLM](docs/51a01640a6712c76.md) |
| `GET` | `/server/cert/certDetail` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/c351ca705b4a7733.md) |
| `GET` | `/server/cert/genCertQrCode` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_member_cert` | [✨ LLM](docs/152e0fcebd83d374.md) |
| `GET` | `/server/cert/getCertLevelPages` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/5c3319c361e814d4.md) |
| `GET` | `/server/cert/pullCertImgTask` |  | `public_ignore_path` | `COMPLEX` | `xhy_cert_auto_gen_record`, `zp_member_cert` | [✨ LLM](docs/3f1989080a16bde0.md) |

## ChamberServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/chamber/getAll` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/494d351f563a7592.md) |
| `POST` | `/server/chamber/removeCache` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/ebb117ac7f141830.md) |
| `GET` | `/server/chamber/getById` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/e37dfa0c518fdf77.md) |
| `GET` | `/server/chamber/getProcessConfig` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_process_config` | [✨ LLM](docs/0ebe76441439fceb.md) |
| `GET` | `/server/chamber/getGlobalConfig` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/05c56172661182d6.md) |
| `GET` | `/server/chamber/getBranchName` |  | `public_ignore_path` | `BRANCHED` | `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/f60372f058edc5fe.md) |
| `GET` | `/server/chamber/getShIdByChamberName` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/fd292949f232e8b3.md) |
| `GET` | `/server/chamber/getChamberByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/a72a62273d42f883.md) |
| `GET` | `/server/chamber/getChamberBranchesWithoutSettle` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/54b74c2db0beb73b.md) |
| `GET` | `/server/chamber/getMinaStyleConfig` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_mina_style_config` | [✨ LLM](docs/7f3a8d82667d3348.md) |
| `POST` | `/server/chamber/addStatisticsReportTemporaryByShId` |  | `public_ignore_path` | `COMPLEX` | `zp_statistics_report_temporary` | [✨ LLM](docs/f14f870359badcbb.md) |
| `POST` | `/server/chamber/insertLog` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_admin_op_log` | [✨ LLM](docs/ab5960c5a48c189e.md) |
| `POST` | `/server/chamber/addOrUpdateChamberVersion` |  | `public_ignore_path` | `BRANCHED` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/1d9449109478c69e.md) |
| `POST` | `/server/chamber/updateByMinaStatus` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/1c4667dbca029f37.md) |
| `GET` | `/server/chamber/getAuthAppIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_wx_mp_authorize` | [✨ LLM](docs/c2b45bd7c3149451.md) |
| `GET` | `/server/chamber/getRelationShIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_tech_support_chamber`, `zp_chamber` | [✨ LLM](docs/618c5c025f7afdf4.md) |

## ClassificationServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/classification/findByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/f88309e9d3826b0f.md) |
| `POST` | `/server/classification/genRecordNo` |  | `public_ignore_path` | `COMPLEX` | `xhy_no_job_level_config`, `xhy_no_rule` | [✨ LLM](docs/5f423fc95af7cf53.md) |
| `GET` | `/server/classification/getTagNameByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/00f7c9228fe14f1b.md) |
| `GET` | `/server/classification/getListByType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/6fa6be484c2c2d53.md) |
| `GET` | `/server/classification/getTagListWithUsed` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification`, `zp_training_course` | [✨ LLM](docs/b3434142b4603bdf.md) |

## CommentServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/comment/getCountBySubjectId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_comment` | [✨ LLM](docs/126fdc98e0b25ff1.md) |

## CommonController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/qr/getClientId` |  | `public_ignore_path` | `BRANCHED` | - | [✨ LLM](docs/8396887192ff3a44.md) |
| `POST` | `/qr/verifyCode` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_global_config`, `xhy_user` ... | [✨ LLM](docs/0213a4684807fd49.md) |
| `POST` | `/qr/verifyEmailCode` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/7b352f7f436dd3d3.md) |

## CompanyServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/company/checkCompanyIsExist` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/7c263860556375a3.md) |
| `POST` | `/server/company/insert` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_global_config`, `zp_company_content` ... | [✨ LLM](docs/d6b45865b43fbe92.md) |
| `GET` | `/server/company/getCompanyByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/7d12243b24c85e47.md) |

## DateTransferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/df/dealFirstLetter` |  | `admin_required` | `BRANCHED` | `xhy_user` | [✨ LLM](docs/29f80e5cc9b382fd.md) |
| `POST` | `/admin/df/dealAnswerRepeat` |  | `admin_required` | `BRANCHED` | `xhy_form_answer` | [✨ LLM](docs/20f9dccba61d7fa3.md) |

## ExceptionServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/exception/addExceptionLog` | 记录异常日志 | `public_ignore_path` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/439ca75b13446c64.md) |

## ExpertServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/expert/list` | 专家库列表 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/24951b0a5114bd01.md) |

## ExportTaskServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/exportTask/addTask` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_user` | [✨ LLM](docs/a38ef328cf6da8d7.md) |
| `POST` | `/server/exportTask/updateTask` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_export_task` | [✨ LLM](docs/fb56c32e0bf08a94.md) |
| `POST` | `/server/exportTask/updateUploadSize` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_export_task` | [✨ LLM](docs/24430b02a10b915f.md) |
| `GET` | `/server/exportTask/findToDo` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_export_task` | [✨ LLM](docs/12d81ca9814715ad.md) |

## FddPrintController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/fddPrint/getCaptcha` | 获取验证码 | `admin_required` | `COMPLEX` | `xhy_fdd_printer` | [✨ LLM](docs/b51c8c44bdb27b8c.md) |
| `POST` | `/admin/fddPrint/bindPrinter` | 绑定打印机 | `admin_required` | `COMPLEX` | `xhy_fdd_printer` | [✨ LLM](docs/ca7cbbda022d2166.md) |
| `GET` | `/admin/fddPrint/getHasBind` | 获取是否绑定 | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/09559c2fbd85960f.md) |
| `POST` | `/admin/fddPrint/printImage` | 打印图片 | `admin_required` | `COMPLEX` | `xhy_fdd_printer` | [✨ LLM](docs/3d060e43043cf52b.md) |

## FormServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/form/fillAutoCalFieldAns` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/c77bd653292c83c4.md) |
| `POST` | `/server/form/deleteAnswerByRecordId` | 根据recordId删除表单答案 | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/6d16de7dae360536.md) |
| `GET` | `/server/form/getGlobalFormPool` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/2a4c487c6135192a.md) |
| `POST` | `/server/form/updateFieldMapping` |  | `public_ignore_path` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/1411742da39a88ec.md) |
| `GET` | `/server/form/getStatFields` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/31d5cd00f8bdeb26.md) |
| `POST` | `/server/form/fieldStat` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/67a4ed14090cabf1.md) |
| `POST` | `/server/form/copyFormAnswer` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/18f4720755885a78.md) |
| `POST` | `/server/form/copyFormAnswerWithoutNodePages` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/c1adee444a6794d3.md) |
| `POST` | `/server/form/getApplyDocByForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/5fd00b8dbab87d62.md) |
| `GET` | `/server/form/getDocTemplate` |  | `public_ignore_path` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/639282fafc68b74b.md) |
| `GET` | `/server/form/findAllQuestions` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/f28220b23e093348.md) |
| `POST` | `/server/form/getFieldListByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/0ef053c5df793db6.md) |
| `POST` | `/server/form/saveAnswers` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/604157f67e125022.md) |
| `POST` | `/server/form/saveSimpleAnswers` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a38c5188363bf580.md) |
| `GET` | `/server/form/findByRecordId` |  | `public_ignore_path` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9c45faf79acd9f8b.md) |
| `POST` | `/server/form/findByRecordIds` |  | `public_ignore_path` | `COMPLEX` | `xhy_apply_field`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/1ea846e324ef51f2.md) |
| `POST` | `/server/form/formExportData` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/5501a8e9a6d99f36.md) |
| `POST` | `/server/form/initDeclareForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/2cea5f4d209f2bd1.md) |
| `POST` | `/server/form/updateDocTemplate` |  | `public_ignore_path` | `COMPLEX` | `xhy_form` | [✨ LLM](docs/042f35083d2eb45e.md) |
| `POST` | `/server/form/copyDecForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/17b3ec1b41097f57.md) |
| `POST` | `/server/form/remapPageScoreCategory` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/066577ab49c9e000.md) |
| `GET` | `/server/form/getPageList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/3cd2cb1a4b743e17.md) |
| `GET` | `/server/form/findFieldByProperty` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/8c21be288b919837.md) |
| `POST` | `/server/form/updateSingleFieldAns` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/c4d37418cbe6982b.md) |
| `POST` | `/server/form/searchRecord` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/be442a4fd09b5565.md) |
| `POST` | `/server/form/getFieldAnswers` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/24054c2175335765.md) |
| `POST` | `/server/form/getMergedSubFormFieldAnswers` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/28bacecd4d54c69a.md) |
| `POST` | `/server/form/createForm` |  | `public_ignore_path` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/bd38a2875ea9ddca.md) |
| `POST` | `/server/form/createFormByBo` |  | `public_ignore_path` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/5aa1f44fe4ef6798.md) |
| `POST` | `/server/form/createPageByBo` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_page` | [✨ LLM](docs/0040e0fa660fb132.md) |
| `POST` | `/server/form/upsertFieldByBo` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/5c4f21953fc9a497.md) |
| `POST` | `/server/form/addScoreForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_page` | [✨ LLM](docs/07aee5a9af1805b6.md) |
| `GET` | `/server/form/getFields` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/b9b7445f4355c731.md) |
| `POST` | `/server/form/checkKeyWord` |  | `public_ignore_path` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/9ee84b31925e8475.md) |
| `GET` | `/server/form/getConditions` |  | `public_ignore_path` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/0bcd7d9e2a4ebafd.md) |
| `GET` | `/server/form/getListColumns` | 获取列表的列配置 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/08542bbdf0c1c9cc.md) |
| `GET` | `/server/form/findFieldByBzType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/77d61cf67e2bba0b.md) |
| `GET` | `/server/form/getPageById` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/f46fe58a9395a831.md) |
| `POST` | `/server/form/getPageByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/5f4eeab5677abad6.md) |
| `GET` | `/server/form/copyPage` | 复制表单页 | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/e85155a38a20ad7b.md) |
| `GET` | `/server/form/setPageSplitByType` | 开启表单页按类型分页标识 | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/0ac9cf7b977769e1.md) |
| `POST` | `/server/form/addPage` | 新增一页的tab配置 | `public_ignore_path` | `COMPLEX` | `xhy_form_page` | [✨ LLM](docs/91bc9f7dc2974234.md) |
| `POST` | `/server/form/deletePage` | 删除一页的tab配置 | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/b73380429c1fe243.md) |
| `POST` | `/server/form/updatePage` | 修改每页的tab配置 | `public_ignore_path` | `BRANCHED` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/2d5770b6de4e831e.md) |

## MemberServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/member/findNeedSyncEs` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_config` ... | [✨ LLM](docs/05f44df7d6a291fd.md) |
| `GET` | `/server/member/getMemberFields` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` | [✨ LLM](docs/a7e353f1c654a8bf.md) |
| `GET` | `/server/member/getOfferById` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member_offer`, `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/b2e148003e795951.md) |
| `POST` | `/server/member/updateEsSync` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member` | [✨ LLM](docs/b4099836b4099860.md) |
| `GET` | `/server/member/getMemberInfoWithStaff` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user` | [✨ LLM](docs/0581ac3ed8f90590.md) |
| `GET` | `/server/member/findByMemberId` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ca7f42d288a691ba.md) |
| `GET` | `/server/member/getMemberGuideRoleList` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `zp_job`, `zp_member_guide` ... | [✨ LLM](docs/51fffccdcda04cda.md) |
| `GET` | `/server/member/getCompanyInfo` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/04f48393d5e90834.md) |
| `GET` | `/server/member/checkMobileIsMember` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/4d9124ffa59fd2ff.md) |
| `GET` | `/server/member/checkUserIdIsMember` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/10c528889bc2f377.md) |
| `GET` | `/server/member/checkUserIdIsCompanyMember` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_user` | [✨ LLM](docs/8813a60c071a9e45.md) |
| `GET` | `/server/member/checkCompanyIsMember` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member` | [✨ LLM](docs/4233c8d71a0fab30.md) |
| `GET` | `/server/member/checkUserInMembers` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/f69e111423101a28.md) |
| `GET` | `/server/member/getMemberGuideJobList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/79f64dbc0849085f.md) |
| `GET` | `/server/member/jobList` |  | `public_ignore_path` | `BRANCHED` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/b4b1442a02a5ba69.md) |
| `GET` | `/server/member/selectListByJobId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user`, `zp_member_guide` | [✨ LLM](docs/0a3ce28a4c365f01.md) |
| `GET` | `/server/member/getMemberGuide` |  | `public_ignore_path` | `COMPLEX` | `xhy_user`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/60101076c3a19677.md) |

## MessageServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/message/pushSubscribeTemplate` |  | `public_ignore_path` | `COMPLEX` | `xhy_user`, `xhy_user_message`, `zp_chamber` ... | [✨ LLM](docs/0a8091cef53aa4d7.md) |
| `POST` | `/server/message/pushSubscribeTemplateBatch` |  | `public_ignore_path` | `COMPLEX` | `xhy_user`, `xhy_user_message`, `zp_chamber` ... | [✨ LLM](docs/fe4ba2cceffdd6a7.md) |

## MinaActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/activity/list` | 活动列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/478c4cfdc12c175b.md) |
| `GET` | `/minaAdmin/activity/agenda_list` |  | `admin_required` | `SIMPLE_CRUD` | `zp_activity_agenda` | [✨ LLM](docs/bd1635c982163778.md) |
| `GET` | `/minaAdmin/activity/{id}/detailV3` | 活动详情（双轨 VO） | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_point_relation` ... | [✨ LLM](docs/27b3660ac6aaf796.md) |
| `POST` | `/minaAdmin/activity/{id}/delete` | 删除活动 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/0c9cb097dd59dce1.md) |
| `POST` | `/minaAdmin/activity/{id}/publish` | 发布 | `admin_required` | `COMPLEX` | `xhy_activity` | [✨ LLM](docs/2f323b2dcc373145.md) |
| `POST` | `/minaAdmin/activity/{id}/notPublish` | 取消发布 | `admin_required` | `COMPLEX` | `xhy_activity` | [✨ LLM](docs/45c24e646a086cc3.md) |
| `POST` | `/minaAdmin/activity/{id}/cancel` | 取消活动 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/d4b235ece53caa2d.md) |
| `POST` | `/minaAdmin/activity/{id}/notCancel` | 恢复活动 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/62ada72b87fe4b4c.md) |
| `POST` | `/minaAdmin/activity/add` | 新建活动 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_activity_setting_template` ... | [✨ LLM](docs/17c58160eb8dfdfd.md) |
| `POST` | `/minaAdmin/activity/update` | 编辑活动 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_continue_education` ... | [✨ LLM](docs/d96dc96fe0c7b3a4.md) |
| `GET` | `/minaAdmin/activity/categoryList` | 活动分类列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/3dd6ddcdd9186db1.md) |
| `POST` | `/minaAdmin/activity/liveImg/update` | 修改live现场背景图 | `admin_required` | `BRANCHED` | `xhy_activity` | [✨ LLM](docs/e50e2d1270343d82.md) |
| `GET` | `/minaAdmin/activity/getLiveImg` | 获取live现场背景图 | `admin_required` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/b8c3c9e643597f50.md) |

## MinaActivityUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/activity/user/list` | 参与人员列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/938a7fa3cda25cbc.md) |
| `POST` | `/minaAdmin/activity/user/updateCheckStatus` | 修改签到状态 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/071aa0f340119c4d.md) |
| `POST` | `/minaAdmin/activity/user/updateCheckTime` | 修改签到时间 | `admin_required` | `COMPLEX` | `xhy_check_record`, `xhy_sign_up_user` | [✨ LLM](docs/b8622e956fb1570d.md) |
| `POST` | `/minaAdmin/activity/user/signPic` | 修改签到图片 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_user` | [✨ LLM](docs/4534180964dea358.md) |
| `POST` | `/minaAdmin/activity/user/scanQrCodeCheck` | 小程序 console 扫码修改签到状态 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_form_field` ... | [✨ LLM](docs/b0a1f81462dd0a35.md) |
| `POST` | `/minaAdmin/activity/user/confirmLivePay` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_continue_education` ... | [✨ LLM](docs/622e60a28ff0d049.md) |
| `GET` | `/minaAdmin/activity/user/pass` |  | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/81af82011c7d48b9.md) |
| `GET` | `/minaAdmin/activity/user/number` | 活动人数 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/7cb84cd1a03d631d.md) |
| `GET` | `/minaAdmin/activity/user/checkList` | 签到人员列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/d7f85c3bda231925.md) |
| `POST` | `/minaAdmin/activity/user/update` | 编辑活动 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/79a6665cbfda4ace.md) |
| `POST` | `/minaAdmin/activity/user/delete` | 删除活动 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/4ab8802b174fba30.md) |
| `GET` | `/minaAdmin/activity/user/report` | 活动报告 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/217122f8a498b5d9.md) |

## MinaAdminExceptionLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/exception/log/save` | 记录异常日志 | `admin_required` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/3f5a23ebdc12c9cf.md) |

## MinaAdminFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/form/list` | 根据主体ID和主体类型查找表单题目 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/92f4be53be7199f7.md) |
| `GET` | `/minaAdmin/form/getJumpQuestions` |  | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/6b4a80375fbc1c51.md) |
| `GET` | `/minaAdmin/form/listWithPage` | 表单分页 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/000ce4b99baab8aa.md) |
| `GET` | `/minaAdmin/form/{recordId}/getAnswerByRecordId` | 根据recordId用户答案 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/4b77bb440406ad58.md) |
| `POST` | `/minaAdmin/form/save` | 新增或编辑题目 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/161a5bb9e2d2a3eb.md) |
| `GET` | `/minaAdmin/form/delete` | 删除题目 | `admin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/cc846603ebea6ead.md) |
| `POST` | `/minaAdmin/form/onShow` | 显示/隐藏 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/9c947ad03eb1d52b.md) |
| `POST` | `/minaAdmin/form/isRequired` | 必填/非必填 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/7f167fd253241893.md) |
| `POST` | `/minaAdmin/form/move` | 修改排序号 | `admin_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/c35c982050be4c00.md) |
| `POST` | `/minaAdmin/form/saveAnswers` | 保存答案 | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/1d282b103b6f7894.md) |
| `GET` | `/minaAdmin/form/getPageList` | 获取表单页面tab配置 | `admin_required` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/90842fb7570979cf.md) |
| `POST` | `/minaAdmin/form/addPage` | 新增一页的tab配置 | `admin_required` | `COMPLEX` | `xhy_form_page` | [✨ LLM](docs/75268b111e0529f6.md) |
| `POST` | `/minaAdmin/form/deletePage` | 删除一页的tab配置 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/d130605966e731bb.md) |
| `POST` | `/minaAdmin/form/updatePage` | 修改每页的tab配置 | `admin_required` | `BRANCHED` | `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/01791c7f5023bcae.md) |

## MinaAdminH5CacheController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/h5cache/getUrl` | 获取H5缓存URL | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/83788c63afabaf7e.md) |

## MinaAdminMemberApplyConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/user_apply_config/updateApplyConfig` | 编辑入会申请流程 | `admin_required` | `COMPLEX` | `xhy_global_config` | [✨ LLM](docs/c54bdb7f18bc8a5f.md) |
| `GET` | `/minaAdmin/user_apply_config/describe/template` | 获取入会申请前言模板 | `admin_required` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/c50ff2e8b3a45fed.md) |
| `GET` | `/minaAdmin/user_apply_config/getApplyDescribeDetail` | 获取入会申请前言/结语 | `admin_required` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/c0a61f2eb368e616.md) |
| `POST` | `/minaAdmin/user_apply_config/addApplyDescribe` | 保存入会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/78402e4ce5cb7c54.md) |
| `POST` | `/minaAdmin/user_apply_config/updateApplyDescribe` | 编辑入会申请前言/结语 | `admin_required` | `BRANCHED` | `zp_apply_describe` | [✨ LLM](docs/434708d683728524.md) |
| `GET` | `/minaAdmin/user_apply_config/getAnswerDetail` | 获取用户申请的表单答卷 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/e55d530a5bbc15d7.md) |
| `POST` | `/minaAdmin/user_apply_config/refuse` | 入会/入驻审核拒绝 | `admin_required` | `COMPLEX` | `xhy_member_apply`, `zp_pay_notify` | [✨ LLM](docs/3c7ba66223bcc836.md) |
| `POST` | `/minaAdmin/user_apply_config/ignore` | 入会/入驻审核忽略 | `admin_required` | `BRANCHED` | `xhy_member_apply` | [✨ LLM](docs/84dbe164886d89ad.md) |
| `GET` | `/minaAdmin/user_apply_config/exportApplyInfoToWord` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/d72a63cc8b836128.md) |
| `GET` | `/minaAdmin/user_apply_config/applyTypes` | 获取入会申请类型列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/2e84f7c2a4b6f109.md) |
| `POST` | `/minaAdmin/user_apply_config/addApplyType` | 增加入会申请类型 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/b2ba5d0e1ada12b6.md) |
| `POST` | `/minaAdmin/user_apply_config/updateApplyType` | 修改入会申请类型 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_member_apply`, `xhy_member_apply_type` | [✨ LLM](docs/814edb755cc9de36.md) |
| `POST` | `/minaAdmin/user_apply_config/updateApplyEnable` | 修改入会申请类型 | `admin_required` | `COMPLEX` | `xhy_global_config`, `xhy_member_apply_type` | [✨ LLM](docs/bb19653b7b47fa29.md) |

## MinaAdminMemberApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/apply_user/list` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/48c354eee2fc436c.md) |
| `GET` | `/minaAdmin/apply_user/export` |  | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/e19361f6ddd1d66f.md) |
| `POST` | `/minaAdmin/apply_user/updateMemberApplyFieldAnswer` | 编辑入会申请业务字段答案 | `admin_required` | `COMPLEX` | `<unknown>`, `xhy_actor_type`, `xhy_actor_type_ref` ... | [✨ LLM](docs/e1e8c5fbac4dae7d.md) |
| `POST` | `/minaAdmin/apply_user/audit` | 入会/入驻审核通过 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/8a7eab6bfd9d2d06.md) |
| `GET` | `/minaAdmin/apply_user/{id}/closeApply` | 根据用户入会申请表记录的 id 修改审核状态为已关闭 | `admin_required` | `BRANCHED` | `xhy_member_apply` | [✨ LLM](docs/0a9c79177d85a1a1.md) |
| `POST` | `/minaAdmin/apply_user/updateShareUser` | 修改渠道来源 | `admin_required` | `SIMPLE_CRUD` | `xhy_member_apply` | [✨ LLM](docs/f23c86912b647c23.md) |
| `POST` | `/minaAdmin/apply_user/payByAdmin` | 秘书处代支付 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/f9ae52b3ce9f6aef.md) |

## MinaAdminProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/process/exportProcessLog2Doc` | 导出流程审批日志 | `admin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/417298f2859c621c.md) |
| `GET` | `/minaAdmin/process/getMyTodoNew` | 我的待办列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/6c8aeabcea4988e4.md) |
| `GET` | `/minaAdmin/process/getMyDeal` | 我处理过的 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/9bc209f753b3441a.md) |
| `GET` | `/minaAdmin/process/getMyCc` | 抄送给我的 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/fd75678a5da9e228.md) |
| `POST` | `/minaAdmin/process/rollback` | 流程回退 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/67de37e1ce240ab1.md) |
| `GET` | `/minaAdmin/process/template/list` | 流程模版列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_template` | [✨ LLM](docs/b8a982fdd5dc7009.md) |
| `GET` | `/minaAdmin/process/getNodesByTemplateId` | 流程模版节点 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/f3cd3716b7130b64.md) |
| `GET` | `/minaAdmin/process/getMemberApplyNodes` | 入会申请流程节点 | `admin_required` | `COMPLEX` | `xhy_global_process_config`, `xhy_process_node` | [✨ LLM](docs/69ba8de09ee1d2ac.md) |
| `POST` | `/minaAdmin/process/addOrUpdateProcessTemplate` | 创建流程模板 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template` | [✨ LLM](docs/83296650e0f42c8e.md) |
| `POST` | `/minaAdmin/process/delProcessTemplate` | 删除流程模板 | `admin_required` | `BRANCHED` | `xhy_process_template` | [✨ LLM](docs/81559729bfaa3ea4.md) |
| `GET` | `/minaAdmin/process/userGroupList` | 用户组列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/cc902050b69c90a7.md) |
| `GET` | `/minaAdmin/process/groupUsers` | 流程用户列表 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_secretariat_dept` ... | [✨ LLM](docs/5c680281bb9c0479.md) |
| `GET` | `/minaAdmin/process/groupCompanyList` | 流程单位列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_group` | [✨ LLM](docs/93f0372a7aca14b8.md) |
| `GET` | `/minaAdmin/process/groupDetail` | 流程组详情 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/6b0c74dbe04ad691.md) |
| `GET` | `/minaAdmin/process/searchUser` | 搜索用户 | `admin_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/e79a41d0bf58fe26.md) |
| `GET` | `/minaAdmin/process/searchProcessLogs` | 查询审批记录 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/7b4c4ee9c2963554.md) |
| `GET` | `/minaAdmin/process/getProcessNodes` | 获取流程节点 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/53100cd3d70e0e6e.md) |
| `POST` | `/minaAdmin/process/delGroup` | 删除流程用户组 | `admin_required` | `BRANCHED` | `xhy_process_group` | [✨ LLM](docs/940cf712acf2da5f.md) |
| `POST` | `/minaAdmin/process/saveGroupUser` | 保存组员信息 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/50a95d8877b813a0.md) |
| `POST` | `/minaAdmin/process/audit` | 流程审批 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/53d8f785e20c41e6.md) |
| `POST` | `/minaAdmin/process/batchAudit` | 批量审批 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/cedc2551051f090f.md) |
| `POST` | `/minaAdmin/process/batchFinish` | 秘书处批量结束流程 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/eb21e8237cef0d39.md) |
| `POST` | `/minaAdmin/process/finish` | 秘书处结束流程 | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/dd5bc361777f0b9f.md) |
| `POST` | `/minaAdmin/process/createForm` | 创建流程表单 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` | [✨ LLM](docs/f217dd7418a52966.md) |
| `POST` | `/minaAdmin/process/updateForm` | 编辑流程表单 | `admin_required` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/c7db79cef9a85371.md) |
| `POST` | `/minaAdmin/process/deleteForm` | 编辑流程表单 | `admin_required` | `BRANCHED` | `xhy_form` | [✨ LLM](docs/113db10851e5333c.md) |
| `POST` | `/minaAdmin/process/formList` | 流程表单列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_form` | [✨ LLM](docs/3500b37fc5f65eba.md) |
| `POST` | `/minaAdmin/process/addProcessNode` | 创建流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/71111a7603159d5d.md) |
| `POST` | `/minaAdmin/process/updateProcessNode` | 编辑流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/0e8ec6d612e645b5.md) |
| `POST` | `/minaAdmin/process/updateProcessCc` | 编辑流程抄送人 | `admin_required` | `SIMPLE_CRUD` | `xhy_process_template` | [✨ LLM](docs/fe043609a227c273.md) |
| `POST` | `/minaAdmin/process/changeNodeSort` | 交换节点顺序 | `admin_required` | `BRANCHED` | `xhy_process_node` | [✨ LLM](docs/d534f7477fb1eb37.md) |
| `POST` | `/minaAdmin/process/deleteProcessNode` | 删除流程节点 | `admin_required` | `COMPLEX` | `xhy_process_node` | [✨ LLM](docs/8bad04b542b38b41.md) |
| `GET` | `/minaAdmin/process/templateDetail` | 流程模板详情 | `admin_required` | `BRANCHED` | `xhy_process_template` | [✨ LLM](docs/5da7827a099fd16a.md) |
| `GET` | `/minaAdmin/process/getLogById` | 获取单条日志详情 | `admin_required` | `BRANCHED` | `xhy_process`, `xhy_process_log` | [✨ LLM](docs/ab3dc29e8e93eac5.md) |
| `GET` | `/minaAdmin/process/getProcessNodeUsers` | 查询指定流程节点的审核用户 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/6d8355626298c436.md) |
| `GET` | `/minaAdmin/process/exportProcessNodeLogs` | 导出某个节点的审批记录 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_export_task`, `xhy_process_log` ... | [✨ LLM](docs/27367649448cfde6.md) |
| `GET` | `/minaAdmin/process/getFirstNode` | 获取开始节点之后的第一个节点 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_process_node` | [✨ LLM](docs/aebaa96a43129da9.md) |

## MinaAdminSignUpController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/signUp/feeList` | 报名费用列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_fee_type`, `xhy_sign_up_fee` | [✨ LLM](docs/898083b3c846a210.md) |
| `POST` | `/minaAdmin/signUp/createFee` | 创建报名费用 | `admin_required` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info` | [✨ LLM](docs/55349f57377a44d6.md) |
| `POST` | `/minaAdmin/signUp/updateFee` | 编辑报名费用 | `admin_required` | `BRANCHED` | `xhy_sign_up_fee`, `xhy_sign_up_info` | [✨ LLM](docs/c44efd493fde2575.md) |
| `GET` | `/minaAdmin/signUp/lastSignInfos` | 最近的十条报名事项 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_info` | [✨ LLM](docs/5a37649c70f81e54.md) |
| `GET` | `/minaAdmin/signUp/signInfoList` | 报名事项列表，用于搜索选定 | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_info` | [✨ LLM](docs/83eed7815d9388e0.md) |
| `GET` | `/minaAdmin/signUp/signInfo` | 报名配置详情 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/c01d551e92323471.md) |
| `GET` | `/minaAdmin/signUp/requestList` | 报名审核列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/4467ae44c8afd732.md) |
| `GET` | `/minaAdmin/signUp/exportRequestList` | 导出报名审核列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_request_fee`, `xhy_sign_up_fee` ... | [✨ LLM](docs/a153cec4f0fc5bb5.md) |
| `GET` | `/minaAdmin/signUp/exportSignUpUser` | 导出报名人员列表 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_fee_type` ... | [✨ LLM](docs/c040cc56d9a44e51.md) |
| `POST` | `/minaAdmin/signUp/auditRequest` | 报名请求审核 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_company_business`, `xhy_continue_education` ... | [✨ LLM](docs/46c36d22cc6ea543.md) |
| `POST` | `/minaAdmin/signUp/cancelRequest` | 取消报名 | `admin_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/b101ec2265ca5d51.md) |
| `GET` | `/minaAdmin/signUp/signUpDetail` | 报名请求详情 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/5657aef126f2815f.md) |
| `POST` | `/minaAdmin/signUp/deleteSignRequest` | 删除报名请求 | `admin_required` | `COMPLEX` | `xhy_sign_up_request`, `xhy_sign_up_user` | [✨ LLM](docs/03846631f6959f52.md) |
| `POST` | `/minaAdmin/signUp/signUpByAdmin` | 代报名 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/abe25717cacc2d91.md) |
| `GET` | `/minaAdmin/signUp/getGroupByIdCard` | 根据身份证获取赛事组别 | `admin_required` | `BRANCHED` | `xhy_activity`, `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/64aff18f5592c06a.md) |
| `POST` | `/minaAdmin/signUp/toPassCardShow` | 添加/隐藏报名字段到通行证 | `admin_required` | `BRANCHED` | `xhy_sign_up_card_show` | [✨ LLM](docs/8ae227a4e78fb29a.md) |
| `GET` | `/minaAdmin/signUp/passCardShowIds` | 获取通行证展示的报名字段id | `admin_required` | `SIMPLE_CRUD` | `xhy_sign_up_card_show` | [✨ LLM](docs/34e25a2e72ab6960.md) |
| `POST` | `/minaAdmin/signUp/givenTicket` | 赠送企业码 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/c9b24c80812923ff.md) |
| `POST` | `/minaAdmin/signUp/batchGivenTicket` | 批量赠送企业码 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_sign_request_fee` ... | [✨ LLM](docs/5bf2f2ea7f81f563.md) |
| `GET` | `/minaAdmin/signUp/givenList` | 企业码列表 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_sign_request_fee`, `xhy_sign_up_code` ... | [✨ LLM](docs/c500820d440f8c6a.md) |
| `GET` | `/minaAdmin/signUp/getSignUsersByCompanyName` | 查询报名事项中同单位人员 | `admin_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `xhy_user` | [✨ LLM](docs/6fd1e398c558b80f.md) |

## MinaAlbumController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/album/list` | 相册列表 | `admin_required` | `COMPLEX` | `xhy_classification`, `zp_album` | [✨ LLM](docs/734335e3fc1edf86.md) |
| `GET` | `/minaAdmin/album/{id}/detail` | 相册详情 | `admin_required` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/6b3b8e60ea1a07fd.md) |
| `POST` | `/minaAdmin/album/{id}/delete` | 删除相册 | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/2c0860a20768daaf.md) |
| `POST` | `/minaAdmin/album/publish` | 发布相册 | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/599cc80f60d1f479.md) |
| `GET` | `/minaAdmin/album/all` | 相册素材 | `admin_required` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/869047e23037493d.md) |
| `POST` | `/minaAdmin/album/addV2` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/523578e8a3d6afc3.md) |
| `POST` | `/minaAdmin/album/updateV2` |  | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/458061e79435a068.md) |
| `GET` | `/minaAdmin/album/getAlbumTypeList` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/5fac112eef9a0a28.md) |

## MinaAlbumPhotoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/albumPhoto/list` | 相册图片列表 | `admin_required` | `SIMPLE_CRUD` | `zp_album_photo` | [✨ LLM](docs/0f6aa93c6ad5c666.md) |
| `GET` | `/minaAdmin/albumPhoto/{id}/detail` | 相册图片详情 | `admin_required` | `SIMPLE_CRUD` | `zp_album_photo` | [✨ LLM](docs/ad7c8c9d4eec37ee.md) |
| `POST` | `/minaAdmin/albumPhoto/{id}/delete` | 删除相册图片 | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/c70e5589007951a1.md) |
| `POST` | `/minaAdmin/albumPhoto/update` | 编辑相册图片 | `admin_required` | `BRANCHED` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/6dd082014f550aa2.md) |
| `POST` | `/minaAdmin/albumPhoto/add` | 添加相册图片 | `admin_required` | `COMPLEX` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/0b53478b71daed07.md) |

## MinaApplyAnswerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/applyAnswer/getAnswerDetail` | 获取个人的答案详情 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/ff58d82ea94978a3.md) |

## MinaCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/cert/auditList` | 证书审核列表 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_member_cert_change`, `xhy_process` ... | [✨ LLM](docs/b9f5cde6da1a7a3b.md) |
| `POST` | `/minaAdmin/cert/certAudit` | 审核证书 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/2ec1c57ef2952ea1.md) |
| `GET` | `/minaAdmin/cert/auditDetail` | 证书审核详情 | `admin_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_cert_change_result`, `xhy_form_field` ... | [✨ LLM](docs/98475d8a6d205d82.md) |

## MinaChamberBranchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/chamberBranch/list` | 获取分会列表 | `admin_required` | `SIMPLE_CRUD` | `xhy_classification`, `zp_chamber_branch` | [✨ LLM](docs/a5b365127a8c1ea7.md) |
| `GET` | `/minaAdmin/chamberBranch/detail` | 分支机构详情 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/f85b1080b2a32cbb.md) |

## MinaChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/chamber/detail/{id}` | 商会详情 | `admin_required` | `BRANCHED` | `xhy_global_config`, `xhy_mina_style_config`, `zp_chamber` | [✨ LLM](docs/f2d22cee14208dc8.md) |
| `GET` | `/minaAdmin/chamber/chamberSetting` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_global_config`, `xhy_mina_style_config`, `xhy_phone_list_config` | [✨ LLM](docs/5ebd20f744e8dd00.md) |

## MinaChamberResourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/chamberResource/list` | 求助列表 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_resource_demand` | [✨ LLM](docs/2e9ffdc39a449d4e.md) |
| `GET` | `/minaAdmin/chamberResource/detail` | 求助详情 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_resource_demand`, `zp_chamber_resource_supply` | [✨ LLM](docs/6c3f43eabe366269.md) |
| `POST` | `/minaAdmin/chamberResource/createDemand` | 创建求助 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_resource_demand` | [✨ LLM](docs/55cd5f75e5c5471b.md) |
| `POST` | `/minaAdmin/chamberResource/updateDemand` | 编辑求助 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_resource_demand` | [✨ LLM](docs/06002576e728057b.md) |
| `POST` | `/minaAdmin/chamberResource/supplyHelp` | 我来帮助 | `admin_required` | `BRANCHED` | `zp_chamber`, `zp_chamber_resource_supply` | [✨ LLM](docs/a6b2ea59854c4921.md) |
| `GET` | `/minaAdmin/chamberResource/supplyList` | 帮助列表 | `admin_required` | `SIMPLE_CRUD` | `zp_chamber_resource_supply` | [✨ LLM](docs/cd747aaf748407d6.md) |
| `POST` | `/minaAdmin/chamberResource/closeDemand` | 关闭求助 | `admin_required` | `BRANCHED` | `zp_chamber_resource_demand` | [✨ LLM](docs/40a49b02bcdbbbb2.md) |
| `POST` | `/minaAdmin/chamberResource/acceptHelp` | 接受帮助 | `admin_required` | `COMPLEX` | `zp_chamber_resource_demand`, `zp_chamber_resource_supply` | [✨ LLM](docs/0f2b881ceac73ee0.md) |

## MinaCommentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/comment/onShow` |  | `admin_required` | `BRANCHED` | `zp_comment` | [✨ LLM](docs/3a7dbdfad181dccd.md) |
| `POST` | `/minaAdmin/comment/delete` |  | `admin_required` | `COMPLEX` | `zp_comment` | [✨ LLM](docs/ef1a43a4c51e26a0.md) |
| `GET` | `/minaAdmin/comment/auditList` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/8a24f0e4f43210e4.md) |
| `GET` | `/minaAdmin/comment/commentDetail` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/772ef628dfd9bebc.md) |

## MinaHomeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/home/remind` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_audit_record`, `xhy_global_config` ... | [✨ LLM](docs/eecf60628c1c5357.md) |
| `POST` | `/minaAdmin/home/process_user_birthday` |  | `admin_required` | `BRANCHED` | `zp_user_birthday` | [✨ LLM](docs/d010fe5e0ec0dfdb.md) |
| `GET` | `/minaAdmin/home/birthday_user_list` |  | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/20e5a54571194f02.md) |

## MinaHomeIconControlller

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/homeIcon/list` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/ab3f28cf58ce1676.md) |
| `POST` | `/minaAdmin/homeIcon/submit` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/29711ae8a979d84e.md) |
| `POST` | `/minaAdmin/homeIcon/move` |  | `admin_required` | `COMPLEX` | `xhy_home_icon` | [✨ LLM](docs/ef807dc4b77f5c24.md) |

## MinaJobController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/job/list` | 职务列表 | `admin_required` | `BRANCHED` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/83755b1fbd75c284.md) |

## MinaLoginController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/checkMobile` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_user`, `zp_chamber` | [✨ LLM](docs/d08c844ee5e3c86f.md) |
| `POST` | `/minaAdmin/loginByVerifyCode` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/25436d5fb6c2a7e6.md) |
| `POST` | `/minaAdmin/provider/login` |  | `public_ignore_path` | `TRIVIAL` | - | [✨ LLM](docs/14c90301e4b7a2bf.md) |
| `GET` | `/minaAdmin/wx/login` |  | `public_ignore_path` | `BRANCHED` | - | [✨ LLM](docs/1d3a46ad5c8676e5.md) |
| `GET` | `/minaAdmin/ticket/login` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/849162635c26e836.md) |
| `POST` | `/minaAdmin/switchIdentity` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/3539564f39c66aff.md) |

## MinaMemberServiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/member/service/type/list` | 服务类型列表 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/434c5589b3a790c8.md) |
| `GET` | `/minaAdmin/member/service/list` | 服务列表 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `zp_member_service` ... | [✨ LLM](docs/fc28d5748446329d.md) |
| `GET` | `/minaAdmin/member/service/detail` |  | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/008c44f1d90f7aac.md) |
| `POST` | `/minaAdmin/member/service/create` | 创建服务 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_static_form_field` ... | [✨ LLM](docs/a13f8524c16aa185.md) |
| `POST` | `/minaAdmin/member/service/update` | 编辑服务 | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_static_form_field` ... | [✨ LLM](docs/ba10921d2b824f5b.md) |
| `POST` | `/minaAdmin/member/service/online` | 服务上下线 | `admin_required` | `BRANCHED` | `zp_member_service` | [✨ LLM](docs/bc7f8a454f1132ab.md) |
| `POST` | `/minaAdmin/member/service/delete` | 服务删除 | `admin_required` | `COMPLEX` | `zp_member_service` | [✨ LLM](docs/29d5c542f6977b30.md) |
| `POST` | `/minaAdmin/member/service/move` | 服务移动排序 | `admin_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `zp_member_service` ... | [✨ LLM](docs/d7e5b8311818a573.md) |
| `POST` | `/minaAdmin/member/service/type/delete` | 删除服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/aeaf4b1ca4fd1d50.md) |
| `POST` | `/minaAdmin/member/service/type/create` | 增加服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/24f55f37a7b420e9.md) |
| `POST` | `/minaAdmin/member/service/type/update` | 增加服务类型 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/ccb65fd2d8e8512c.md) |
| `GET` | `/minaAdmin/member/service/type/detail` | 服务类型详情，用于还原设置 | `admin_required` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/b633d7fac7413b42.md) |
| `GET` | `/minaAdmin/member/service/consultList` | 会员咨询列表 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/14c6d1e1e082839b.md) |
| `GET` | `/minaAdmin/member/service/consultDetail` | 会员咨询详情 | `admin_required` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/eb292fb7aefef873.md) |
| `POST` | `/minaAdmin/member/service/reply` | 回复 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_process_group_user` ... | [✨ LLM](docs/cac2d863e945f0c9.md) |

## MinaRoleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/role/list` | 角色列表 | `admin_required` | `BRANCHED` | `zp_role` | [✨ LLM](docs/c0071b9b5314ee42.md) |
| `POST` | `/minaAdmin/role/create` | 创建自定义角色 | `admin_required` | `SIMPLE_CRUD` | `zp_role` | [✨ LLM](docs/6906a74fd74ee26e.md) |
| `GET` | `/minaAdmin/role/getMaxSort` |  | `admin_required` | `SIMPLE_CRUD` | `zp_role` | [✨ LLM](docs/97947420a195ab8f.md) |
| `POST` | `/minaAdmin/role/delete` | 删除角色，已绑定职务的角色无法删除 | `admin_required` | `SIMPLE_CRUD` | `zp_role` | [✨ LLM](docs/f866fe2fb764b0be.md) |
| `POST` | `/minaAdmin/role/move` | 上下移角色 | `admin_required` | `SIMPLE_CRUD` | `zp_role` | [✨ LLM](docs/f248ec578fdcd9ce.md) |
| `GET` | `/minaAdmin/role/resourceList` | 获取资源列表 | `admin_required` | `SIMPLE_CRUD` | `zp_resource` | [✨ LLM](docs/077c415b9a05832a.md) |
| `GET` | `/minaAdmin/role/roleResources` |  | `admin_required` | `BRANCHED` | `zp_role`, `zp_role_resource` | [✨ LLM](docs/00d15d24a8d2229c.md) |
| `POST` | `/minaAdmin/role/roleResource/update` |  | `admin_required` | `SIMPLE_CRUD` | `zp_role_resource` | [✨ LLM](docs/aa1faeca7b474602.md) |
| `GET` | `/minaAdmin/role/getResourceSettings` | 获取资源权限设置 | `admin_required` | `SIMPLE_CRUD` | `zp_role_resource` | [✨ LLM](docs/664d2e05c77f5e88.md) |
| `POST` | `/minaAdmin/role/updateResourceSetting` | 修改资源权限设置 | `admin_required` | `SIMPLE_CRUD` | `zp_role_resource` | [✨ LLM](docs/1e30f1254ed7285c.md) |

## MinaSmsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/sms/getMpInfo` |  | `admin_required` | `SIMPLE_CRUD` | `zp_wx_mp_authorize` | [✨ LLM](docs/fd210180006c1d2e.md) |

## MinaSupplyDemandController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/minaAdmin/supplyDemand/list` | 供求列表 | `admin_required` | `COMPLEX` | `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/9dff5e26d8bc2cf0.md) |
| `GET` | `/minaAdmin/supplyDemand/detail/{id}` | 供求详情 | `admin_required` | `BRANCHED` | `xhy_classification`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/40c3f62c2f2bfc36.md) |
| `POST` | `/minaAdmin/supplyDemand/update` | 编辑供求 | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/49f2b3ecebb03ad3.md) |
| `POST` | `/minaAdmin/supplyDemand/create` | 创建供求 | `admin_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/113383abfdd43961.md) |
| `POST` | `/minaAdmin/supplyDemand/online` | 上下线 | `admin_required` | `BRANCHED` | `zp_supply_demand` | [✨ LLM](docs/21bd5799bf89a727.md) |
| `POST` | `/minaAdmin/supplyDemand/audit` | 审核 | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_global_score_config`, `xhy_member` ... | [✨ LLM](docs/d39850fdf4f9ebef.md) |
| `POST` | `/minaAdmin/supplyDemand/delete` | 删除 | `admin_required` | `COMPLEX` | `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/cdc3882e31babc95.md) |
| `GET` | `/minaAdmin/supplyDemand/getTagList` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/11b32297aad28ec2.md) |

## MinaUserApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/userApply/audit` | 入会/入驻审核通过 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/8472dab28e784c41.md) |
| `GET` | `/minaAdmin/userApply/list` | 申请列表 | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/1e9f67ad7e12b54e.md) |
| `GET` | `/minaAdmin/userApply/{id}/detail` | 申请详情 | `admin_required` | `TRIVIAL` | - | [✨ LLM](docs/f993a17da158f5d1.md) |

## MinaUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/minaAdmin/user/list` | 会员列表 | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/5d5eae2ddf8f884c.md) |
| `GET` | `/minaAdmin/user/searchMemberUser` | 根据姓名手机号搜索会员 | `admin_required` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user` | [✨ LLM](docs/f87a566906803631.md) |
| `POST` | `/minaAdmin/user/list_for_map` |  | `admin_required` | `COMPLEX` | `xhy_company`, `xhy_company_party`, `xhy_member` ... | [✨ LLM](docs/4e4a24b36b6daa9b.md) |
| `GET` | `/minaAdmin/user/loginLogs` |  | `admin_required` | `SIMPLE_CRUD` | `zp_login` | [✨ LLM](docs/2649afb4278f1007.md) |
| `GET` | `/minaAdmin/user/getMemberUserByIds` |  | `admin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ce38c7359d66c527.md) |

## MinaUserIndustryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `ANY` | `/minaAdmin/user/industry/list` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/8cb739989e69d01f.md) |

## MmsActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/activity/category_list` | 活动类别列表 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/c9e940bb6ecb0266.md) |
| `GET` | `/mms/activity/list_by_categorySn` | 活动列表（双轨 VO） | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_up_info` ... | [✨ LLM](docs/631550b4e0c2e905.md) |
| `GET` | `/mms/activity/{id}/detail` | 活动详情（双轨 VO） | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_point_relation` ... | [✨ LLM](docs/8b5a5f5a8125fa77.md) |
| `GET` | `/mms/activity/groupList` | 赛事分组列表 | `bearer_token_required` | `BRANCHED` | `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/fb00f5624430c47e.md) |
| `GET` | `/mms/activity/tagList` | 活动身份/赛事身份列表 type- 2活动身份 3赛事身份 | `bearer_token_required` | `BRANCHED` | `xhy_activity`, `zp_activity_tag` | [✨ LLM](docs/53bc1a8ff69b865f.md) |

## MmsActivityUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/activity_user/getDiscount` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/44f9c7b1431988c6.md) |
| `GET` | `/mms/activity_user/configsWithAgenda` |  | `bearer_token_required` | `BRANCHED` | `zp_activity_agenda` | [✨ LLM](docs/a8817c6f7a285d35.md) |
| `GET` | `/mms/activity_user/list_v2` |  | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/caa5f84f9691fe83.md) |
| `GET` | `/mms/activity_user/condition` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/8b6779b2b059e932.md) |
| `POST` | `/mms/activity_user/cancelRegistration_new` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/ca290e04e9f0897a.md) |
| `POST` | `/mms/activity_user/cancelRegistrationAll` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/9e4ad875ed885cf7.md) |
| `POST` | `/mms/activity_user/sign` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/048f36d74823139b.md) |
| `POST` | `/mms/activity_user/signOut` | 活动签退 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_point_relation` ... | [✨ LLM](docs/96a48958d756b5e6.md) |
| `POST` | `/mms/activity_user/draw` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_user` | [✨ LLM](docs/41aefae648cf17ae.md) |
| `GET` | `/mms/activity_user/pass` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/106265b2a67bc181.md) |
| `GET` | `/mms/activity_user/agentList` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/50b7a0c01e1ab91b.md) |
| `GET` | `/mms/activity_user/activityRegisters` |  | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/78e81913a27edef7.md) |
| `GET` | `/mms/activity_user/canUse` |  | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/42e8635c5b07ec01.md) |
| `GET` | `/mms/activity_user/getCompanyList` |  | `bearer_token_required` | `BRANCHED` | `xhy_company`, `xhy_member`, `zp_organization_job` | [✨ LLM](docs/191062e0427d8e17.md) |
| `GET` | `/mms/activity_user/getMemberIdByCompanyName` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member` | [✨ LLM](docs/6f2be919a682b01b.md) |
| `GET` | `/mms/activity_user/getIsMemberForActivity` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/21491fcead086169.md) |
| `GET` | `/mms/activity_user/myRegistration` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a3c4483740cfe11b.md) |
| `POST` | `/mms/activity_user/addIntendedUser` | 增加意向报名用户 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/95ed4f952e037676.md) |
| `GET` | `/mms/activity_user/jumpInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/d6e4d1a0c4231f77.md) |
| `GET` | `/mms/activity_user/getThirdAuthToken` |  | `bearer_token_required` | `COMPLEX` | `zp_open_account` | [✨ LLM](docs/5198433dbae98a55.md) |
| `GET` | `/mms/activity_user/searchSignUpUser` | 查询报名人员 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/b2abf1c58c78db17.md) |

## MmsApplyTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/apply/template/applyEnableTemplates` | 当前用户可发起的申请中心模板 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_apply_template` | [✨ LLM](docs/b4c119fd58d4efeb.md) |

## MmsArticleController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/viewRecords/add` |  | `bearer_token_required` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/d9d77f9ebd84ff55.md) |

## MmsCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/cert/getMcByUserId` | 我的证书 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/5492dee4d3e1bce5.md) |
| `GET` | `/mms/cert/certDetail` |  | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/f0fc2c638c28b8fb.md) |
| `GET` | `/mms/cert/list` | 获取用户可上传编辑的证书列表 | `bearer_token_required` | `COMPLEX` | `xhy_cert_audit`, `xhy_form`, `xhy_process_template` ... | [✨ LLM](docs/969aadb533c859b9.md) |
| `GET` | `/mms/cert/certFields` | 获取证书字段 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/0d7d426fdf98a6c5.md) |
| `POST` | `/mms/cert/updateMemberCert` | 修改会员证书 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/83c4ecfb256b03a7.md) |
| `GET` | `/mms/cert/judgeCertIsRedundant` |  | `bearer_token_required` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/3026d9f3345ebc2c.md) |
| `POST` | `/mms/cert/createMemberCert` | 添加会员证书 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM ⚠️截断](docs/ecb3b0d7f42ac34f.md) |
| `GET` | `/mms/cert/genCertQrCode` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/76c22b9b3097026c.md) |
| `GET` | `/mms/cert/permitList` | 证书许可列表，包含许可等级 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/2b9c07582b94519a.md) |
| `POST` | `/mms/cert/deleteMemberCert` | 删除会员证书 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/24db6ffd73fa2382.md) |
| `POST` | `/mms/cert/deleteMemberCerts` | 批量删除会员证书 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/e0e66d5290413101.md) |
| `POST` | `/mms/cert/importMemberCertPreview` |  | `bearer_token_required` | `TRIVIAL` | - | [✨ LLM](docs/a238d6e0c5242a2f.md) |
| `POST` | `/mms/cert/importExcelData` |  | `bearer_token_required` | `TRIVIAL` | - | [✨ LLM](docs/8a8d06bae350c5f6.md) |
| `GET` | `/mms/cert/getCertExcel` |  | `bearer_token_required` | `TRIVIAL` | - | [✨ LLM](docs/531d22b934d0340f.md) |
| `GET` | `/mms/cert/getCertDetailById` | 证书详情 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_cert_page` ... | [✨ LLM](docs/d097de3604674077.md) |
| `GET` | `/mms/cert/certList` | 证书模板列表 | `bearer_token_required` | `BRANCHED` | `zp_cert` | [✨ LLM](docs/b850580f2e578303.md) |
| `GET` | `/mms/cert/getEffectiveMemberCert` | 获取当前用户有效的证书 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_user`, `zp_cert` ... | [✨ LLM](docs/8b2f231005a0082b.md) |

## MmsChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/homeIcons` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/7f727938d7a560e5.md) |
| `GET` | `/mms/cdnDomain/getAvailableDomain` |  | `bearer_token_required` | `BRANCHED` | `zp_cdn_domain` | [✨ LLM](docs/bc083ae5823d918e.md) |
| `GET` | `/mms/homeIcon/list` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_home_icon` | [✨ LLM](docs/57f4eabfecddf8c7.md) |
| `POST` | `/mms/CosInfo/insertCosInfo` |  | `public_ignore_path` | `BRANCHED` | `zp_cos_info`, `zp_cos_video` | [✨ LLM](docs/be794e020dc3bef7.md) |
| `GET` | `/mms/getFileName` |  | `bearer_token_required` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/ce8388aa2f280b5a.md) |
| `POST` | `/mms/getFileNames` |  | `bearer_token_required` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/ecdb7005f94c3115.md) |
| `POST` | `/mms/chamber/saveCache` |  | `bearer_token_required` | `COMPLEX` | `xhy_cache` | [✨ LLM](docs/39cc97115f2fadf2.md) |
| `GET` | `/mms/chamber/searchCache` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/802f3417f6e9fb82.md) |
| `POST` | `/mms/removeCache` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/131709d6acab84bb.md) |
| `GET` | `/mms/chamber/chamberSetting` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/183b0fd8b5fa6726.md) |
| `GET` | `/mms/chamberConfig/formConfig` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/a6d51404d9561749.md) |
| `GET` | `/mms/getMmsRoute` |  | `bearer_token_required` | `COMPLEX` | `xhy_chamber_mms_route`, `xhy_route` | [✨ LLM](docs/f3740c48b2f455cb.md) |
| `GET` | `/mms/getLoginConfig` | 获取mms登录配置 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_config`, `zp_chamber` | [✨ LLM](docs/3218a73e866c26cc.md) |
| `GET` | `/mms/applyCode` | 获取入会小程序码，如果没有则生成 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/baec115b66c9badc.md) |
| `GET` | `/mms/processConfig` | 获取流程配置 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_global_process_config` | [✨ LLM](docs/78bf8e4f789256ad.md) |
| `GET` | `/mms/exportTaskList` | 导出任务列表 | `bearer_token_required` | `COMPLEX` | `xhy_export_task`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/9582e5e2efe07ea9.md) |

## MmsChangeApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/changeApply/changeJob` | 会员等级变更申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/53c6b148dd25e5b8.md) |
| `POST` | `/mms/changeApply/changeCompanyName` | 单位名称变更申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/9b496cc3b5fcdf65.md) |
| `POST` | `/mms/changeApply/changeDelegateUser` | 单位会员代表人变更申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/58c3a3d7f608a48a.md) |
| `POST` | `/mms/changeApply/changeContactUsers` | 单位会员联络人变更申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/43f886d9c6635868.md) |
| `GET` | `/mms/changeApply/getConfig` | 会员变更配置 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_change_apply_config` | [✨ LLM](docs/a468d9baaed1e3fe.md) |
| `GET` | `/mms/changeApply/detail` | 变更申请详情 | `bearer_token_required` | `COMPLEX` | `xhy_change_apply`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/0db505e10f62846f.md) |
| `GET` | `/mms/changeApply/myList` | 我的会员变更申请记录 | `bearer_token_required` | `COMPLEX` | `xhy_change_apply`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/f407b57b7bee0a31.md) |
| `POST` | `/mms/changeApply/cancel` | 取消变更申请（仅审核中、未支付时允许） | `bearer_token_required` | `COMPLEX` | `xhy_change_apply`, `xhy_process`, `zp_pay_notify` | [✨ LLM](docs/5f5d1c4aee60a463.md) |
| `GET` | `/mms/changeApply/getApplyDoc` | 下载会员等级变更申请表（会员信息+目标等级，复用入会申请表模板） | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/6d99e38d2ab70349.md) |
| `POST` | `/mms/changeApply/getDelegateApplyDoc` | 下载更换代表人申请表（已入库会员资料+本次填写的代表人） | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/e1c073e4a58afc79.md) |
| `POST` | `/mms/changeApply/getContactApplyDoc` | 下载更换联络人申请表（已入库会员资料+本次填写的联络人） | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/e0665cba8d844e61.md) |
| `GET` | `/mms/changeApply/payInfo` | 获取会员等级变更缴费节点信息（动态金额） | `bearer_token_required` | `COMPLEX` | `xhy_change_apply`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/8a5c7746d5558405.md) |

## MmsDataSourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/dataSource/getDataList` | 获取数据列表 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/e5df5b9e8376d861.md) |
| `GET` | `/mms/dataSource/getDataById` | 根据id获取数据名称 | `bearer_token_required` | `COMPLEX` | - | [✨ LLM](docs/1a72b3ea3ba1f1b8.md) |

## MmsExceptionLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/exception/log/save` | 记录异常日志 | `bearer_token_required` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/b0d06d8f134f18e5.md) |

## MmsExpertApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/expertApply/getApplyDescribeDetail` | 查找专家入会申请前言 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/8b4a77e33da82f5e.md) |
| `GET` | `/mms/expertApply/records` | 查找申请记录 | `bearer_token_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/666b833e2acc89eb.md) |
| `GET` | `/mms/expertApply/getExpertApplyAnswers` | 获取专家申请答案详情 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/f51edbb225cd257d.md) |
| `GET` | `/mms/expertApply/expertTags` | 专家分类 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/71fa0b886ae9c847.md) |
| `GET` | `/mms/expertApply/getApplyFields` | 专家字段重构后的 获取申请入库字段 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/ade2af51e26d10b6.md) |
| `GET` | `/mms/expertApply/applyTypes` | 申请可选的专家类型 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_expert_apply_type` | [✨ LLM](docs/53369d01649794b0.md) |
| `POST` | `/mms/expertApply/getApplyDoc` | 获取申请表扫描件 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_expert_apply_type` ... | [✨ LLM](docs/0c515c4546d460e9.md) |
| `POST` | `/mms/expertApply/commit` | 专家申请入库 提交申请 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/cf66d1162487072d.md) |
| `POST` | `/mms/expertApply/saveDraft` | 专家申请入库 保存草稿 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/28cde0c3f7cbe2ea.md) |
| `GET` | `/mms/expertApply/revokeApply` | 撤回专家申请 申请人和管理员可操作 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/c154b71f470c2471.md) |

## MmsExpertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/expert/expertFields` | 获取专家字段及其值 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/75765799a3a96e82.md) |
| `GET` | `/mms/expert/expertPageFields` | 获取专家字段及其值 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/d66cc6bb4f9873c1.md) |
| `GET` | `/mms/expert/detail` |  | `bearer_token_required` | `SIMPLE_CRUD` | `zp_expert_info` | [✨ LLM](docs/0468a3f420439781.md) |
| `POST` | `/mms/expert/updateSingleFieldAns` | 修改单个表单字段答案 | `bearer_token_required` | `COMPLEX` | `<unknown>`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/c6ef619e8da45eb2.md) |
| `GET` | `/mms/expert/guideList` |  | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/8af5e4cf54701398.md) |
| `GET` | `/mms/expert/guideDetail` |  | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/20df87cb8b7d30e8.md) |

## MmsFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/form/signTemplate` | 读取模板签署的承诺书模板 | `bearer_token_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/fddefeb53dd05c94.md) |
| `POST` | `/mms/form/signCompose` | 合成模板签署的承诺书 PDF | `bearer_token_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/eedbabe8c7fbe268.md) |
| `GET` | `/mms/form/list` | 根据主体ID和主体类型查找表单题目 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/25812cfac246bf53.md) |
| `GET` | `/mms/form/pageWithAnswer` | 表单带答案 | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/ed48f1d5e472aa25.md) |
| `GET` | `/mms/form/subFormAnswers` | 获取子表单答案 | `public_ignore_path` | `BRANCHED` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/4ca07aacc4c04fcf.md) |
| `GET` | `/mms/form/getJumpQuestions` |  | `bearer_token_required` | `BRANCHED` | `xhy_form_field` | [✨ LLM](docs/44f10a82208e2a78.md) |
| `GET` | `/mms/form/listWithPage` | 表单分页 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/552bc711f717f4e2.md) |
| `GET` | `/mms/form/getPageList` | 获取表单页面tab配置 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/e09756c542f3da77.md) |
| `GET` | `/mms/form/answerList` | 根据主体ID和主体类型查找某个用户答案 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/449a1933d9b3ca26.md) |
| `POST` | `/mms/form/{id}/deleteAnswer` | 根据id删除用户答案 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/4cffc68f94af9ccf.md) |
| `POST` | `/mms/form/exportWordByAnswer` | 根据答案导出word | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/84653a1bd6954bb2.md) |
| `GET` | `/mms/form/exportWord` | 导出单次提交答案word | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/a14b2222bfeb57a1.md) |
| `POST` | `/mms/form/deleteAnswerById` | 删除单份表单答案 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_form_answer` | [✨ LLM](docs/1f223fc18c32da82.md) |
| `POST` | `/mms/form/savePageAnswers` | 保存单份答案 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/6aa7dc3bcc1bb023.md) |
| `POST` | `/mms/form/reorderAnswers` | 重排多份表单答案顺序 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `zp_questionnaire` | [✨ LLM](docs/b878951eeccc4843.md) |
| `POST` | `/mms/form/previewStatFields` | 预览统计字段计算结果（不落库） | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/7dd7f68a64784f5a.md) |
| `POST` | `/mms/form/updateSingleFieldAns` | 修改单个表单字段答案 | `bearer_token_required` | `COMPLEX` | `<unknown>`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/cd881e15ae7ca548.md) |
| `GET` | `/mms/form/{recordId}/getAnswerByRecordId` | 根据recordId用户答案 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/927ca1b5b0012f0f.md) |
| `POST` | `/mms/form/saveAnswers` | 保存答案 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/b54221f882d78b2d.md) |
| `GET` | `/mms/form/bringFieldAnswers` | 带出登录人的用户信息 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/b8e1a09243c54157.md) |
| `GET` | `/mms/form/bringCompanyFieldAnswers` | 根据单位名称获取单位的表单信息 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/9633f2e489fbe4c2.md) |

## MmsInteractiveController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/interactive/add` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/162d220c1b3b51f4.md) |

## MmsListColumnConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/listColumnConfig/getListColumns` | 获取列表的列配置 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/65cfd9184f0d2698.md) |
| `POST` | `/mms/listColumnConfig/updateListColumns` | 修改列表的列配置 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/5df51394f81b75a7.md) |
| `POST` | `/mms/listColumnConfig/searchAbleFields` | 获取可搜索的字段 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_form_page`, `xhy_global_form_config` ... | [✨ LLM](docs/e53e79bbc2cab0c8.md) |

## MmsMemberDepartApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/memberDepartApply/submit` | 提交退会申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_template` ... | [✨ LLM](docs/effb75a7c1a24e73.md) |
| `GET` | `/mms/memberDepartApply/detail` | 退会申请详情 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/97161d5132d7fc77.md) |
| `GET` | `/mms/memberDepartApply/currentDetail` | 当前进行中的退会申请详情 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/d2275c967249f3d8.md) |
| `GET` | `/mms/memberDepartApply/formConfig` | 退会申请表单配置 | `bearer_token_required` | `BRANCHED` | `xhy_form`, `xhy_member_depart_apply_type` | [✨ LLM](docs/9720f57bf919b9b3.md) |
| `GET` | `/mms/memberDepartApply/exportWord` | 导出退会申请Word | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/6b7eb7cc5d1ce524.md) |

## MmsMemberOfferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/memberOffer/applyJobList` | 申请职务列表 | `bearer_token_required` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/b4206e86be5635c0.md) |

## MmsMemberSupplementController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/memberSupplement/pageFields` | 单位会员信息补录表单（单位/代表人/联络人，空表） | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/11798c02468e8c0b.md) |
| `POST` | `/mms/memberSupplement/commit` | 会员信息补录提交 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/20480a2e66fad2bd.md) |
| `POST` | `/mms/memberSupplement/getApplyDoc` | 下载会员信息补录申请表（已入库会员资料+页面正在填写的内容） | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/ee464c9209ec3f4c.md) |

## MmsNewsEventsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/news_events/addInteractive` |  | `bearer_token_required` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/cb40e3be223d6c5b.md) |

## MmsOaApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/oa/apply/list` | 上线的流程表单 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_admin`, `xhy_oa_template`, `xhy_user` | [✨ LLM](docs/ceda8011f6f4fdf0.md) |
| `GET` | `/mms/oa/apply/getLastApply` | 获取最后一次申请详情 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/a6d35a51342ee8be.md) |
| `GET` | `/mms/oa/apply/applyDetail` | 表单详情 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/34865fc1b54ace5a.md) |
| `POST` | `/mms/oa/apply/submit` | 表单提交 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/6217dbf12609f132.md) |
| `POST` | `/mms/oa/apply/reSubmit` | 表单重新提交 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/c653684175a6b2e9.md) |
| `POST` | `/mms/oa/apply/cancel` | 表单撤销 | `bearer_token_required` | `COMPLEX` | `xhy_oa_apply`, `xhy_process` | [✨ LLM](docs/8d6d972f3c49bd26.md) |

## MmsOfficialLetterController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/officialLetter/findByMemberApply` |  | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/5b00467998fa1e5a.md) |
| `GET` | `/mms/officialLetter/findMemberFeeOfficialLetter` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/7c413cb987a8c762.md) |

## MmsPayController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/pay/companyBusiness` | 获取单位的工商信息 | `public_ignore_path` | `COMPLEX` | `xhy_company_business` | [✨ LLM](docs/19c3b8e19f6a1fcd.md) |
| `POST` | `/mms/pay/uploadPayTicket` |  | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/2c5765da5ad00d54.md) |
| `GET` | `/mms/pay/queryByOutTradeNo` | 根据outTradeNo查询支付信息 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/9ab5c052e6dba163.md) |
| `GET` | `/mms/pay/getWechatPayEnable` | 获取当前协会是否开通了微信支付 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_pay_mch` | [✨ LLM](docs/7111e445381f560f.md) |
| `GET` | `/mms/pay/getCorporateAccount` |  | `bearer_token_required` | `BRANCHED` | `zp_corporate_account` | [✨ LLM](docs/f0a917b10bc28bd7.md) |
| `GET` | `/mms/pay/orderList` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/cab91625db6ef426.md) |
| `GET` | `/mms/pay/orderDetail` | 获取订单详情列表 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/de2493a336bd1ca6.md) |
| `POST` | `/mms/pay/updateTicket` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/a9ae0c95b49b964f.md) |
| `POST` | `/mms/pay/getApplyInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/62a0fdc4fbba681c.md) |
| `POST` | `/mms/pay/offlinePay` |  | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/4191aa43ac28d6f6.md) |
| `POST` | `/mms/pay/freePay` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_request` | [✨ LLM](docs/44f2d4a3426c00df.md) |
| `POST` | `/mms/pay/wxPrePay` | 微信支付 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/55295270896b3486.md) |
| `GET` | `/mms/pay/invoiceInfo` | 查询支付单发票信息 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/efaffc52af8465c4.md) |
| `POST` | `/mms/pay/saveInvoiceInfo` | 保存支付单发票信息 | `bearer_token_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/3d9fbc6c3a734c79.md) |
| `GET` | `/mms/pay/paySetting` |  | `bearer_token_required` | `COMPLEX` | `zp_pay_invoice_setting` | [✨ LLM](docs/158ee9f7a1ce9252.md) |
| `GET` | `/mms/pay/checkPaymentYear` | 校验用户是否缴纳了某个年度的会费 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/3e421558d75d2d5d.md) |
| `GET` | `/mms/pay/getRecordByMemberId` | 根据会员id获取会费缴纳记录 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/2d4a39bc25321adc.md) |

## MmsPractitionerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/practitioner/typeList` | 从业类型列表, type 1人员 2单位 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_actor_type`, `xhy_practitioner_type_config`, `zp_cert` | [✨ LLM](docs/0b69a800fef868d6.md) |
| `GET` | `/mms/practitioner/getMcByUserIdAndCertId` | 获取用户证书 | `bearer_token_required` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/cc135388f0df384f.md) |
| `GET` | `/mms/practitioner/getExistRegistration` | 获取用户未注销的登记信息 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_practitioner` ... | [✨ LLM](docs/583c7274ce0e7eaa.md) |
| `GET` | `/mms/practitioner/registrationTypes` | 登记类别列表 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_practitioner_type_config` ... | [✨ LLM](docs/ee868b5c01557ab9.md) |
| `GET` | `/mms/practitioner/showRegistrationNo` | 是否展示登记编号字段 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_no_rule` | [✨ LLM](docs/d9082e0416bb9ee9.md) |
| `GET` | `/mms/practitioner/registrations` | 从业登记列表 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_practitioner`, `xhy_practitioner_registration` ... | [✨ LLM](docs/dd4d0af2377a3e1f.md) |
| `POST` | `/mms/practitioner/updateSingleFieldAns` | 编辑单个字段答案 | `bearer_token_required` | `COMPLEX` | `<unknown>`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/27ce3a5b025edadc.md) |
| `POST` | `/mms/practitioner/saveRegistration` | 保存从业登记 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/8151fa7c503d2321.md) |
| `POST` | `/mms/practitioner/registrationDepart` | 注销登记 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/ce96418b3ee0c8e1.md) |
| `GET` | `/mms/practitioner/registrationDetail` | 从业登记详情 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/20c9a6c2a2af318f.md) |
| `GET` | `/mms/practitioner/applyDetail` | 从业流程申请详情 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/a7f584236c9a3069.md) |
| `POST` | `/mms/practitioner/auditRegistration` | 审核登记记录 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/9316d202b80005de.md) |
| `POST` | `/mms/practitioner/batchAuditRegistration` | 批量审核登记记录 | `bearer_token_required` | `COMPLEX` | `xhy_no_job_level_config`, `xhy_no_rule`, `xhy_practitioner` ... | [✨ LLM](docs/f515c963584b657e.md) |
| `GET` | `/mms/practitioner/getPracticingRegistrationExcel` | 获取执业登记导入模板 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_no_rule` ... | [✨ LLM](docs/70c4adf60ab5c1f9.md) |
| `POST` | `/mms/practitioner/importPracticingRegistrationPreview` | 导入执业登记预检 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_classification`, `xhy_form_field` ... | [✨ LLM](docs/9d39325abfdf7681.md) |
| `POST` | `/mms/practitioner/importPracticingRegistrationData` | 导入执业登记 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/2e1848a0311258e9.md) |
| `GET` | `/mms/practitioner/getRegistrationByCompanyId` | 执业机构详情，单位注册时调用 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/d6cc81ebf17b3340.md) |
| `GET` | `/mms/practitioner/getRegistrationsByPractitionerId` | 获取执业机构的年审记录 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/4e4ad0751e0ba50d.md) |
| `POST` | `/mms/practitioner/upsertPractitioner` | 添加/编辑执业机构信息 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/617827a833b18a76.md) |
| `POST` | `/mms/practitioner/upsertRegistration` | 添加/编辑年审信息 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/6db95c832ba9f969.md) |
| `GET` | `/mms/practitioner/equipment/list` | 从业机构仪器设备列表 | `bearer_token_required` | `BRANCHED` | `xhy_practitioner`, `xhy_practitioner_equipment` | [✨ LLM](docs/724c7594d91733bc.md) |
| `POST` | `/mms/practitioner/equipment/upsert` | 新增/编辑从业机构仪器设备 | `bearer_token_required` | `COMPLEX` | `xhy_practitioner`, `xhy_practitioner_equipment` | [✨ LLM](docs/1231f7ed0e4de3d6.md) |
| `POST` | `/mms/practitioner/equipment/remove` | 删除从业机构仪器设备 | `bearer_token_required` | `COMPLEX` | `xhy_practitioner_equipment` | [✨ LLM](docs/0d89ccded6baeb05.md) |

## MmsProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/process/countMyTodoNew` | 我的待办数量 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/0b4882cc59012678.md) |
| `GET` | `/mms/process/countMyTask` | 我的任务数量（待处理） | `bearer_token_required` | `COMPLEX` | `xhy_member_offer`, `xhy_org_session_member`, `xhy_task` ... | [✨ LLM](docs/babb0e1ef68efe85.md) |
| `GET` | `/mms/process/getMyTodoNew` | 我的待办列表 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/6412e61156063f2d.md) |
| `GET` | `/mms/process/getMyDeal` | 我处理过的 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/3d496f59bbd57088.md) |
| `GET` | `/mms/process/myTaskList` | 我的任务列表 | `bearer_token_required` | `COMPLEX` | `xhy_member_offer`, `xhy_org_session_member`, `xhy_task` ... | [✨ LLM](docs/36e7cc1de4618765.md) |
| `POST` | `/mms/process/rollback` | 流程回退 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/c90fd1727213d79a.md) |
| `POST` | `/mms/process/audit` | 流程审批 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/919107126f9f47a2.md) |
| `POST` | `/mms/process/batchAudit` | 流程批量审批 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/36bf41dbd2e87567.md) |
| `GET` | `/mms/process/groupDetail` | 流程组详情 | `bearer_token_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/7076b70ccc5bb560.md) |
| `GET` | `/mms/process/searchProcessLogs` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/af3ccd623d9fcb01.md) |
| `GET` | `/mms/process/getCurNodeFormId` |  | `bearer_token_required` | `BRANCHED` | `xhy_process`, `xhy_process_node`, `xhy_process_node_user` | [✨ LLM](docs/287ee073097a833a.md) |
| `GET` | `/mms/process/getNodesByTemplateId` | 流程模版节点 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/ce61a2559091d113.md) |
| `GET` | `/mms/process/getFirstNode` | 获取开始节点之后的第一个节点 | `bearer_token_required` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_process_node` | [✨ LLM](docs/e13df51dcde9a579.md) |
| `GET` | `/mms/process/getProcessNodes` | 查看流程进度 | `bearer_token_required` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/6f5071465b41cdf1.md) |
| `GET` | `/mms/process/templateDetail` | 流程模板详情 | `bearer_token_required` | `BRANCHED` | `xhy_process_template` | [✨ LLM](docs/2f3785e81a35ae43.md) |

## MmsProductLibController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/productLib/formConfig` | 产品库表单配置（提交页用） | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/76d1e2ba3dfed98a.md) |
| `GET` | `/mms/productLib/list` | 本单位提交的产品列表 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_product_lib` | [✨ LLM](docs/9231dc913c334eb8.md) |
| `GET` | `/mms/productLib/answers` | 本单位产品字段答案（编辑页回填） | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/2dc0434aba1b4f07.md) |
| `POST` | `/mms/productLib/save` | 提交/修改产品（提交后进入待审核） | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/0b75d7f5187caf43.md) |
| `GET` | `/mms/productLib/delete` | 删除本单位产品 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_product_lib` | [✨ LLM](docs/2ea160004323f690.md) |

## MmsQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/qr/thirdTicketLogin` | 第三方ticket自动登录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/1d29b8972ba85273.md) |
| `GET` | `/qr/minaCode` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/5bda9866198aacae.md) |
| `POST` | `/qr/loginByCode` | mms验证码登录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/2ffbe76ec5f5cab5.md) |
| `POST` | `/qr/companyRegister` | mms单位注册 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/e7aae26ad5e25d47.md) |
| `POST` | `/qr/loginByEmail` | mmsEmail验证码登录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/0e4e91ea2b868001.md) |
| `POST` | `/qr/loginByPassword` | mms密码登录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/1abb60ea72748deb.md) |

## MmsQuestionnaireController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/questionnaire/list` | 问卷列表 | `bearer_token_required` | `BRANCHED` | `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/d2c6fabd0eefc29b.md) |
| `GET` | `/mms/questionnaire/questions_list_v2` | 题目列表带选项 | `bearer_token_required` | `BRANCHED` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/d11e678adc70148e.md) |
| `POST` | `/mms/questionnaire/questionnaireCommit` | 提交问卷 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/2c67bae2add48e79.md) |
| `GET` | `/mms/questionnaire/getImportTemplate` | 获取导入模板 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/f06b7e455b3cd810.md) |
| `POST` | `/mms/questionnaire/importAnswer` | 导入答案 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/8be0b613ffbceb98.md) |
| `GET` | `/mms/questionnaire/detail` | 问卷详情 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_questionnaire` | [✨ LLM](docs/3aa946728e97695a.md) |
| `GET` | `/mms/questionnaire/getUserAnswerList` | 用户考试答案列表 | `bearer_token_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `xhy_user` ... | [✨ LLM](docs/5243edcb7e0e8084.md) |
| `GET` | `/mms/questionnaire/records` | 问卷/投稿记录 | `bearer_token_required` | `BRANCHED` | `xhy_works_commission`, `zp_questionnaire`, `zp_questionnaire_commit_record` | [✨ LLM](docs/f10510526299d49c.md) |
| `POST` | `/mms/questionnaire/deleteRecord` |  | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/f2853ea17c24fbd0.md) |

## MmsRegionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/region/getRegionList` | 获取省市区列表 | `bearer_token_required` | `COMPLEX` | - | [✨ LLM](docs/18297ab401b9450e.md) |
| `GET` | `/mms/region/allAreaMobileCode` | 获取国际区号列表 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/80be267339ad101e.md) |

## MmsSignQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/sign/qr/create` | 创建签名码 | `bearer_token_required` | `COMPLEX` | `xhy_user`, `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/8784ed70a9780757.md) |
| `GET` | `/mms/sign/qr/status` | 轮询签名状态 | `bearer_token_required` | `COMPLEX` | - | [✨ LLM](docs/8079e3b1fcc8fcee.md) |

## MmsSignUpController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/signUp/signInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_fee` ... | [✨ LLM](docs/0aac87ccf7001b84.md) |
| `GET` | `/mms/signUp/signFees` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_fee_type`, `xhy_point_relation` ... | [✨ LLM](docs/9cd94f7b4d7398be.md) |
| `POST` | `/mms/signUp/getSingleUserFee` | 获取单个用户当前需要支付的金额以及折扣信息 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_fee_type` ... | [✨ LLM](docs/0e08d920a0d22709.md) |
| `POST` | `/mms/signUp/getBatchUserFee` | 批量获取多人报名费用 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_fee_type` ... | [✨ LLM](docs/45a3a4f089a44a04.md) |
| `POST` | `/mms/signUp/signUpCommit` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM ⚠️截断](docs/84b8aa577868f58b.md) |
| `GET` | `/mms/signUp/userDetail` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/58cc22f322868aed.md) |
| `GET` | `/mms/signUp/myRegistration` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/00839ec0d0e7b019.md) |
| `GET` | `/mms/signUp/getSignUpFee` | 获取当前报名请求应支付的金额 | `bearer_token_required` | `COMPLEX` | `xhy_sign_request_fee`, `xhy_sign_up_request`, `zp_pay_notify` | [✨ LLM](docs/1c8096ce75c5197e.md) |
| `GET` | `/mms/signUp/getSignPayTimer` | 获取当前报名支付倒计时 | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_request` | [✨ LLM](docs/9e1f87debb2eca2f.md) |
| `GET` | `/mms/signUp/signUpFeeDetail` | 获取当前报名请求应支付的费用明细 | `bearer_token_required` | `COMPLEX` | `xhy_fee_type`, `xhy_sign_request_fee`, `xhy_sign_up_fee` ... | [✨ LLM](docs/01e177cd8b9b0bed.md) |
| `GET` | `/mms/signUp/getSignUpInfoByRequestId` | 根据报名请求ID获取报名详情 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/2abe526aff1adcde.md) |
| `POST` | `/mms/signUp/updateSingleFieldAns` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/6031967297821da0.md) |
| `GET` | `/mms/signUp/getUserByMobile` |  | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/d4ce32d3a78759bf.md) |
| `POST` | `/mms/signUp/companyPre/submit` | 提交单位预报名（asAdmin=true 为单位管理员代加） | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM](docs/c848b81e3df8ed7a.md) |
| `POST` | `/mms/signUp/companyPre/update` | 单位管理员修改待报名池预报名 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_company_employee_permission` ... | [✨ LLM](docs/6f274c67937580c1.md) |
| `POST` | `/mms/signUp/companyPre/cancel` | 取消单位预报名 | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_request_pre`, `xhy_sign_up_user` ... | [✨ LLM](docs/3a9dd5369014558f.md) |
| `GET` | `/mms/signUp/companyPre/pendingPool` | 单位待报名池 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/8fa8d3d2d7e54d95.md) |
| `GET` | `/mms/signUp/companyPre/detail` | 员工查看本人单位预报名详情 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/094a1230fd2945c0.md) |
| `POST` | `/mms/signUp/companyPre/reject` | 单位管理员拒绝预报名 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/c5943516ea0b82f9.md) |
| `POST` | `/mms/signUp/companyPre/batchSubmit` | 单位管理员分批提交预报名 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_company_employee_permission` ... | [✨ LLM](docs/268a5f9afb547cdf.md) |
| `GET` | `/mms/signUp/getImportExcel` | 获取会员端报名导入模板 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_point_relation` ... | [✨ LLM](docs/a1860018c37cfbad.md) |
| `POST` | `/mms/signUp/parseSignUpImport` | 解析会员端报名导入文件 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/92423be4250306d6.md) |
| `POST` | `/mms/signUp/applyCert` | 免费申领证书 | `bearer_token_required` | `COMPLEX` | `xhy_form_field`, `xhy_ship_address`, `xhy_sign_up_code` ... | [✨ LLM](docs/fedf73875f659bb3.md) |
| `GET` | `/mms/signUp/getAddFeeRequiredConfig` |  | `bearer_token_required` | `BRANCHED` | `xhy_sign_up_info` | [✨ LLM](docs/8e457dc192d84416.md) |

## MmsSkillExamController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/skillExam/exam/list` | 可选考试批次（仅上线） | `bearer_token_required` | `BRANCHED` | `xhy_skill_exam`, `xhy_skill_examiner` | [✨ LLM](docs/1966a3a406dffb03.md) |
| `GET` | `/mms/skillExam/exam/detail` | 考试批次详情 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/d46ff26080076e7e.md) |
| `GET` | `/mms/skillExam/paper/list` | 考卷列表 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_skill_exam_paper`, `xhy_skill_examiner` | [✨ LLM](docs/03d37979b0469ac1.md) |
| `GET` | `/mms/skillExam/candidate/list` | 考评考生列表（含评分状态） | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/66ab1779841ea3f9.md) |
| `GET` | `/mms/skillExam/paper/pages` | 考卷试题（大题页+字段） | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/dd4fbb6be2c7b56d.md) |
| `GET` | `/mms/skillExam/paper/fields` | 某大题字段（含答案；已评字段只读） | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/8273f34f3a0fe3d6.md) |
| `GET` | `/mms/skillExam/score/list` | 考生已评字段明细 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/0015ec8bc119eaad.md) |
| `POST` | `/mms/skillExam/score/submit` | 提交大题页评分（整页占坑；未选题按基础分计分） | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/da1a129ab0748bba.md) |
| `POST` | `/mms/skillExam/score/abandon` | 弃考：本卷全部试题记 0 分 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/b55557e4ab195323.md) |

## MmsSpecialFileController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/specialFile/getListWithRoleCode` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/8c586745f0353a4a.md) |
| `GET` | `/mms/specialFile/read` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/bbd9ab278bbcd4d4.md) |
| `GET` | `/mms/specialFile/getTagList` | 获取文件库分类 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/b5eb4853b3c5e24a.md) |

## MmsSupplyDemandController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/supplyDemand/list` | 当前用户发布的供求列表 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/20b1f6ea935cb55f.md) |
| `GET` | `/mms/supplyDemand/detail` | 当前用户发布的供求详情 | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/9c1310906da5b4ff.md) |
| `GET` | `/mms/supplyDemand/tagTree` | 供求分类树 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/c6fbab8e2ac8b1b1.md) |
| `GET` | `/mms/supplyDemand/writePermissions` | 当前用户供求发布权限 | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/4b40fc08e37962fa.md) |
| `POST` | `/mms/supplyDemand/release` | 发布供求 | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/ce07edc30a69c5ef.md) |
| `POST` | `/mms/supplyDemand/update` | 编辑供求 | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/5a77e302f0ccbb7a.md) |
| `POST` | `/mms/supplyDemand/delete` | 删除供求 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/6fc23be9ea297bdb.md) |

## MmsTagController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/tag/list` | 根据type获取分类列表 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/6a24f2f0abf3b3e4.md) |

## MmsTrainingController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/training/myCourse` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_training_course` | [✨ LLM](docs/1271b08dd187c373.md) |
| `GET` | `/mms/training/courseList` | 获取课程列表 | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/a44ffa53ca63cb08.md) |
| `GET` | `/mms/training/tagList` | 获取有课程的培训分类树（一级含 childTags 二级） | `bearer_token_required` | `BRANCHED` | `xhy_classification`, `zp_training_course` | [✨ LLM](docs/c56dde11b487c388.md) |
| `GET` | `/mms/training/sections` | 培训章节列表 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_fee` ... | [✨ LLM](docs/1a587f53597b0528.md) |
| `GET` | `/mms/training/courseDetail` |  | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_exercise`, `xhy_member_class_hour` ... | [✨ LLM](docs/7b45c013ecc72ce1.md) |
| `GET` | `/mms/onlineClassroom/list` |  | `bearer_token_required` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/5bbc218a63efe0fb.md) |
| `GET` | `/mms/training/myExamination` |  | `bearer_token_required` | `COMPLEX` | `xhy_examination_resit`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/d69bf3011873a317.md) |
| `GET` | `/mms/training/tabs` |  | `bearer_token_required` | `COMPLEX` | `zp_online_classroom`, `zp_tencent_meeting`, `zp_training_course` | [✨ LLM](docs/f11c32730df4c696.md) |
| `GET` | `/mms/training/tencentMeetings` |  | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_tencent_meeting` ... | [✨ LLM](docs/2810323c8e5f6422.md) |
| `POST` | `/mms/addClassHours` |  | `bearer_token_required` | `COMPLEX` | `xhy_global_score_config`, `xhy_member`, `xhy_member_class_hour` ... | [✨ LLM](docs/1253a4fa30ef9d87.md) |
| `GET` | `/mms/examination/detail` | 考试详情 | `bearer_token_required` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_info`, `xhy_sign_up_request` ... | [✨ LLM](docs/4f0c3ea44ac1b3f1.md) |
| `GET` | `/mms/examination/partakeExamination` | 参与考试，获取考试题目 | `bearer_token_required` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_member_class_hour` ... | [✨ LLM](docs/abac4d68779e01db.md) |
| `POST` | `/mms/examination/commitQuestion` | 提交单个题目答案 | `bearer_token_required` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `xhy_user` ... | [✨ LLM](docs/72b21718da83ff12.md) |
| `POST` | `/mms/examination/finishExamination` | 结束考试 | `bearer_token_required` | `COMPLEX` | `xhy_exercise`, `xhy_global_score_config`, `xhy_member` ... | [✨ LLM](docs/c9c7a7bf704184b3.md) |
| `POST` | `/mms/examination/confirmResultSign` | 确认考试成绩签名 | `bearer_token_required` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/bc8d6605fc501042.md) |
| `GET` | `/mms/examination/remainExamTimes` | 获取剩余可考试次数 | `bearer_token_required` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_sign_up_info` ... | [✨ LLM](docs/239d9b33e6f31022.md) |
| `GET` | `/mms/examination/now` |  | `bearer_token_required` | `TRIVIAL` | - | [✨ LLM](docs/cd12c9b935c20d9d.md) |
| `GET` | `/mms/examination/list` | 考试目录列表 | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_activity_wxacode` ... | [✨ LLM](docs/5046978364005064.md) |
| `GET` | `/mms/examination/categoryList` | 考试目录分类 | `bearer_token_required` | `COMPLEX` | `xhy_classification`, `zp_examination` | [✨ LLM](docs/95e38d9fb407e1f4.md) |
| `GET` | `/mms/examination/registrationDetail` | 考试报名详情 | `bearer_token_required` | `COMPLEX` | `xhy_sign_up_info`, `zp_examination` | [✨ LLM](docs/996b13c02ac71936.md) |

## MmsUserApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/userApply/applyRecords` | 入会申请提交记录 | `bearer_token_required` | `COMPLEX` | `xhy_member_apply`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/291c080b57848b2b.md) |
| `GET` | `/mms/userApply/applyDescription` | 申请前言 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/ddb08774e710bb0c.md) |
| `GET` | `/mms/userApply/getAnswerDetail` | 获取用户申请的表单答卷 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/d68aa1595a748cb5.md) |
| `GET` | `/mms/userApply/getApplyRecord` | 根据id获取申请记录 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/102d1eea9ae3ff56.md) |
| `GET` | `/mms/userApply/applyTypes` | 获取入会申请类型列表 | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/6753e801c1f631d6.md) |
| `GET` | `/mms/userApply/getApplyJobInfo` | 获取申请的职务信息 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/22ea49db18818655.md) |
| `GET` | `/mms/userApply/applyFields` | 入会字段 | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/61545f51e61fae95.md) |
| `GET` | `/mms/userApply/branchList` | 分支机构列表 | `bearer_token_required` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/7e08afe0945c3963.md) |
| `GET` | `/mms/userApply/memberApplyBranchList` | 入会申请可选所属列表 | `bearer_token_required` | `COMPLEX` | `xhy_global_config`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/9af9b377e0542f2d.md) |
| `GET` | `/mms/userApply/offerBranchList` | 可申请任职机构列表 | `bearer_token_required` | `COMPLEX` | `xhy_global_config`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/ca1e37e71098c346.md) |
| `GET` | `/mms/userApply/jobs` | 申请职务 | `bearer_token_required` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/977e71a88c60b3aa.md) |
| `GET` | `/mms/userApply/industryTags` | 行业标签 | `bearer_token_required` | `BRANCHED` | `xhy_classification`, `zp_member_industry` | [✨ LLM](docs/ede640476e4e67fe.md) |
| `POST` | `/mms/userApply/commit` | 提交入会申请 | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/ed5826b7471ba4fc.md) |
| `POST` | `/mms/userApply/uploadApplyScanResource` | 上传申请扫描件 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/930f45e50e4d468e.md) |
| `POST` | `/mms/userApply/getApplyDoc` | 根据填写的字段答案，获取申请表 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/47480e4aa1c59e23.md) |
| `GET` | `/mms/userApply/getApplyDocByApplyId` | 根据提交记录的id，获取申请表 | `bearer_token_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/41c80ebea788e307.md) |
| `GET` | `/mms/userApply/getProcessInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_global_process_config`, `xhy_process_node` | [✨ LLM](docs/8374bbf0083999cb.md) |
| `GET` | `/mms/userApply/getUnfinishedRecord` | 获取未结束的申请记录 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_apply` ... | [✨ LLM](docs/1b9c671e8aa39cd7.md) |
| `GET` | `/mms/userApply/revokeApply` | 用户撤回申请 | `bearer_token_required` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/542916049e8f10bf.md) |

## MmsUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mms/user/bindingMember` | 绑定会员身份 | `bearer_token_required` | `COMPLEX` | - | [✨ LLM](docs/688aa7e5dc31ccb9.md) |
| `POST` | `/mms/user/logout` | 退出登录 | `bearer_token_required` | `BRANCHED` | - | [✨ LLM](docs/689549c8bb0d90a4.md) |
| `GET` | `/mms/my/userDegreeListV2` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_point` ... | [✨ LLM](docs/67eab9f41d32f078.md) |
| `GET` | `/mms/my/memberPoints` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_point` | [✨ LLM](docs/f857a32b87bd1b49.md) |
| `GET` | `/mms/my/attends` | 我的参与和我的发布 type 1 : 参与 2 发布，status 1 待参与 2 进行中 3 已参与 | `bearer_token_required` | `COMPLEX` | `xhy_continue_education`, `xhy_user_attend`, `zp_examination` ... | [✨ LLM](docs/55b989377af909ab.md) |
| `GET` | `/mms/my/userInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/eb369e34291663cc.md) |
| `GET` | `/mms/getJobMembership` |  | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/f5e6846bd0e7338a.md) |
| `GET` | `/mms/defaultMemberFeePayYears` | 会费缴纳默认年数及任职机构当前届截止时间 | `bearer_token_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/74220d22b1559173.md) |
| `GET` | `/mms/getJobMemberships` | mms单位管理员帮单位员工代缴使用 | `bearer_token_required` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/47cda5142bead014.md) |
| `POST` | `/mms/updateBizFieldAnswer` | 编辑会员业务字段答案 | `bearer_token_required` | `COMPLEX` | `<unknown>`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/86a8a0ac59b2cd9a.md) |
| `GET` | `/mms/contacts` | 联络人列表 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/85ddff8ac9029170.md) |
| `POST` | `/mms/addContact` | 添加联络人 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/deb2ad4c90ca70ab.md) |
| `POST` | `/mms/deleteContact` | 删除联络人 | `bearer_token_required` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/0b8d4088d7d19b01.md) |
| `GET` | `/mms/user/userFields` | 获取用户字段 | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/21c6c65a8caa9f85.md) |
| `GET` | `/mms/user/companyFields` | 获取单位字段 | `bearer_token_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/128280f5754ea0f6.md) |
| `GET` | `/mms/user/delegateFields` | 获取代表人字段 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/6d1277f31607cb0d.md) |
| `GET` | `/mms/user/memberFields` | 获取会员字段 | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/ca5fd2c10238eb94.md) |
| `GET` | `/mms/my/industryTags` |  | `bearer_token_required` | `BRANCHED` | `xhy_classification`, `zp_member_industry` | [✨ LLM](docs/6742f63d196c5826.md) |
| `GET` | `/mms/user/userList` |  | `bearer_token_required` | `BRANCHED` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/bc60cf83000b844e.md) |
| `GET` | `/mms/my/companyInfo` |  | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/d5c6a303a5d54949.md) |
| `GET` | `/mms/region/regionList` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f1cb5050c53e35d8.md) |
| `GET` | `/mms/region/getChildren` |  | `bearer_token_required` | `COMPLEX` | - | [✨ LLM](docs/050b1197027cb125.md) |
| `GET` | `/mms/industry/list` |  | `bearer_token_required` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/441472b1b94cbb6a.md) |
| `GET` | `/mms/user/needImprove` |  | `bearer_token_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/a8d33b3325bc6cef.md) |
| `POST` | `/mms/user/updateBasicInfo` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/06b4b292c94767b6.md) |
| `POST` | `/mms/updatePassword` | 修改密码 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_user` | [✨ LLM](docs/125a8a11fdefcf03.md) |
| `GET` | `/mms/user/staffList` | 单位员工列表 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_apply`, `xhy_member_user` ... | [✨ LLM](docs/e3d3ec49c56c04fc.md) |
| `GET` | `/mms/user/personalMembers` | 某个单位的个人会员列表 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_user` ... | [✨ LLM](docs/39c5d2ce5cca3bdd.md) |
| `POST` | `/mms/authCompanyEmployee` | 认证单位的单位员工 | `bearer_token_required` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/d60fcbc3493caed9.md) |
| `POST` | `/mms/deleteCompanyEmployee` | 删除单位的单位员工 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_user` | [✨ LLM](docs/6951b5070745ecbb.md) |
| `POST` | `/mms/addCompanyEmployee` | 添加单位员工 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/bd5401d52bd5cc09.md) |
| `GET` | `/mms/user/searchMember` |  | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/f70e4fcdecd0471c.md) |
| `GET` | `/mms/user/showMemberInfo` | 根据手机号或者单位名称查看会员信息  type : 1 手机号  2 单位名称 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/b7e57f692aa46d1b.md) |
| `GET` | `/mms/getCompanyList` | 根据单位名称查找单位 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/29ec84d95592cab0.md) |
| `GET` | `/mms/getCompanyListWithLimit` |  | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/0c21ac62468978ce.md) |
| `GET` | `/mms/user/baseTicket` | 获取ticket供第三方平台获取用户信息 | `bearer_token_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/443d2ec7b5af3ba1.md) |

## MmsVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/vote/groupDetail` | 表决分组详情 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/20a8848e4c3d80bf.md) |
| `GET` | `/mms/vote/groupVotes` | 分组内表决事项（含票数，含已出最终结果的事项，便于已处理回看） | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `xhy_vote_group` ... | [✨ LLM](docs/a12cf419eb919ea0.md) |
| `GET` | `/mms/vote/groupByExecutor` | 按任务执行人id获取表决信息（任务列表跳转表决页） | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/8e4d63eaba41d3c9.md) |
| `POST` | `/mms/vote/batchVote` | 批量提交表决 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/ee54b399b600528f.md) |
| `POST` | `/mms/vote/submit` | 提交单项表决 | `bearer_token_required` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/b47f745f2ad3074f.md) |
| `GET` | `/mms/vote/statVote` | 某项表决统计 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/79cb6655fea4d171.md) |
| `GET` | `/mms/vote/{id}/detail` | 单条表决详情 | `bearer_token_required` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/95e0d59ee2770269.md) |

## MmsVoucherController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mms/voucher/getAvailableVouchers` | 查询可用代金券列表 | `bearer_token_required` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/4f9131c6ee3bd3a3.md) |

## PCSuggestController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/pcWeb/suggest/commit` |  | `public_ignore_path` | `BRANCHED` | `zp_member_suggest` | [✨ LLM](docs/8f1e2a84dc91284e.md) |

## PcActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/activity/list` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_request_fee` ... | [✨ LLM](docs/744c770926dcc515.md) |
| `GET` | `/pcWeb/activity/tags` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/0050d06471a28ae1.md) |
| `GET` | `/pcWeb/activity/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_point_relation` ... | [✨ LLM](docs/4d582927bb2d1326.md) |

## PcAlbumController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/album/list` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_album` | [✨ LLM](docs/b815805bb0a1e973.md) |
| `GET` | `/pcWeb/album/videos` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/566f2c1eeb2f0613.md) |
| `GET` | `/pcWeb/album/photos` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/aba68e18d0c7bfa3.md) |
| `GET` | `/pcWeb/album/{id}/detail` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/f10f8c21109f15d2.md) |

## PcCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/cert/searchCert` | 根据证书编号或者身份证号码获取搜索证书 | `public_ignore_path` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `zp_cert` ... | [✨ LLM](docs/6e85322b2fe299d4.md) |
| `GET` | `/pcWeb/cert/certDetail` | 证书详情 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/259580017451fca2.md) |
| `GET` | `/pcWeb/cert/enableSearchList` | 可搜索的证书模版/分类 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_field_search_condition` | [✨ LLM](docs/622d56b73fe37028.md) |
| `GET` | `/pcWeb/cert/cert/conditions` | 获取证书/分类已配置的搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/41bee88d8b53c7a5.md) |
| `POST` | `/pcWeb/cert/searchByCondition` | 动态条件搜索证书 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_field_search_condition`, `xhy_form_answer` ... | [✨ LLM](docs/47c8d76df23ff69e.md) |
| `POST` | `/pcWeb/cert/searchByClassification` | 根据证书分类配置的动态条件搜索证书 | `public_ignore_path` | `COMPLEX` | `xhy_cert_classification_field`, `xhy_field_search_condition`, `xhy_form_field` ... | [✨ LLM](docs/1684bcab52f34019.md) |
| `GET` | `/pcWeb/cert/searchTemplateByClassification` | 根据证书分类获取证书模板 | `public_ignore_path` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/51203d30c9386ec4.md) |
| `GET` | `/pcWeb/cert/classificationFields` | 证书分类查询的列表列定义 | `public_ignore_path` | `COMPLEX` | `xhy_cert_classification_field`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/5cf0ffb0a426a698.md) |
| `GET` | `/pcWeb/cert/getCert` | 证书模板详情 | `public_ignore_path` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` | [✨ LLM](docs/8705c76fec163b4f.md) |
| `GET` | `/pcWeb/cert/getDirectoryShowCert` | 获取名录展示的证书模板 | `public_ignore_path` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/89b3ab1ee2712204.md) |
| `GET` | `/pcWeb/cert/certPdf` | 获取证书pdf版 | `public_ignore_path` | `COMPLEX` | `zp_member_cert` | [✨ LLM](docs/a635c69d213da87f.md) |
| `GET` | `/pcWeb/cert/showCertFields` | 获取名录表头/详情字段 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_static_list_column_config` ... | [✨ LLM](docs/4785296048a08a8b.md) |
| `GET` | `/pcWeb/cert/searchDirectoryFields` | 获取名录搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/742189a3285991cd.md) |
| `POST` | `/pcWeb/cert/getDirectory` | 获取证书名录 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_field_search_condition`, `xhy_form_answer` ... | [✨ LLM](docs/17204b8d870c46c0.md) |

## PcChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/chamber/detail` | 协会详情 | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/24f0fc738a1ee89e.md) |
| `GET` | `/pcWeb/chamber/accessMemberType` | 可申请的会员类型 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/d2f7d7a541a262f6.md) |
| `GET` | `/pcWeb/chamber/branchColumnConfig` | 分支机构栏目配置 | `public_ignore_path` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/7169d74bd6aa60f9.md) |
| `GET` | `/pcWeb/chamber/globalConfig` | 全局配置 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/9300d9eae6576443.md) |
| `GET` | `/pcWeb/chamber/waterMarkConfig` | 图片水印配置 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/fe396730917c80df.md) |
| `GET` | `/pcWeb/chamber/applyCode` | 获取入会小程序码，如果没有则生成 | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/9a5eb68a890708c8.md) |
| `GET` | `/pcWeb/chamber/jsSdkConfig` | 官网 JS-SDK 分享签名 | `public_ignore_path` | `COMPLEX` | `zp_wx_mp_authorize` | [✨ LLM](docs/680823108fbcf54b.md) |
| `GET` | `/pcWeb/chamber/branchList` | 分支机构列表 | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/4617f115bc2e2bd1.md) |
| `GET` | `/pcWeb/chamber/memberCount` |  | `public_ignore_path` | `COMPLEX` | `xhy_member` | [✨ LLM](docs/264d631cd91c541f.md) |
| `GET` | `/pcWeb/chamber/branchTags` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/ae719c5c79f98509.md) |

## PcCompanyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/company/getJobCompany` | 获取对应职务的单位列表 -- 首页模板使用，返回树形结构 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/d9f2565d1919600a.md) |
| `GET` | `/pcWeb/company/getRoleCompany` | 按角色分组的单位列表 -- 首页模板使用，返回树形结构 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/892cd201647bd4cd.md) |
| `GET` | `/pcWeb/company/getIndustryCompany` | 获取行业单位列表 -- 首页模板使用，返回树形结构 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/bcec47af4d99361c.md) |
| `GET` | `/pcWeb/company/getMemberCompany` | 获取会员单位列表 -- 首页模板使用，返回树形结构 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/ec99143def74e418.md) |
| `GET` | `/pcWeb/company/getJobList` | 菜单栏--获取有单位数据的职务列表 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `zp_job` | [✨ LLM](docs/d6d5b51b0a03b4e8.md) |
| `GET` | `/pcWeb/company/getIndustryList` | 菜单栏--获取行业分类 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification`, `zp_member_industry` | [✨ LLM](docs/2cdbfed73cb18c5a.md) |
| `GET` | `/pcWeb/company/getMemberIndustry` | 菜单栏--获取会员单位的行业列表 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/59b8cc32f5ab2684.md) |
| `GET` | `/pcWeb/company/getCompanyList` | 菜单栏--企业库-包含非会员 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/93f4e1b5351910c3.md) |
| `GET` | `/pcWeb/company/getMemberCompanyByIndustry` | 菜单栏--获取某个行业的会员单位列表 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/f2a2b70aa9820092.md) |
| `GET` | `/pcWeb/company/getCompanyByJob` | 菜单栏--获取某个职务的会员单位列表 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/44079b6c65d651a0.md) |
| `GET` | `/pcWeb/company/getCompanyByRole` | 菜单栏--获取某个角色等级的会员单位列表 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `zp_chamber_branch` ... | [✨ LLM](docs/fe75028e91b679e1.md) |

## PcDataSourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/dataSource/getDataList` | 获取数据列表 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/8d7f2077c2495068.md) |
| `GET` | `/pcWeb/dataSource/getDataById` | 根据id获取数据名称 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/b1d7b3d80fc10c34.md) |

## PcExceptionLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/pcWeb/exception/log/save` | 记录异常日志 | `public_ignore_path` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/41fb303f9f6b1c42.md) |

## PcExpertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/expert/guideList` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/c281a9811a785fc0.md) |
| `GET` | `/pcWeb/expert/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/997b79aab86fa28c.md) |
| `GET` | `/pcWeb/expert/showDirectoryFields` | 获取名录表头/详情字段 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/2ac0b3fef6ffa9f1.md) |
| `GET` | `/pcWeb/expert/searchDirectoryFields` | 获取名录搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/76f97b38233c5c5e.md) |
| `POST` | `/pcWeb/expert/getExpertDirectory` | 获取专家名录 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_classification` ... | [✨ LLM](docs/2575e27556892846.md) |
| `GET` | `/pcWeb/expert/expertDirectoryDetail` | 专家名录详情 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/6b2e901daf01144a.md) |

## PcFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/questionnaire/detail` | 问卷详情 | `public_ignore_path` | `BRANCHED` | `zp_questionnaire` | [✨ LLM](docs/87c57a4ac7ff20a2.md) |
| `GET` | `/pcWeb/questionnaire/list` | 根据主体ID和主体类型查找表单题目 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/daef6d422aa41701.md) |
| `POST` | `/pcWeb/questionnaire/questionnaireCommit` | 提交问卷 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9f17749b7fa97647.md) |

## PcHomeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/home/loginInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/f37084d8dbd03fbc.md) |
| `GET` | `/pcWeb/home/courseList` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_sign_up_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/642b917b37208fa7.md) |
| `GET` | `/pcWeb/home/courseTagList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification`, `zp_training_course` | [✨ LLM](docs/fb915572f668f6f2.md) |
| `GET` | `/pcWeb/home/courseHome` |  | `public_ignore_path` | `COMPLEX` | `course_section`, `ranked`, `xhy_classification` ... | [✨ LLM](docs/bcd4c275d4cc614b.md) |
| `GET` | `/pcWeb/home/courseDetail` |  | `public_ignore_path` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info`, `zp_activity_wxacode` ... | [✨ LLM](docs/7b69df90fc5bdc5b.md) |
| `GET` | `/pcWeb/home/branchList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/17ff6f7ed1d135a1.md) |
| `GET` | `/pcWeb/home/specialFiles` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/81c674f56b1be11e.md) |
| `GET` | `/pcWeb/home/specialFile/getDetail` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/ca9ee1ccd433710e.md) |
| `GET` | `/pcWeb/home/periodicals` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `zp_periodical`, `zp_role` | [✨ LLM](docs/defb90e04b3fb4d4.md) |
| `GET` | `/pcWeb/home/getPeriodicalTypeList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification`, `zp_periodical` | [✨ LLM](docs/434adbdd3ba47329.md) |
| `GET` | `/pcWeb/home/periodical/getDetail` |  | `public_ignore_path` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/589637830aed27fd.md) |
| `GET` | `/pcWeb/home/chamberContact` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber_contact` | [✨ LLM](docs/759bd4f080146825.md) |
| `GET` | `/pcWeb/home/search` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/812766a32044d264.md) |
| `POST` | `/pcWeb/home/getFormStat` | 查询统计报表 | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_stat` | [✨ LLM](docs/8a59028727fa4839.md) |
| `GET` | `/pcWeb/home/formStatList` | 查询统计报表 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_stat` | [✨ LLM](docs/1b5d5f6aa306080b.md) |
| `GET` | `/pcWeb/home/fieldList` | 表单题目 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/e083e34dbcc88cba.md) |

## PcListColumnConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/listColumnConfig/getListColumns` | 获取列表的列配置 | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/9ab04ea43677cbb9.md) |

## PcMemberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/member/showFields` | 获取名录表头 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/0fec9cf9e4874694.md) |
| `GET` | `/pcWeb/member/searchFields` | 获取名录搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/ca1032245e2262bc.md) |
| `POST` | `/pcWeb/member/getMemberList` | 获取会员列表 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/fc1c3e2250b8427b.md) |
| `GET` | `/pcWeb/member/getMemberDetail` | 获取会员详情 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9f16dfc46b93e44e.md) |
| `GET` | `/pcWeb/member/getCompanyMapList` | 获取单位地图数据 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/66ce35c17be71f19.md) |
| `GET` | `/pcWeb/member/getInternationalMemberCount` | 按国际代码统计单位会员数量 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member`, `zp_chamber_branch` | [✨ LLM](docs/c9889f268398a826.md) |
| `GET` | `/pcWeb/member/getInternationalMemberList` | 按国际代码分页查询单位会员列表 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_phone_list_config` ... | [✨ LLM](docs/7d3976f589744346.md) |

## PcMemberGuideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/memberGuide/list` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_mina_style_config` ... | [✨ LLM](docs/93e248f446f4e603.md) |
| `GET` | `/pcWeb/memberGuide/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_user`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/76f1ecd1a1710666.md) |

## PcMemberOfferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/memberOffer/branchShowList` | 公开分支任职风采 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/09face7eb15b80ab.md) |
| `GET` | `/pcWeb/memberOffer/showFields` | 获取任职名录表头/详情字段 | `public_ignore_path` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/bea1800d7441e941.md) |
| `GET` | `/pcWeb/memberOffer/searchFields` | 获取任职名录搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/fada6f8f3bd024f8.md) |
| `POST` | `/pcWeb/memberOffer/getOfferDirectory` | 获取任职名录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/216bbcec678cc786.md) |
| `GET` | `/pcWeb/memberOffer/branchList` | 获取任职名录有数据的分支机构 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_member_offer`, `zp_chamber_branch` | [✨ LLM](docs/e647f2af723317c8.md) |
| `GET` | `/pcWeb/memberOffer/offerDirectoryDetail` | 任职名录详情 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/769648dbdc7f2be7.md) |

## PcPartyCenterController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/partyCenter/members` | 党组成员 | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/34dfa77aea48d0c3.md) |
| `GET` | `/pcWeb/partyCenter/memberDetail` | 党组成员详情 | `public_ignore_path` | `COMPLEX` | `xhy_user`, `zp_party_member` | [✨ LLM](docs/ab057596ed84343f.md) |
| `GET` | `/pcWeb/partyCenter/activity` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/20f16a58140c1c2d.md) |

## PcPeriodicalListController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/periodicalList/getDetail` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_periodical_list` | [✨ LLM](docs/f0f5f60b336117fd.md) |

## PcPractitionerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/practitioner/typeList` | 从业类型列表 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_actor_type`, `xhy_practitioner_type_config`, `zp_cert` | [✨ LLM](docs/2b9079109bea6b6e.md) |
| `GET` | `/pcWeb/practitioner/registrationTypes` | 登记类别列表 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_practitioner_type_config` ... | [✨ LLM](docs/49a99b5f58e8dfb5.md) |
| `GET` | `/pcWeb/practitioner/showRegistrationNo` | 是否展示登记编号字段 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_no_rule` | [✨ LLM](docs/bc0d6922200c68bf.md) |
| `GET` | `/pcWeb/practitioner/conditions` | 获取已配置的搜索条件 | `public_ignore_path` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/4e453886c588f37d.md) |
| `POST` | `/pcWeb/practitioner/searchByCondition` | 从业人员动态条件查询 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/cf24765101e194a9.md) |
| `GET` | `/pcWeb/practitioner/searchResultDetail` | 某条搜索结果详情 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/277ef5aef820f99c.md) |
| `GET` | `/pcWeb/practitioner/getRegistrationByPractitionerId` | 查询从业人员的登记记录 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_practitioner` ... | [✨ LLM](docs/348a54897f64665e.md) |
| `GET` | `/pcWeb/practitioner/searchCompanyPractitioner` | 从业机构查询 | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/6e416fd06ad4b793.md) |
| `GET` | `/pcWeb/practitioner/directorySearchFields` | 从业名录-对外搜索字段配置（来自"名片名录设置-名录设置"location=4） | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_classification`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/82234d97029f8dfd.md) |
| `POST` | `/pcWeb/practitioner/directoryList` | 从业名录-列表查询（location=4 输出 formAnswers，支持空条件） | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/349c487faf5a4e66.md) |
| `GET` | `/pcWeb/practitioner/directoryDetail` | 从业名录-名片详情（字段按"名片名录设置-名片详情"location=3 过滤） | `public_ignore_path` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/fd0eb3c47515fe41.md) |

## PcPractitionerEvaluationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/practitionerEvaluation/getEvaluationRecordList` | 获取从业人员评价记录列表 | `public_ignore_path` | `COMPLEX` | `xhy_practitioner_evaluation_level`, `xhy_practitioner_evaluation_record` | [✨ LLM](docs/b71a9fd78dab8924.md) |
| `GET` | `/pcWeb/practitionerEvaluation/getEvaluationRecordDetail` | 获取评价记录的详情 | `public_ignore_path` | `BRANCHED` | `xhy_practitioner_evaluation_record` | [✨ LLM](docs/77a1fb510b3e5efd.md) |

## PcProductController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/product/showlist` | 产品列表 | `public_ignore_path` | `BRANCHED` | `xhy_company`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/21d19838239b239b.md) |
| `GET` | `/pcWeb/product/detail` | 产品详情 | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/96ff726ad6628f2e.md) |

## PcProductLibController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/pcWeb/productLib/list` | 产品名录 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/cce4c153a6255175.md) |
| `GET` | `/pcWeb/productLib/detail` | 产品详情（浏览数 +1） | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/e60e6710a540a8fe.md) |
| `GET` | `/pcWeb/productLib/filters` | 筛选区配置（字段与选项） | `public_ignore_path` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/1ca69a6c4747158c.md) |

## PcRegionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/region/getRegionList` | 获取省市区列表 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/aa303f09a49b850b.md) |

## PcSearchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/search/pointList` | 积分搜索 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_point` ... | [✨ LLM](docs/e71df143d36ce137.md) |
| `GET` | `/pcWeb/search/pointDetail` | 积分明细 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_point`, `xhy_point_rule_new` | [✨ LLM](docs/b9f42b99630aa003.md) |
| `GET` | `/pcWeb/search/searchMemberSimpleInfo` | 会员搜索（限制只返回表头展示的字段） | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/58f8dacf05eae185.md) |
| `GET` | `/pcWeb/search/searchMemberDetail` | 会员详情 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/53b9bac693f9ff66.md) |

## PcSupplyDemandController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/supply/list` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/e5fcd7cf6b75a4c0.md) |
| `GET` | `/pcWeb/supply/detail` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/faeaa08ce4871711.md) |
| `GET` | `/pcWeb/supply/tagList` | 标签列表 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/b0fa49d5755feb07.md) |

## PcUserApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/userApply/applyDescription` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/dc2c36d91f193a03.md) |
| `GET` | `/pcWeb/userApply/region/regionList` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/76b11a5c41b880a4.md) |
| `GET` | `/pcWeb/userApply/applyTypes` | 获取入会申请类型列表 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/ed361e2db12bce41.md) |

## PcWebCosInfoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/pcWeb/CosInfo/getFileName` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/1a83778ab6e890a3.md) |

## PeriodicalServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/periodical/updatePdfImages` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_periodical` | [✨ LLM](docs/b9c528355421ddaf.md) |

## ProcessServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/process/copyTemplateWithForms` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/79f785fd1deeba2b.md) |
| `POST` | `/server/process/saveNodeForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_process_node` | [✨ LLM](docs/6454e667d3dfe11c.md) |
| `POST` | `/server/process/delNodeForm` |  | `public_ignore_path` | `COMPLEX` | `xhy_process_node` | [✨ LLM](docs/4c47331b1181cf81.md) |
| `POST` | `/server/process/updateNodeConfiguration` |  | `public_ignore_path` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/a7d06989f06a5a68.md) |
| `GET` | `/server/process/getNodeFormTemplate` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/5b1594b140b7d105.md) |
| `GET` | `/server/process/getGroupByUserIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group_user` | [✨ LLM](docs/59f6659e939ae102.md) |
| `GET` | `/server/process/getGroupUsersByGroupId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/34b89c55385e701e.md) |
| `GET` | `/server/process/getGroupNames` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group` | [✨ LLM](docs/1f84eabf85cc650b.md) |
| `GET` | `/server/process/getGroupIdsByUsername` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group_user`, `xhy_user` | [✨ LLM](docs/12a683e91c52f149.md) |
| `GET` | `/server/process/existExpertTeams` | 获取工作组内的评审小组 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/3d53e75a4abcdf0d.md) |
| `GET` | `/server/process/listGroupIdsByExpertGroupId` | 工作组下的流程组id，含临时组 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group` | [✨ LLM](docs/34d3d992a4c7c537.md) |
| `POST` | `/server/process/saveTeam` | 保存评审小组 | `public_ignore_path` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/17a9027b96510142.md) |
| `POST` | `/server/process/delTeam` | 删除评审小组 | `public_ignore_path` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/084fd370ce3b1ffb.md) |
| `POST` | `/server/process/updateProcessOperateUser` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process` | [✨ LLM](docs/083821f574d92485.md) |
| `POST` | `/server/process/removeGroupUserByExpertGroup` | 移除专家工作组已分配小组成员 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/f67470c725156e4f.md) |
| `POST` | `/server/process/getGroupUsersByGroupIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/0e4df36b47baedc7.md) |
| `GET` | `/server/process/getTemplateShowProcessByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_template` | [✨ LLM](docs/176671f7f58bb94f.md) |
| `POST` | `/server/process/addTemplate` |  | `public_ignore_path` | `COMPLEX` | `xhy_process_node`, `xhy_process_template` | [✨ LLM](docs/998fa4f7b1b853ec.md) |
| `POST` | `/server/process/copyTemplate` |  | `public_ignore_path` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/c512c91d2701653d.md) |
| `POST` | `/server/process/start` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/b9c9a78690ac77cb.md) |
| `POST` | `/server/process/fillDeclareData` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process`, `xhy_process_node` | [✨ LLM](docs/a7fc149796c6f8fa.md) |
| `POST` | `/server/process/audit` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/d9789e1c6dbadb00.md) |
| `POST` | `/server/process/deleteByParentSubjectId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process` | [✨ LLM](docs/57dbbc2da1bb5455.md) |
| `POST` | `/server/process/stop` |  | `public_ignore_path` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/e828dce94afc25bf.md) |
| `POST` | `/server/process/processRollback` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/cc4eac5f2af54968.md) |
| `POST` | `/server/process/modifyProcessStatus` |  | `public_ignore_path` | `COMPLEX` | `xhy_process`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/f0989529597235db.md) |
| `POST` | `/server/process/delete` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process` | [✨ LLM](docs/1c771997765edcf7.md) |
| `POST` | `/server/process/getCurOperateUserInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/149f6526b9431ab0.md) |
| `GET` | `/server/process/getCurOperateUserInfoByProcessId` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/35694b3a57d97583.md) |
| `GET` | `/server/process/getNodeByNodeIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/f563d35a244c6a09.md) |
| `POST` | `/server/process/batchAudit` | 批量流程流转 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/c6c004922fc91232.md) |
| `POST` | `/server/process/finishExpertSign` | 专家会签结束评审 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/c9ff595f078731cb.md) |
| `GET` | `/server/process/findNodesByTemplateIdsAndNodeType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/3835695d0c397278.md) |
| `GET` | `/server/process/findNodeTypeByProcessTemplateId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/1cdc674271a54ee3.md) |
| `GET` | `/server/process/getAuditSubjectIdByNodeType` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process` | [✨ LLM](docs/76a4462237a83078.md) |
| `GET` | `/server/process/getCompanyProcessRecords` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/b6468c536e649864.md) |
| `GET` | `/server/process/getProcessIdsByNodeId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process` | [✨ LLM](docs/3bcee9a611b59c86.md) |
| `GET` | `/server/process/getNodesByTemplateId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/38c4b1250aa3c032.md) |
| `POST` | `/server/process/batchSearchProcessLogs` | 批量查询审批记录 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/10f7ef38a9b94a18.md) |
| `POST` | `/server/process/declareProcessLogs` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/ff5db3cab3a4e88c.md) |
| `GET` | `/server/process/getNodeByNodeId` | 根据id获取流程节点信息 | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/3f7cd4c4be79acaa.md) |
| `GET` | `/server/process/getProcessWithCurNode` | 根据id获取流程信息和当前节点信息 | `public_ignore_path` | `BRANCHED` | `xhy_process`, `xhy_process_node` | [✨ LLM](docs/d2a96f21d1a4399a.md) |
| `POST` | `/server/process/getProcessLogWithForm` | 获取提交记录信息和节点携带的表单信息 | `public_ignore_path` | `COMPLEX` | `xhy_apply_field`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/53c94a608d3350fc.md) |
| `GET` | `/server/process/getProcessDocumentLogs` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7b3f687624946059.md) |
| `GET` | `/server/process/getProcessLogWithFormByProcessId` | 获取提交记录信息和节点携带的表单信息 | `public_ignore_path` | `COMPLEX` | `xhy_apply_field`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/74bf9840527c6308.md) |
| `POST` | `/server/process/addProcessNode` | 创建流程节点 | `public_ignore_path` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/861eab9ff47fb511.md) |
| `POST` | `/server/process/updateProcessNode` | 编辑流程节点 | `public_ignore_path` | `COMPLEX` | `xhy_process_node`, `xhy_process_template`, `zp_job` | [✨ LLM](docs/4d738c0d3d0dc198.md) |
| `POST` | `/server/process/finish` | 秘书处结束流程 | `public_ignore_path` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/5e909d82e8b48b1e.md) |
| `POST` | `/server/process/batchFinish` |  | `public_ignore_path` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` | [✨ LLM](docs/0a1fa1e312d10f69.md) |
| `GET` | `/server/process/getRefuseReasonByProcessId` | 获取流程拒绝原因 | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/58f7a4527dbfe59e.md) |

## ProjectElectionServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/election/project/create` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_election` ... | [✨ LLM](docs/2b2c5136bba3ced2.md) |
| `GET` | `/server/election/project/detailByExecutor` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_commit_record` ... | [✨ LLM](docs/a94105c52d2fd875.md) |
| `POST` | `/server/election/project/commit` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_commit_record` ... | [✨ LLM](docs/4cda6eb6efaab9f8.md) |
| `GET` | `/server/election/project/result` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_commit_record` ... | [✨ LLM](docs/485baa1a3be0900f.md) |
| `GET` | `/server/election/project/voters` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_election`, `xhy_member` ... | [✨ LLM](docs/25bb6ee7ca3c09d5.md) |
| `GET` | `/server/election/project/voterDetail` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_commit_record` ... | [✨ LLM](docs/ffddb064eefaf886.md) |
| `POST` | `/server/election/project/invalidate` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_election_commit_record`, `xhy_election_options` ... | [✨ LLM](docs/b15fdf5643a083ca.md) |
| `POST` | `/server/election/project/archive` |  | `public_ignore_path` | `COMPLEX` | `xhy_election`, `xhy_task`, `xhy_task_executor` | [✨ LLM](docs/c23e9a226a53d42d.md) |

## QrV2Controller

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/qr/v2/ticket` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/f45992b924bc513c.md) |
| `POST` | `/qr/v2/scan` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/aa08d875bae33c90.md) |
| `POST` | `/qr/v2/status/{ticket}` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_admin_role`, `xhy_admin_user_role` ... | [✨ LLM](docs/fc251572d0ac7e7f.md) |

## QuestionnaireServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/questionnaire/getQuestionnaireDetail` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_questionnaire` | [✨ LLM](docs/244b16dcf231f360.md) |

## SupplyTagServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/supplyTag/findByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/f3ff24009665c13d.md) |

## SupportToolServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/support/fixPayStatus` | 内部支持工具：按订单类型修复支付状态 | `public_ignore_path` | `COMPLEX` | `xhy_user`, `zp_pay_notify` | [✨ LLM](docs/1fd4da037e204f32.md) |

## UserPointServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/userPoint/getPointRuleId` |  | `public_ignore_path` | `BRANCHED` | `xhy_global_score_config`, `xhy_point_relation` | [✨ LLM](docs/109e84842c649288.md) |
| `POST` | `/server/userPoint/addPointRelation` |  | `public_ignore_path` | `BRANCHED` | `xhy_point_relation` | [✨ LLM](docs/3b89976757ffe1cb.md) |
| `POST` | `/server/userPoint/clearPointRelation` |  | `public_ignore_path` | `BRANCHED` | `xhy_point_relation` | [✨ LLM](docs/97dd7cb69537782d.md) |
| `POST` | `/server/userPoint/addUserPoint` |  | `public_ignore_path` | `COMPLEX` | `xhy_global_score_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/5d917170d4594e6d.md) |

## UserServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/server/user/addUserIfNotPresent` |  | `public_ignore_path` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/d440f2910bcce29e.md) |
| `GET` | `/server/user/findById` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/1b6a14b71976ba52.md) |
| `GET` | `/server/user/findByMobiles` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/e5514d7b680dec1f.md) |
| `GET` | `/server/user/getChamber` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/0a1631689a392ad4.md) |
| `GET` | `/server/user/getExpertsByShId` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_info` ... | [✨ LLM](docs/7bb28941f050e5a7.md) |
| `GET` | `/server/user/getExpertReviewsByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_user`, `zp_expert_info` | [✨ LLM](docs/10fe6b17fca3b14b.md) |
| `GET` | `/server/user/getExpertInfoByUserId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_expert_info` | [✨ LLM](docs/88bb5de03c493351.md) |
| `GET` | `/server/user/getByIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/2d20460e466facdd.md) |
| `GET` | `/server/user/findLoginByUserId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_login` | [✨ LLM](docs/8a7b420cf0534726.md) |
| `GET` | `/server/user/findLoginByOpenId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_login` | [✨ LLM](docs/dfaa723043a47315.md) |
| `GET` | `/server/user/checkIsCompanyAdmin` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` | [✨ LLM](docs/22fa4086bbe2ace5.md) |
| `GET` | `/server/user/getByCompanyId` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/bb221377a10be3fb.md) |

## VoteRosterServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/voteRoster/info` |  | `public_ignore_path` | `COMPLEX` | `xhy_company`, `xhy_election`, `xhy_election_answer` ... | [✨ LLM](docs/07237758df44d93d.md) |
| `POST` | `/server/voteRoster/adjust` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_election` ... | [✨ LLM](docs/7fe4fddf22648abb.md) |

## VoteServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/vote/finalComment/infoByGroupId` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/41cdd34a379ecca7.md) |
| `POST` | `/server/vote/finalComment/launch` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_meeting_seat` ... | [✨ LLM](docs/6638bdd351d8b4c7.md) |
| `GET` | `/server/vote/finalComment/voteUsers` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_vote`, `zp_vote_user` | [✨ LLM](docs/ffb0592d607b57b3.md) |
| `POST` | `/server/vote/finalComment/delete` |  | `public_ignore_path` | `COMPLEX` | `xhy_task`, `xhy_task_executor`, `xhy_vote_group` ... | [✨ LLM](docs/6436754ca127c560.md) |
| `POST` | `/server/vote/finalComment/archive` |  | `public_ignore_path` | `COMPLEX` | `xhy_task`, `xhy_task_executor`, `xhy_vote_group` | [✨ LLM](docs/e211ede80d094e42.md) |
| `GET` | `/server/vote/finalComment/groupInfos` |  | `public_ignore_path` | `BRANCHED` | `xhy_vote_group`, `zp_vote`, `zp_vote_user` | [✨ LLM](docs/d39da462ceb2ea24.md) |

## WechatWorkController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/wechatWork/getOauthUrl` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b3b52c5271495f66.md) |
| `ANY` | `/wechatWork/getuserinfo3rd` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/320315e835b44f57.md) |
| `GET` | `/wechatWork/getTicket` |  | `public_ignore_path` | `COMPLEX` | `zp_wechat_work` | [✨ LLM](docs/acb5daa9af05212f.md) |
| `GET` | `/wechatWork/getUserInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_classification`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/fa149fe5ba205d65.md) |
| `GET` | `/wechatWork/getTempAuthCodeUrl` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/0ccd698237a9143a.md) |
| `ANY` | `/wechatWork/auth` |  | `public_ignore_path` | `COMPLEX` | `zp_wechat_work` | [✨ LLM](docs/a1d7caa5e595f967.md) |
| `ANY` | `/wechatWork/syncMapping` |  | `public_ignore_path` | `COMPLEX` | `zp_login`, `zp_wechat_work`, `zp_wechat_work_mapping` ... | [✨ LLM](docs/a699199a9cea3df0.md) |
| `ANY` | `/wechatWork/syncExternalUsers` |  | `public_ignore_path` | `COMPLEX` | `zp_login`, `zp_wechat_work`, `zp_wechat_work_mapping` ... | [✨ LLM](docs/058adc8d89e5a531.md) |
| `ANY` | `/wechatWork/authCallBack` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/26a23f3fad926c68.md) |
| `ANY` | `/wechatWork/userCallback` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/81a8f677f485e7d2.md) |

## WxActivityController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/activity/list_by_categorySnV2` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_request_fee` ... | [✨ LLM](docs/7ad13bdc0c844e05.md) |
| `GET` | `/mina/wx/activity/list_by_categorySnV3` | 活动列表（双轨 VO） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_request_fee` ... | [✨ LLM](docs/6b5d5cd42aaa6efb.md) |
| `GET` | `/mina/wx/activity/getLatestActivity` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/076d335c08b1602a.md) |
| `GET` | `/mina/wx/activity/getHotActivity` | 热门活动 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_sign_request_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/63b90c66141b2790.md) |
| `GET` | `/mina/wx/activity/getHotActivityV3` | 热门活动（双轨 VO） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_sign_request_fee`, `xhy_sign_up_info` ... | [✨ LLM](docs/63d7fa5e35385753.md) |
| `GET` | `/mina/wx/activity/getTopLatestActivity` | 置顶 + 最新活动 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_request_fee` ... | [✨ LLM](docs/c9d3c5b1ea473e2e.md) |
| `GET` | `/mina/wx/activity/getTopLatestActivityV3` | 置顶 + 最新活动（双轨 VO） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_request_fee` ... | [✨ LLM](docs/9da4365c879d5436.md) |
| `GET` | `/mina/wx/activity/buttonStatus` | 获取活动报名状态 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/13d37d7af525da19.md) |
| `GET` | `/mina/wx/activity/{id}/detailV2` | 获取活动详情（老版 mina 兼容，5.5.0 起废弃） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_cert_audit` ... | [✨ LLM](docs/670d6e30619e72c9.md) |
| `GET` | `/mina/wx/activity/{id}/detailV3` | 获取活动详情（双轨 VO） | `mina_public_readonly` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_cert_audit` ... | [✨ LLM](docs/159cb17675edc8a9.md) |
| `GET` | `/mina/wx/activity/canHandSign` | 获取当前是否支持手签 | `mina_public_readonly` | `BRANCHED` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/5056d4015335908b.md) |
| `GET` | `/mina/wx/activity/collect/info` | 活动现场收款信息 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/fcb999b768ad8af5.md) |
| `GET` | `/mina/wx/activity/getSimpleActivityDetail` | 获取简易活动详情（老版 mina 兼容，5.5.0 起废弃） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_activity_info`, `xhy_point_relation` ... | [✨ LLM](docs/c41500b4606ba722.md) |
| `GET` | `/mina/wx/activity/getSimpleActivityDetailV3` | 获取简易活动详情（轻量，仅免责声明等） | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_activity`, `xhy_activity_info` | [✨ LLM](docs/b75e501500a41715.md) |
| `GET` | `/mina/wx/activity/getPrizeUserInfo` | 获奖信息 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_activity_prize`, `zp_activity_prize_user` | [✨ LLM](docs/cb6534c2284d0ee3.md) |
| `GET` | `/mina/wx/activity/getUserPrizeInfo` | 用户获奖信息--可中多个奖 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_activity_prize`, `zp_activity_prize_user` | [✨ LLM](docs/81e02ad5a2a70766.md) |
| `GET` | `/mina/wx/activity/prize/receive` | 领取奖品 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_activity_prize_user` | [✨ LLM](docs/af390fc0eaa7e0ce.md) |
| `GET` | `/mina/wx/activity/receivePrize` | 领取奖品 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_activity_prize`, `zp_activity_prize_user` | [✨ LLM](docs/af6e85ada67f0c95.md) |
| `GET` | `/mina/wx/activity/category_list` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/f60e51bbedfbd13d.md) |
| `GET` | `/mina/wx/activity/donate_list` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user`, `zp_activity_donate` | [✨ LLM](docs/465e042947558e52.md) |
| `GET` | `/mina/wx/activity/agenda_list` |  | `mina_public_readonly` | `SIMPLE_CRUD` | `zp_activity_agenda` | [✨ LLM](docs/cdee797b91d0121b.md) |
| `GET` | `/mina/wx/activity/partyActivity` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/fc5ddb1c6171e4a5.md) |
| `GET` | `/mina/wx/activity/partyActivityV3` | 党建活动列表（双轨 VO） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info` | [✨ LLM](docs/a713e1d2cac19aa7.md) |
| `GET` | `/mina/wx/activity/groupList` | 赛事分组列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_group` | [✨ LLM](docs/0c91433e48b3414c.md) |
| `GET` | `/mina/wx/activity/tagList` | 活动身份/赛事身份列表 type- 2活动身份 3赛事身份 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_activity`, `zp_activity_tag` | [✨ LLM](docs/1be4294587f6d296.md) |
| `GET` | `/mina/wx/activity/getGroupByIdCard` | 根据身份证获取赛事组别 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_activity`, `xhy_sign_up_group`, `xhy_sign_up_info` | [✨ LLM](docs/0cf50d859523155f.md) |
| `GET` | `/mina/wx/activity/getActivityRoundInfoList` | 获取活动赛事某个分组的轮次信息 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_activity_round_info` | [✨ LLM](docs/343acf6d9b31df42.md) |
| `GET` | `/mina/wx/activity/getActivityMatchTableList` | 获取活动赛事对阵表列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_activity_round_info`, `xhy_activity_round_table`, `xhy_activity_round_table_user` | [✨ LLM](docs/c1994477186d67a1.md) |
| `GET` | `/mina/wx/activity/agendaUsers` | 赛事成绩列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity_round_info`, `xhy_activity_round_table`, `xhy_activity_round_table_user` ... | [✨ LLM](docs/38a9cabc3e722f81.md) |
| `GET` | `/mina/wx/activity/getAddFeeRequiredConfig` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_sign_up_info` | [✨ LLM](docs/ddfbca9b47f3500f.md) |

## WxActivityExpertContractController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/signUp/activityExpertContractContext` | 获取活动专家劳务合同 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_labor_contract_template`, `xhy_sign_up_expert`, `xhy_sign_up_info` ... | [✨ LLM](docs/e3fe9ccf04bcd4a4.md) |
| `POST` | `/mina/wx/signUp/signActivityExpertContract` | 签署活动专家劳务合同 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_labor_contract_template`, `xhy_sign_up_expert`, `xhy_sign_up_info` ... | [✨ LLM](docs/d6e17ce536c526b4.md) |

## WxActivityExpertInvoiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/signUp/activityExpertInvoiceContext` | 获取活动专家劳务代开确认信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_sign_up_expert`, `xhy_sign_up_info` ... | [✨ LLM](docs/db0bcc8e72aaf599.md) |
| `POST` | `/mina/wx/signUp/createActivityExpertInvoiceAgency` | 幂等创建活动专家劳务代开记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/d0dce81f1ea52fcd.md) |

## WxActivityUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/activity_user/getDiscount` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/b546b1956a0653a9.md) |
| `GET` | `/mina/wx/activity_user/configsWithAgenda` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_activity_agenda` | [✨ LLM](docs/287451ceb5713f19.md) |
| `GET` | `/mina/wx/activity_user/list_v2` | 获取活动列表人员 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/aa7d8150e72fddc1.md) |
| `GET` | `/mina/wx/activity_user/condition` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_request_pre`, `xhy_sign_up_user` | [✨ LLM](docs/88107148a7cf79f0.md) |
| `POST` | `/mina/wx/activity_user/cancelRegistration` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/b839ef0c6a48fda2.md) |
| `POST` | `/mina/wx/activity_user/cancelRegistration_new` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/2f9f6a4223692939.md) |
| `POST` | `/mina/wx/activity_user/cancelRegistrationAll` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_fee_type` ... | [✨ LLM](docs/b2106761491b7e47.md) |
| `POST` | `/mina/wx/activity_user/sign` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/85b27dc18870e63c.md) |
| `POST` | `/mina/wx/activity_user/signBatch` | 现场多人报名：按报名单代签（本人报名单不签） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_global_score_config` ... | [✨ LLM](docs/46be62a41e629cb7.md) |
| `GET` | `/mina/wx/activity_user/checkRecord` | 签到记录 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_check_record` | [✨ LLM](docs/0d366dfd3c72591f.md) |
| `POST` | `/mina/wx/activity_user/checkIn` | 签到打卡（扫打卡码，免签名免提交，可重复） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_point_relation` ... | [✨ LLM](docs/2ca4a8e17a3b3052.md) |
| `POST` | `/mina/wx/activity_user/signOut` | 活动签退 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_check_record`, `xhy_point_relation` ... | [✨ LLM](docs/e2bddc0adf8dedd5.md) |
| `POST` | `/mina/wx/activity_user/draw` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_user` | [✨ LLM](docs/a9846fa109c29f1d.md) |
| `POST` | `/mina/wx/activity_user/multipartRegistration` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/e7ff1bbfc0c8da84.md) |
| `POST` | `/mina/wx/activity_user/registration` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/eefffd845a552029.md) |
| `GET` | `/mina/wx/activity_user/pass` |  | `public_ignore_path` | `COMPLEX` | `xhy_activity`, `xhy_company_employee_permission`, `xhy_form_answer` ... | [✨ LLM](docs/e40aba2c05f7cd65.md) |
| `GET` | `/mina/wx/activity_user/agentList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user` | [✨ LLM](docs/b77393f945343be3.md) |
| `GET` | `/mina/wx/activity_user/activityRegisters` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/15d29ca4f6067339.md) |
| `GET` | `/mina/wx/activity_user/canUse` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ba46d8b038f465f4.md) |
| `GET` | `/mina/wx/activity_user/getCompanyList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `zp_organization_job` | [✨ LLM](docs/816ec7733346d697.md) |
| `GET` | `/mina/wx/activity_user/getCompanyDelegated` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_user` | [✨ LLM](docs/8ba3825f6b82dabc.md) |
| `GET` | `/mina/wx/activity_user/getMemberIdByCompanyName` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member` | [✨ LLM](docs/96a62bf1533fb27e.md) |
| `GET` | `/mina/wx/activity_user/getIsMemberForActivity` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/f535e215bb1f1f71.md) |
| `GET` | `/mina/wx/activity_user/myRegistration` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/0b912a04b14be2ab.md) |
| `POST` | `/mina/wx/activity_user/addIntendedUser` | 增加意向报名用户 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/e968d4f38879dce7.md) |
| `GET` | `/mina/wx/activity_user/jumpInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/2bf96a17939986ab.md) |
| `GET` | `/mina/wx/activity_user/getThirdAuthToken` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_open_account` | [✨ LLM](docs/bd379fe0446b1edb.md) |
| `GET` | `/mina/wx/activity_user/searchSignUpUser` | 查询报名人员 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/4d20952fa0dad9b6.md) |

## WxAiBotController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/aiBot/appDetail` | 应用详情（自建agent后返回租户配置摘要） | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_ai_agent_config` | [✨ LLM](docs/0d4c2dfa2c2c021a.md) |
| `GET` | `/mina/wx/aiBot/floatInfo` | 悬浮球轻量数据 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_ai_agent_config` | [✨ LLM](docs/84bbeae635b11728.md) |
| `GET` | `/mina/wx/aiBot/config` | 根据ticket换取aiBot会话配置 | `public_ignore_path` | `COMPLEX` | `xhy_ai_agent_config`, `xhy_user` | [✨ LLM](docs/e62040656f4a7fce.md) |

## WxAlbumController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/album/listV2` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/d5a089bf6422c77d.md) |
| `GET` | `/mina/wx/album/getPhotoOrVideoList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/9c59f0940f59e68f.md) |
| `GET` | `/mina/wx/album/{id}/detail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/218a2acbfe2da098.md) |
| `GET` | `/mina/wx/album/next` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_album`, `zp_album_photo` | [✨ LLM](docs/5003499b3d1d32d7.md) |
| `GET` | `/mina/wx/album/getAlbumTypeList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_album` | [✨ LLM](docs/ed4f7d1dbbfe7d8c.md) |
| `POST` | `/mina/wx/album/deletePhoto` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_user`, `zp_album` ... | [✨ LLM](docs/94e087da2f07a5ab.md) |
| `POST` | `/mina/wx/album/addPhoto` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_user`, `zp_album` ... | [✨ LLM](docs/117b943a96240cc4.md) |
| `GET` | `/mina/wx/album/getPhotoList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_album_photo` | [✨ LLM](docs/fd57001ef753f37f.md) |

## WxApplyTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/apply/template/applyEnableTemplates` | 当前用户可发起的申请中心模板 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_apply_template` | [✨ LLM](docs/e760eb82848d065d.md) |

## WxBanquetController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/banquet/getResourceGroupUsers` | 资源组宾客查询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_sign_up_user`, `xhy_sign_user_tag` ... | [✨ LLM](docs/8006336377030f3c.md) |
| `GET` | `/mina/banquet/getResourceGroups` | 资源组列表查询 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_activity_resource_group` | [✨ LLM](docs/f6311539b7dbf9fd.md) |
| `GET` | `/mina/banquet/tableUsers` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_sign_up_user`, `xhy_sign_user_tag` ... | [✨ LLM](docs/7b11113af1b3340a.md) |

## WxBizCardController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/bizCard/exchangeApply` | 申请交换名片 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_biz_card_exchange`, `xhy_user`, `xhy_user_message` ... | [✨ LLM](docs/98fdf7dbb54e8abf.md) |
| `POST` | `/mina/wx/bizCard/exchangeAudit` | 名片交换审核 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_biz_card_exchange`, `xhy_biz_card_holder`, `xhy_user` ... | [✨ LLM](docs/5fc22efdae6afff2.md) |
| `GET` | `/mina/wx/bizCard/applyExchangeInfo` | 名片申请交换信息 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_biz_card_exchange`, `xhy_user` | [✨ LLM](docs/0b0060c890458b2c.md) |

## WxCertAuditController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/certAudit/list` | 获取用户可上传编辑的证书列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cert_audit`, `xhy_form`, `xhy_process_template` ... | [✨ LLM](docs/25ca29217653ea3b.md) |
| `GET` | `/mina/wx/certAudit/certFields` | 获取证书字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/229d4c116c773082.md) |

## WxCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/cert/certList` | 可上传的证书列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_cert_audit`, `zp_cert` | [✨ LLM](docs/b67a962e3df33d17.md) |
| `GET` | `/mina/wx/cert/memberCerts` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/962d94c9908257b3.md) |
| `GET` | `/mina/wx/cert/memberCertList` | 查询所有证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `zp_cert` ... | [✨ LLM](docs/82bdedaee55c6b5a.md) |
| `POST` | `/mina/wx/cert/createMemberCert` | 添加会员证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/0548045e228e55b9.md) |
| `POST` | `/mina/wx/cert/disposeMemberCertPreview` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/4e2903ded68db108.md) |
| `POST` | `/mina/wx/cert/deleteMemberCert` | 删除会员证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/65b61e5bd7ae9020.md) |
| `POST` | `/mina/wx/cert/deleteMemberCerts` | 批量删除会员证书 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/defdeff1131454b4.md) |
| `POST` | `/mina/wx/cert/updateMemberCert` | 修改会员证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/2aacfc2c16fddfd8.md) |
| `POST` | `/mina/wx/cert/saveCertImg` | 保存证书图片 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/ef37df1399e98022.md) |
| `GET` | `/mina/wx/cert/genCertQrCode` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber`, `zp_member_cert` | [✨ LLM](docs/1f3663a7474f10fe.md) |
| `GET` | `/mina/wx/cert/getCertLevelInfo` | 根据身份证号获取证书等级 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cert_audit`, `xhy_form_field`, `zp_cert` ... | [✨ LLM](docs/3db22a0b8ea3c01f.md) |
| `GET` | `/mina/wx/cert/searchCert` | 根据证书编号或者身份证号码获取搜索证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `zp_cert` ... | [✨ LLM](docs/8fa9fe727fa9bf8d.md) |
| `GET` | `/mina/wx/cert/enableSearchList` | 可搜索的证书模版/分类 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_field_search_condition` | [✨ LLM](docs/f17dc30d6652ad84.md) |
| `GET` | `/mina/wx/cert/cert/conditions` | 获取证书/分类已配置的搜索条件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/55d7fa7ae14e8f1c.md) |
| `POST` | `/mina/wx/cert/searchByCondition` | 动态条件搜索证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/caa9aa30bfbe690e.md) |
| `POST` | `/mina/wx/cert/searchByClassification` | 根据证书分类配置的动态条件搜索证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cert_classification_field`, `xhy_field_search_condition`, `xhy_form_field` ... | [✨ LLM](docs/fd69b11de26a8927.md) |
| `GET` | `/mina/wx/cert/searchTemplateByClassification` | 根据证书分类获取证书模板 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/c8499066ac6718b2.md) |
| `POST` | `/mina/wx/cert/associateCertMobile` | 关联证书和手机号 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/802a21cf44640626.md) |
| `GET` | `/mina/wx/cert/getMcByUserId` | 我的证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/1838884289e1026a.md) |
| `GET` | `/mina/wx/cert/existTabs` | 可展示的证书类别 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `zp_cert`, `zp_login` ... | [✨ LLM](docs/16c6ac1052a6f452.md) |
| `GET` | `/mina/wx/cert/certDetailV2` | 证书详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/40dc993c8e223718.md) |
| `GET` | `/mina/wx/cert/outerCertDetail` | 外部查询的证书详情，即不显示隐藏的字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_cert_audit` ... | [✨ LLM](docs/edd5ad1a63872898.md) |
| `GET` | `/mina/wx/cert/permitDetail` | 会员证书列表单条记录的许可详情，用于证书编辑 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/968d8fd6af1119fe.md) |
| `GET` | `/mina/wx/cert/certImgData` | 获取生成电子档证书图片所需的数据 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/5b32e9d1d959c6c8.md) |
| `GET` | `/mina/wx/cert/judgeCertIsRedundant` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/106aee6be5a42db7.md) |
| `GET` | `/mina/wx/cert/getCertApplyStatus` | 获取证书申领状态 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_cert`, `zp_cert_page`, `zp_cert_page_content` ... | [✨ LLM](docs/93d6bdf7b5e7433e.md) |
| `GET` | `/mina/wx/cert/getCertApplyFee` | 获取待申领证书的费用 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/ebdb12c6cf5d559b.md) |
| `POST` | `/mina/wx/cert/freeApply` | 免费申领证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cert_apply`, `xhy_form_field`, `xhy_ship_address` ... | [✨ LLM](docs/d60bec5889a4ae54.md) |
| `GET` | `/mina/wx/cert/certMap` | 证书地图 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_cert`, `zp_member_cert`, `zp_member_cert_attach` | [✨ LLM](docs/b38316b07e9b44a8.md) |
| `GET` | `/mina/wx/cert/getRegionForCertMap` | 区域列表 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_member_cert`, `zp_member_cert_attach` | [✨ LLM](docs/cacf790e96604b04.md) |
| `GET` | `/mina/wx/cert/getCertLevelPages` | 获取证书等级对应的page | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/9fbecea8240119a7.md) |
| `GET` | `/mina/wx/cert/getMcByUserIdAndCertId` | 获取用户证书 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_cert`, `zp_member_cert` | [✨ LLM](docs/9bc5b393c38f9839.md) |
| `GET` | `/mina/wx/cert/applyRecords` | 证书申领记录 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_cert_apply`, `zp_member_cert`, `zp_pay_notify` | [✨ LLM](docs/3672a60d956a882e.md) |
| `GET` | `/mina/wx/cert/certPdf` | 获取证书pdf版 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_member_cert` | [✨ LLM](docs/edd0c7ceca47da3d.md) |
| `GET` | `/mina/wx/cert/permitList` | 证书许可列表，包含许可等级 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/66976b8529e1612a.md) |
| `GET` | `/mina/wx/cert/certDetail` | 证书详情 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/239f663d66601788.md) |
| `GET` | `/mina/wx/cert/certTemplateList` | 证书模板列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/ebbc327d538c0e2e.md) |
| `GET` | `/mina/wx/cert/getEffectiveMemberCert` | 获取有效的证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user`, `zp_cert`, `zp_member_cert` | [✨ LLM](docs/bf5e744c94cee32d.md) |

## WxChamberAuditController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/chamberAudit/createChamberAudit` | 提交审核 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_user`, `xhy_user_message` ... | [✨ LLM](docs/89b2fe230438574d.md) |
| `POST` | `/mina/wx/chamberAudit/updateIntroductionById` | 商会信息编辑 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/a9cb753259792f96.md) |
| `GET` | `/mina/wx/chamberAudit/detail` | 获取商会信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_chamber_branch` ... | [✨ LLM](docs/77fbb1fed6f747ce.md) |

## WxChamberBranchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/chamberBranch/list` | 获取入驻商会列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/b0c00b70d9b71c35.md) |
| `GET` | `/mina/wx/chamberBranch/companyInfoList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/a4d1310064c2d0c1.md) |
| `GET` | `/mina/wx/chamberBranch/getBranchClassList` | 获取入驻商会标签列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/557f29f00ea5c1a3.md) |

## WxChamberConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/chamberConfig/globalConfig` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/e8b4cfb765841e66.md) |
| `GET` | `/mina/wx/chamberConfig/formConfig` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/6bbc7f33c2f26d1f.md) |
| `GET` | `/mina/wx/chamberConfig/minaStyleConfig` |  | `mina_public_readonly` | `SIMPLE_CRUD` | `xhy_mina_style_config` | [✨ LLM](docs/a7124336529bbea6.md) |
| `GET` | `/mina/wx/chamberConfig/phoneListConfig` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_phone_list_config` | [✨ LLM](docs/05747123813adb64.md) |
| `GET` | `/mina/wx/chamberConfig/branchColumnConfig` | 分支机构栏目配置 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/c1040082d3879cf5.md) |

## WxChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/chamber/saveCache` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cache` | [✨ LLM](docs/5f2ecd3b3627295e.md) |
| `GET` | `/mina/wx/chamber/searchCache` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/0788ef581920b15c.md) |
| `POST` | `/mina/wx/chamber/removeCache` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_cache` | [✨ LLM](docs/03d182052d89daa9.md) |
| `GET` | `/mina/wx/chamber/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_global_config`, `xhy_mina_style_config` ... | [✨ LLM](docs/00b3d1b6a18d0977.md) |
| `GET` | `/mina/wx/chamber/allianceMembers` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/e9546617f751402a.md) |
| `GET` | `/mina/wx/chamber/chamberSetting` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/9f9be413a3effdd5.md) |
| `GET` | `/mina/wx/chamber/contact/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber_contact` | [✨ LLM](docs/53c3dde78f1f0818.md) |
| `GET` | `/mina/wx/chamber/getCorporateAccount` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_corporate_account` | [✨ LLM](docs/12f6e90d3c05f0ff.md) |

## WxChangeApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/changeApply/changeJob` | 会员等级变更申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/ab4944e52cca987f.md) |
| `POST` | `/mina/wx/changeApply/changeCompanyName` | 单位名称变更申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/e89c6c8eafd491af.md) |
| `POST` | `/mina/wx/changeApply/changeDelegateUser` | 单位会员代表人变更申请（同时更新用户信息） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/54f735ad53cc9209.md) |
| `POST` | `/mina/wx/changeApply/changeContactUsers` | 单位会员联络人变更申请（覆盖原本联络人信息） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/d661d284f890b4b7.md) |
| `POST` | `/mina/wx/changeApply/changeBranch` | 申请分支机构变更申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_change_apply` ... | [✨ LLM](docs/b3f7fe4a2d516a30.md) |
| `POST` | `/mina/wx/changeApply/getConfig` | 配置信息 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_change_apply_config` | [✨ LLM](docs/47506e0ed64d5bee.md) |
| `GET` | `/mina/wx/changeApply/detail` | 变更申请详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_change_apply`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/19c485d9359c0c4a.md) |
| `GET` | `/mina/wx/changeApply/myList` | 我的会员变更申请记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_change_apply`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/7ba484de8d4788b4.md) |
| `GET` | `/mina/wx/changeApply/todoStatus` | 我的变更申请待办状态（是否存在待缴费节点） | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_change_apply`, `xhy_process`, `xhy_process_node` | [✨ LLM](docs/7d7d18dcc752938c.md) |
| `POST` | `/mina/wx/changeApply/cancel` | 取消变更申请（仅审核中、未支付时允许） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_change_apply`, `xhy_process`, `zp_pay_notify` | [✨ LLM](docs/582c5db8420eab5f.md) |
| `GET` | `/mina/wx/changeApply/payInfo` | 获取会员等级变更缴费节点信息（动态金额） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_change_apply`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/7e2a552485673727.md) |
| `GET` | `/mina/wx/changeApply/getApplyDoc` | 下载会员等级变更申请表（会员信息+目标等级，复用入会申请表模板） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/0e6064480e9c6b87.md) |
| `POST` | `/mina/wx/changeApply/getDelegateApplyDoc` | 下载更换代表人申请表（已入库会员资料+本次填写的代表人） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/103b4c35fca74cc9.md) |
| `POST` | `/mina/wx/changeApply/getContactApplyDoc` | 下载更换联络人申请表（已入库会员资料+本次填写的联络人） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form` ... | [✨ LLM](docs/8bc9c3980da2fac9.md) |

## WxClassHourController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/classHour/applyConfig` | 学时累计证书申请配置（须同时配置学时证书模板与添加证书申请流程） | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_cert_audit`, `xhy_global_config` | [✨ LLM](docs/a18137e9a73a6540.md) |
| `POST` | `/mina/wx/classHour/stashApplyIds` | 暂存本次勾选的学时 id（跳转证书申请前调用） | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/118a7f3372f49740.md) |
| `GET` | `/mina/wx/classHour/consumeApplyIds` | 读取并清除暂存的学时 id | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/eb89c5ce581a051b.md) |
| `GET` | `/mina/wx/classHour/list` | 我的学时列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_member_class_hour` | [✨ LLM](docs/87c283878b186b8b.md) |
| `GET` | `/mina/wx/classHour/sum` | 我的可用学时合计 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_member_class_hour` | [✨ LLM](docs/9d485ca32619376b.md) |

## WxClassificationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/classification/getList` | 获取分支机构分类标签 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/64298ec48817a9e0.md) |

## WxCommentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/comment/list` |  | `mina_public_readonly` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/5228d157fafe4cf4.md) |
| `POST` | `/mina/comment/create` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_score_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/b460898a971d52a6.md) |
| `POST` | `/mina/comment/delete` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_comment` | [✨ LLM](docs/5fe8155ab2906098.md) |

## WxCommitteeFollowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/committeeFollow/follow` | 关注专委会 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/bd8f36334f85dd2c.md) |
| `POST` | `/mina/wx/committeeFollow/unfollow` | 取消关注专委会 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/b7b906f7d83c8a12.md) |
| `GET` | `/mina/wx/committeeFollow/status` | 当前会籍对某个专委会的关注状态 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/a9f41164432ffed6.md) |
| `GET` | `/mina/wx/committeeFollow/followedIds` | 当前会籍已关注的专委会 id | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` ... | [✨ LLM](docs/eab505becc0a0686.md) |
| `GET` | `/mina/wx/committeeFollow/myList` | 我关注的专委会 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` ... | [✨ LLM](docs/f703438dda4cd68d.md) |

## WxCompanyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/company/companyList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/6785e2f4fc1a5692.md) |
| `GET` | `/mina/wx/company/registerFields` | 获取单位注册字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/fa0dd8052080f185.md) |
| `POST` | `/mina/wx/company/register/commit` | 提交单位注册信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/4630187251e44fbb.md) |

## WxCompanyShowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/companyShow/serviceTypes` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_member_service_type` | [✨ LLM](docs/607fc9505ce2f41e.md) |
| `GET` | `/mina/wx/companyShow/list` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_article_interactive`, `zp_company_show` | [✨ LLM](docs/53728f0f30dd3f07.md) |
| `POST` | `/mina/wx/companyShow/create` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_company_show` | [✨ LLM](docs/337110f7b616718b.md) |
| `GET` | `/mina/wx/companyShow/detail` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_company_show` | [✨ LLM](docs/ce4488438755baa7.md) |
| `GET` | `/mina/wx/companyShow/getTypeWithUsed` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_company_show` | [✨ LLM](docs/a09c2c104dcdd96f.md) |

## WxContinueEducationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/continueEducation/list` | 获取继续教育列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_continue_education` | [✨ LLM](docs/233d183c89375216.md) |
| `GET` | `/mina/wx/continueEducation/detail` | 获取继续教育详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_point_relation` ... | [✨ LLM](docs/54dbc546d713a27b.md) |
| `GET` | `/mina/wx/continueEducation/packageList` | 套餐列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_training_package` | [✨ LLM](docs/42194792ea9d60fe.md) |
| `GET` | `/mina/wx/continueEducation/packageDetail` | 套餐详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_fee`, `xhy_training_package` ... | [✨ LLM](docs/f20304ca60f934d2.md) |
| `GET` | `/mina/wx/continueEducation/courseDetail` | 获取课程详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_fee` ... | [✨ LLM](docs/6dfccd408a7fb3f3.md) |
| `GET` | `/mina/wx/continueEducation/getSignPackage` | 获取报名的套餐 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_point_relation` ... | [✨ LLM](docs/b8bf9fb98e9660ec.md) |
| `GET` | `/mina/wx/continueEducation/partakeExamination` | 参与考试，获取考试题目 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_continue_education`, `xhy_examination_resit` ... | [✨ LLM](docs/a120028916d47374.md) |

## WxCosInfoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/CosInfo/insertCosInfo` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_cos_info`, `zp_cos_video` | [✨ LLM](docs/a2eb9d8da7be50ee.md) |
| `GET` | `/mina/wx/CosInfo/getFileName` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_cos_info` | [✨ LLM](docs/6800f47da78bed92.md) |

## WxDailyAnswerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/dailyAnswer/detail` | 当前登录人每日答题详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/65fa292cef39a275.md) |
| `GET` | `/mina/wx/dailyAnswer/description` | 答题规则 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_setting` | [✨ LLM](docs/889a31f173f43721.md) |
| `GET` | `/mina/wx/dailyAnswer/userRank` | 个人排行 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_user`, `zp_examination_result` | [✨ LLM](docs/d3e95a9f52922d1a.md) |
| `GET` | `/mina/wx/dailyAnswer/userAnswerRecord` | 个人答题记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `zp_examination`, `zp_examination_result` | [✨ LLM](docs/528e8be25e32b173.md) |
| `GET` | `/mina/wx/dailyAnswer/regionRank` | 地区排行 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/6a13df4d6d831fdb.md) |

## WxDataSourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/dataSource/getDataList` | 获取数据列表 | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/494bb487acef1c8a.md) |
| `GET` | `/mina/wx/dataSource/getDataById` | 根据id获取数据名称 | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/8ff6e3df9d82fd6d.md) |
| `GET` | `/mina/wx/dataSource/cdnDomain` | 获取可用的cdn域名 | `mina_public_readonly` | `SIMPLE_CRUD` | - | [✨ LLM](docs/513178b6c4153bb2.md) |

## WxElectionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/election/detail` | 详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_options` ... | [✨ LLM](docs/2a6b2df4245fed24.md) |
| `GET` | `/mina/election/recordList` | 提交记录列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_election_commit_record` | [✨ LLM](docs/472499ccf2fbe69e.md) |
| `POST` | `/mina/election/commit` | 提交 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_election`, `xhy_election_answer`, `xhy_election_commit_record` ... | [✨ LLM](docs/cef4a8938f7342e0.md) |

## WxExaminationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/examination/list` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/b7de6fe21cd11b7f.md) |
| `GET` | `/mina/wx/examination/categoryList` | 考试分类列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_classification`, `zp_examination` | [✨ LLM](docs/be7247e976b6d02d.md) |
| `GET` | `/mina/wx/examination/getExaminationDetail` | 考试详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_sign_up_info`, `xhy_sign_up_request` ... | [✨ LLM](docs/1b9d4b796de550aa.md) |
| `GET` | `/mina/wx/examination/partakeExamination` | 参与考试，获取考试题目 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_questionnaire_answer` ... | [✨ LLM](docs/ce9fe227c53079b2.md) |
| `POST` | `/mina/wx/examination/commitQuestion` | 提交单个题目答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_questionnaire_answer`, `zp_examination`, `zp_examination_result` | [✨ LLM](docs/67b7ae625f81f9b8.md) |
| `POST` | `/mina/wx/examination/finishExamination` | 结束考试 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_global_score_config`, `xhy_member` ... | [✨ LLM](docs/1a12bfd442c0093e.md) |
| `POST` | `/mina/wx/examination/confirmResultSign` | 确认考试成绩签名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_user`, `zp_examination` ... | [✨ LLM](docs/b1b3bb3c5e403eec.md) |
| `GET` | `/mina/wx/examination/remainExamTimes` | 获取剩余可考试次数 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_sign_up_user` ... | [✨ LLM](docs/42a2b39b0420b37f.md) |
| `GET` | `/mina/wx/examination/resit/offlinePayCheck` | 获取是否有待审核的补考对公转账记录 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_examination_resit`, `zp_pay_notify` | [✨ LLM](docs/5989af02989324db.md) |
| `POST` | `/mina/wx/examination/resitFree` | 免费增加补考次数 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_examination_resit` ... | [✨ LLM](docs/c995386aaf56c9ff.md) |
| `GET` | `/mina/wx/examination/now` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/ab2dc62fae9b1527.md) |
| `GET` | `/mina/wx/examination/questionList` | 考试题目列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `zp_exam_paper_question`, `zp_examination` ... | [✨ LLM](docs/ed932db242a34154.md) |
| `POST` | `/mina/wx/examination/commitExamination` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_global_score_config` ... | [✨ LLM](docs/19edc6a27646a0e2.md) |
| `GET` | `/mina/wx/examination/detail` | 考试详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_cache`, `xhy_exercise`, `xhy_sign_up_info` ... | [✨ LLM](docs/fa4b501b17b0dae9.md) |

## WxExceptionLogController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/exception/log/save` | 记录异常日志 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exception_log` | [✨ LLM](docs/a905828c3d10b2d5.md) |

## WxExerciseController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/exercise/info` | 查询练习信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_record`, `xhy_question_exercise` ... | [✨ LLM](docs/5ceeecae0b1584de.md) |
| `GET` | `/mina/wx/exercise/questions` | 查询练习题目 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise_record`, `xhy_question_exercise`, `zp_questionnaire_options` ... | [✨ LLM](docs/aa310f64ae6471f6.md) |
| `POST` | `/mina/wx/exercise/saveExercise` | 提交练习答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise_record`, `xhy_exercise_wrong_question`, `xhy_question_exercise` ... | [✨ LLM](docs/21bea2234eedbe41.md) |

## WxExhibitionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/exhibition/detail` | 展会详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/c77b08edaf147db9.md) |
| `GET` | `/mina/exhibition/getActivitys` | 展会活动 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_activity`, `zp_exhibition` | [✨ LLM](docs/306855e0fef81152.md) |
| `GET` | `/mina/exhibition/getProducts` | 展会产品展示 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_product` | [✨ LLM](docs/dc4a1247ab366abf.md) |
| `POST` | `/mina/exhibition/getCompanyShows` | 某展会下的企业展示列表 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_company_show`, `zp_exhibition_company_show` | [✨ LLM](docs/8e3d0726641c8f36.md) |
| `GET` | `/mina/exhibition/checkCanAddProducts` | 判断当前登录人是否具有展会发布产品权限 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_point_relation` ... | [✨ LLM](docs/b4c7f4645ef10119.md) |
| `GET` | `/mina/exhibition/getSelectedProducts` | 获取展会选中的某单位的产品 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_product`, `zp_exhibition_product` | [✨ LLM](docs/e577daaef71afabf.md) |
| `POST` | `/mina/exhibition/addProducts` | 将商品加入展会 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_product`, `zp_exhibition_product` | [✨ LLM](docs/4ac2cd8e11de91ff.md) |

## WxExpertApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/expertApply/expertTags` | 专家分类 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/6fe5340c780dead7.md) |
| `GET` | `/mina/wx/expertApply/getApplyDescribeDetail` | 查找专家入会申请前言 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/ad723f145c399b82.md) |
| `GET` | `/mina/wx/expertApply/getExpertApply` | 查找申请信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_offer` ... | [✨ LLM](docs/40ece7dedc507b96.md) |
| `GET` | `/mina/wx/expertApply/records` | 查找申请记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_process`, `xhy_process_log`, `xhy_process_node` ... | [✨ LLM](docs/07d9fb23d053bc9a.md) |
| `GET` | `/mina/wx/expertApply/applyPageFields` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/a20361463626919a.md) |
| `GET` | `/mina/wx/expertApply/applyTypes` | 申请可选的专家类型 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_expert_apply_type` | [✨ LLM](docs/9dd4bbf52cea2b7e.md) |
| `GET` | `/mina/wx/expertApply/getExpertApplyAnswers` | 获取专家申请答案详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/97280f22b62f36a2.md) |
| `GET` | `/mina/wx/expertApply/getApplyConfig` | 查找申请字段 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/1d5dbd65539545ff.md) |
| `GET` | `/mina/wx/expertApply/getExpertApplyFields` | 专家字段重构后的 获取申请入库字段 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/e7b2abcb3590f5e6.md) |
| `GET` | `/mina/wx/expertApply/getApplyFields` | 专家字段重构后的 获取申请入库字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/a4e984a7c35b45a4.md) |
| `GET` | `/mina/wx/expertApply/applyFields` | 获取申请入库字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/d5e28293c0234dd7.md) |
| `POST` | `/mina/wx/expertApply/commit` | 专家申请入库 提交申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/5b6eeb691afa11ed.md) |
| `POST` | `/mina/wx/expertApply/getApplyDoc` | 获取申请表扫描件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_expert_apply_type` ... | [✨ LLM](docs/407b3fc6c23541f6.md) |
| `POST` | `/mina/wx/expertApply/expertApplySubmit` | 重构后的专家申请入库 提交申请 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/41dc5711062e9476.md) |
| `POST` | `/mina/wx/expertApply/submit` | 提交申请 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/d189c2a9f1b71a93.md) |
| `GET` | `/mina/wx/expertApply/revokeApply` | 撤回专家申请 申请人和管理员可操作 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_process`, `xhy_process_log` ... | [✨ LLM](docs/fa702c809b8c0a3f.md) |

## WxExpertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/expert/list` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_info` ... | [✨ LLM](docs/c806076038015d65.md) |
| `GET` | `/mina/wx/expert/expertPageFields` | 获取专家字段及其值 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_expert_apply_type` ... | [✨ LLM](docs/72922f9be7605de2.md) |
| `GET` | `/mina/wx/expert/detail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_expert_info` | [✨ LLM](docs/c6390dbef5bc41e9.md) |
| `POST` | `/mina/wx/expert/updateSingleFieldAns` | 修改单个表单字段答案 | `mina_bearer_or_legacy` | `COMPLEX` | `<unknown>`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/6173b7bda7486a0f.md) |
| `GET` | `/mina/wx/expert/guideList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/522a53a025a69421.md) |
| `GET` | `/mina/wx/expert/guideDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_user`, `zp_expert_guide` ... | [✨ LLM](docs/9722a0cbaf823f39.md) |
| `GET` | `/mina/wx/expert/showDirectoryFields` | 获取名录表头/详情字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/e1c4c843b6e6eeee.md) |
| `GET` | `/mina/wx/expert/searchDirectoryFields` | 获取名录搜索条件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/99377786afcb69ca.md) |
| `POST` | `/mina/wx/expert/getExpertDirectory` | 获取专家名录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_classification` ... | [✨ LLM](docs/f54b7005517c1ecd.md) |
| `GET` | `/mina/wx/expert/expertDirectoryDetail` | 专家名录详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/56b0e076e3a8673d.md) |
| `GET` | `/mina/wx/expert/getExpertDetail` | 获取专家默认字段及其值 小程序专家详情用 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/3e705228d826eaea.md) |
| `GET` | `/mina/wx/expert/expertFields` | 获取专家字段及其值 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/955ed79cf6404e7f.md) |

## WxExpertExtractController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/expertExtract/updateStatus` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_expert_extract_result`, `zp_expert_info` | [✨ LLM](docs/835dc2a5dc308f46.md) |
| `GET` | `/mina/wx/expertExtract/getDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_expert_extract_result`, `zp_expert_info` | [✨ LLM](docs/ad8b33f67ea1f759.md) |

## WxFormController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/form/list` | 根据主体ID和主体类型查找表单题目 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/e3c65ecc96c5579e.md) |
| `GET` | `/mina/wx/form/listWithPage` | 表单分页 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/6056e144f05e64f0.md) |
| `GET` | `/mina/wx/form/initQuestionAnswers` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/95d42bbc86126890.md) |
| `GET` | `/mina/wx/form/answerList` | 根据主体ID和主体类型查找某个用户答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/2e3aeb888ed543c7.md) |
| `GET` | `/mina/wx/form/answerPage` | 根据主体ID和主体类型查找答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/af444062d2ada555.md) |
| `GET` | `/mina/wx/form/{id}/getAnswerById` | 根据id用户答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/53f05f8415c37644.md) |
| `POST` | `/mina/wx/form/{id}/deleteAnswer` | 根据id删除用户答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/d79f9c2bdd2c64cd.md) |
| `GET` | `/mina/wx/form/{recordId}/getAnswerByRecordId` | 根据recordId用户答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/3e51df3cb2e43ae6.md) |
| `POST` | `/mina/wx/form/saveAnswers` | 保存答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/b97dd49cef50f4ad.md) |
| `GET` | `/mina/wx/form/getPageConfigList` | 获取表单页面tab配置 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/802fe4e09f476437.md) |

## WxFormV2Controller

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/form_new/pageList` | 获取表单页配置 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_form_page` | [✨ LLM](docs/d5a89f64bd620313.md) |
| `GET` | `/mina/wx/form_new/signTemplate` | 读取模板签署的承诺书模板 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/6183813c21e7e1b0.md) |
| `POST` | `/mina/wx/form_new/signCompose` | 合成模板签署的承诺书 PDF | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/039b9b7ded483699.md) |
| `GET` | `/mina/wx/form_new/listWithAnswer` | 表单带答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/225adaad7c2283bb.md) |
| `GET` | `/mina/wx/form_new/pageWithAnswer` | 表单页带答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/bbd488384834f24f.md) |
| `GET` | `/mina/wx/form_new/subFormAnswers` | 获取子表单答案 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/997de90d609db3c4.md) |
| `POST` | `/mina/wx/form_new/deleteAnswerById` | 删除单份表单答案 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_form_answer` | [✨ LLM](docs/9b2069d1d77a4110.md) |
| `POST` | `/mina/wx/form_new/savePageAnswers` | 保存单份答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/4f0d1c0a095b1082.md) |
| `POST` | `/mina/wx/form_new/reorderAnswers` | 重排多份表单答案顺序 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `zp_questionnaire` | [✨ LLM](docs/9766eae5a952ec4d.md) |
| `POST` | `/mina/wx/form_new/previewStatFields` | 预览统计字段计算结果（不落库） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/eee4e3d6fb356ea5.md) |
| `POST` | `/mina/wx/form_new/updateSingleFieldAns` | 修改单个表单字段答案 | `mina_bearer_or_legacy` | `COMPLEX` | `<unknown>`, `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/dcd71f766c9a1998.md) |
| `POST` | `/mina/wx/form_new/upsertSingleFieldAnswerByAnsId` | 通过answerId保存单个字段答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field` | [✨ LLM](docs/82c1c27a99b043ec.md) |
| `POST` | `/mina/wx/form_new/exportWordByAnswer` | 根据答案导出word | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/b98fa673568754ae.md) |
| `GET` | `/mina/wx/form_new/exportWord` | 导出单次提交答案word | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/4bddd3129840551a.md) |
| `GET` | `/mina/wx/form_new/listWithPage` | 表单分页 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/34fe7e7be82b71f7.md) |
| `GET` | `/mina/wx/form_new/bringFieldAnswers` | 根据手机号带出用户信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/2f31588f5f863f72.md) |
| `GET` | `/mina/wx/form_new/bringCompanyFieldAnswers` | 申报单位页按单位名称带出单位资料 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/39c9896c09cc0a0b.md) |
| `GET` | `/mina/wx/form_new/{recordId}/getAnswerByRecordId` | 根据recordId获取用户答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/93d279364b933941.md) |
| `POST` | `/mina/wx/form_new/savePageAnswer` | 保存答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/2826a4eaf60cbcfa.md) |
| `POST` | `/mina/wx/form_new/saveAnswers` | 保存答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/26913744a5cede22.md) |
| `GET` | `/mina/wx/form_new/getFieldInfo` | 获取单个字段详情 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/900492d74595659b.md) |
| `GET` | `/mina/wx/form_new/getLocationInfo` | 根据经纬度获取地址信息 | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/f88a53e137cc62d3.md) |

## WxForumCategoryController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/forum/category/list` | 获取所有板块分类 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/79e34828768fe486.md) |
| `GET` | `/mina/wx/forum/category/detail` | 获取板块分类详情 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_forum_category` | [✨ LLM](docs/236d4fc54ccb27e5.md) |

## WxForumReplyPostController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/forum/reply/list` | 获取主题帖回帖列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post`, `xhy_forum_topic_post` ... | [✨ LLM](docs/bf06b1bfff2772cf.md) |
| `GET` | `/mina/wx/forum/reply/hotList` | 获取点赞最多的热门回复 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_forum_like`, `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/c39b0ec61300c0e9.md) |
| `GET` | `/mina/wx/forum/reply/detail` | 获取回帖详情 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/ad221a35d9717216.md) |
| `POST` | `/mina/wx/forum/reply/create` | 创建回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` ... | [✨ LLM](docs/f0e79d90a25a4567.md) |
| `POST` | `/mina/wx/forum/reply/update` | 更新回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_user` | [✨ LLM](docs/39634b05bd354bd0.md) |
| `GET` | `/mina/wx/forum/reply/delete` | 删除回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/95543babbf974eb2.md) |
| `GET` | `/mina/wx/forum/reply/like` | 点赞回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post` | [✨ LLM](docs/dd84dcf9f5099d40.md) |
| `GET` | `/mina/wx/forum/reply/unlike` | 取消点赞回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_reply_post` | [✨ LLM](docs/8f4d6179ad388ae6.md) |
| `GET` | `/mina/wx/forum/reply/top` | 置顶回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/8174c02e07d09a5e.md) |
| `GET` | `/mina/wx/forum/reply/untop` | 取消置顶回帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_reply_post`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/28210bdad543a7c4.md) |

## WxForumTopicPostController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/forum/topic/list` | 根据板块获取主题帖 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_forum_like`, `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/1e989d4fb3fcadcb.md) |
| `GET` | `/mina/wx/forum/topic/detail` | 获取主题帖详情 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/946c3933d39d282e.md) |
| `POST` | `/mina/wx/forum/topic/create` | 创建主题帖 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_forum_topic_post` | [✨ LLM](docs/498a12ae70b542a9.md) |
| `POST` | `/mina/wx/forum/topic/update` | 更新主题帖 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/a6b5a6524822fb79.md) |
| `GET` | `/mina/wx/forum/topic/delete` | 删除主题帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_topic_post`, `xhy_user` | [✨ LLM](docs/4109202255b94f57.md) |
| `GET` | `/mina/wx/forum/topic/like` | 点赞主题帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_topic_post` | [✨ LLM](docs/356ccfe633812755.md) |
| `GET` | `/mina/wx/forum/topic/unlike` | 取消点赞主题帖 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_forum_like`, `xhy_forum_topic_post` | [✨ LLM](docs/d3e0441ac17462c6.md) |
| `GET` | `/mina/wx/forum/topic/top` | 置顶主题帖 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_forum_topic_post` | [✨ LLM](docs/d49b23c4836c6533.md) |
| `GET` | `/mina/wx/forum/topic/untop` | 取消置顶主题帖 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_forum_topic_post` | [✨ LLM](docs/751f97309e4cb637.md) |

## WxH5CacheController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/h5cache/getUrl` | 获取H5缓存URL | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b74f3bafbc3e5eaf.md) |
| `POST` | `/mina/wx/h5cache/setUrl` | 设置H5缓存URL | `mina_public_readonly` | `SIMPLE_CRUD` | - | [✨ LLM](docs/689480766cf8d0fc.md) |

## WxHomeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/search` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/18148d87f1cab780.md) |
| `GET` | `/mina/wx/searchAll` |  | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/aae824434b938a17.md) |
| `GET` | `/mina/wx/searchActivity` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_activity`, `xhy_mina_style_config`, `xhy_sign_up_info` | [✨ LLM](docs/995c618128c823ce.md) |
| `GET` | `/mina/wx/home_v6` | 首页 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_home_icon`, `xhy_member` ... | [✨ LLM](docs/3e7134198dbfecf6.md) |
| `GET` | `/mina/wx/home/activity` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_activity` | [✨ LLM](docs/a3f95e6a12afe97d.md) |
| `GET` | `/mina/wx/partyMembers` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/89da2641cd447587.md) |
| `GET` | `/mina/wx/partyMember/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user`, `zp_party_member` | [✨ LLM](docs/b1c512dea0a9e626.md) |
| `GET` | `/mina/wx/minaBox` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_mina_box`, `zp_mina_box_category` | [✨ LLM](docs/c9d9cd832bae47f2.md) |
| `GET` | `/mina/wx/minaBox_v2` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_mina_box`, `zp_mina_box_category` | [✨ LLM](docs/666c65fcc61df12d.md) |
| `GET` | `/mina/wx/adSpace` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_ad_space` | [✨ LLM](docs/658064eed8d1b118.md) |
| `GET` | `/mina/wx/adDetail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_ad_space` | [✨ LLM](docs/70674d1f3b48460d.md) |
| `GET` | `/mina/wx/iconList` |  | `mina_public_readonly` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_home_icon`, `xhy_member` ... | [✨ LLM](docs/23ba4f3f7fb48d5e.md) |
| `GET` | `/mina/wx/getToolbarPurview` | 获取专家申请工具栏权限 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/d0cadcc96b1eeb94.md) |
| `GET` | `/mina/wx/icon/getBindingCategorySn` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_home_icon` | [✨ LLM](docs/e3a6638554cf6f0e.md) |
| `GET` | `/mina/wx/allAreaMobileCode` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f64ac984c5f17150.md) |
| `GET` | `/mina/wx/branchCatalog/getTagList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/3dc2d81cc190d86a.md) |

## WxImageUploadController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx_image/up_image` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/23621b641b986e72.md) |

## WxInteractiveController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/interactive/addInteractive` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/d0d754622dbe8a6f.md) |
| `POST` | `/mina/wx/interactive/updateInteractive_new` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_score_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/db7225c4aa884bf7.md) |
| `GET` | `/mina/wx/interactive/getInteractiveMap` |  | `mina_public_readonly` | `BRANCHED` | `zp_article_interactive`, `zp_comment` | [✨ LLM](docs/323b403562b5a802.md) |

## WxInvoiceAgentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/invoiceAgent/personInfo` | 获取登录人信息 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/04f8994c15d1a45a.md) |
| `GET` | `/mina/wx/invoiceAgent/feeList` | 代开费用列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_invoice_agency` | [✨ LLM](docs/e874138babc7b8bd.md) |
| `POST` | `/mina/wx/invoiceAgent/loginTaxBureau` | 登录电子税务局,返回code为SMS,表示需要填写验证码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/1009f1173a8c3573.md) |
| `POST` | `/mina/wx/invoiceAgent/commitSmsCode` | 提交税局验证码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency` | [✨ LLM](docs/9db49b2259df5d17.md) |
| `POST` | `/mina/wx/invoiceAgent/syncInvoiceStatus` | 刷新开票状态 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/ba8046316d26d451.md) |
| `GET` | `/mina/wx/invoiceAgent/getAgencyDetail` | 获取代开申请单明细 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/c99e6de022724d67.md) |
| `POST` | `/mina/wx/invoiceAgent/applyAgency` | 提交代开申请单 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/4a4a3dcddb548623.md) |
| `POST` | `/mina/wx/invoiceAgent/confirmAgency` | 确认代开申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/f3746363dfca5b3e.md) |
| `GET` | `/mina/wx/invoiceAgent/getCurrentLoginLevel` | 获取当前登录等级 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/86eb07623051c6ba.md) |
| `POST` | `/mina/wx/invoiceAgent/createFaceAuthQrCode` | 获取人脸识别二维码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/6fb426052d662122.md) |
| `GET` | `/mina/wx/invoiceAgent/verifyFaceAuthQrCode` | 获取人脸识别结果 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/e71f3331dc776a2f.md) |
| `GET` | `/mina/wx/invoiceAgent/getPayCode` | 获取支付码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/c2fbe3dc5a5771d0.md) |
| `GET` | `/mina/wx/invoiceAgent/getPayResult` | 获取支付结果 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/23da50e1df45ce57.md) |
| `POST` | `/mina/wx/invoiceAgent/agencyInvoice` | 开具代开发票 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_invoice_agency`, `xhy_invoice_agency_setting`, `xhy_user` | [✨ LLM](docs/47aa229139a80bf9.md) |

## WxKnowledgeRaceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/knowledgeRace/getKnowledgeRaceList` | 获取知识竞赛列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_knowledge_race`, `xhy_knowledge_race_examination`, `xhy_user_knowledge_race_result` ... | [✨ LLM](docs/3d36d5966a3fcdc9.md) |
| `GET` | `/mina/wx/knowledgeRace/getKnowledgeRaceDetail` | 获取知识竞赛细节 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_knowledge_race` | [✨ LLM](docs/3136c69217eff7b4.md) |
| `GET` | `/mina/wx/knowledgeRace/getUserRaceResult` | 获取用户竞赛结果 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_knowledge_race_examination`, `xhy_user_knowledge_race_result` ... | [✨ LLM](docs/1bd516c2f8e488b3.md) |
| `POST` | `/mina/wx/knowledgeRace/commitAnswerBatch` | 提交考试答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_global_score_config` ... | [✨ LLM](docs/457b2bc092986228.md) |
| `POST` | `/mina/wx/knowledgeRace/finishExamination` | 结束知识竞赛单轮考试 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_global_score_config`, `xhy_knowledge_race` ... | [✨ LLM](docs/45a019ad0bb6fa83.md) |
| `GET` | `/mina/wx/knowledgeRace/rankList` | 排行榜 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_knowledge_race`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/3ddc100c2774fcd3.md) |
| `GET` | `/mina/wx/knowledgeRace/getUserRaceOrExaminationResult` | 获取当前用户的竞赛信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/08b56297686c9a68.md) |
| `GET` | `/mina/wx/knowledgeRace/getRaceExamList` | 获取知识竞赛的考试轮次列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_knowledge_race_examination`, `zp_examination`, `zp_examination_result` | [✨ LLM](docs/e9613af2eb2940f8.md) |

## WxMemberDepartApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/memberDepartApply/submit` | 提交退会申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_template` ... | [✨ LLM](docs/e5730c9eea0576f9.md) |
| `GET` | `/mina/wx/memberDepartApply/detail` | 退会申请详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/fc54a5bfb82a9682.md) |
| `GET` | `/mina/wx/memberDepartApply/currentDetail` | 当前进行中的退会申请详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/d9a004840f2c1e41.md) |
| `GET` | `/mina/wx/memberDepartApply/formConfig` | 退会申请表单配置 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_form`, `xhy_member_depart_apply_type` | [✨ LLM](docs/70792479d11c8739.md) |
| `GET` | `/mina/wx/memberDepartApply/homeDesc` | 退会申请前言/结语 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/5ed58e9e6a756724.md) |
| `GET` | `/mina/wx/memberDepartApply/exportWord` | 导出退会申请Word | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_apply_field` ... | [✨ LLM](docs/26c1b5d61d4f80cb.md) |

## WxMemberFeeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/member_fee/backPayInfo` | 往年会费缴费信息（本届历史年已缴/处理中/未缴） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/93d6f8dbcc063638.md) |
| `GET` | `/mina/wx/member_fee/applyPaymentInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/7ad06b2dedb52b4a.md) |
| `GET` | `/mina/wx/member_fee/renewalPaymentInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/45a4b52a39132708.md) |
| `POST` | `/mina/wx/member_fee/preOrder` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/2b7e691a477691d1.md) |
| `POST` | `/mina/wx/member_fee/offlinePay` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/7acbec9245959f4e.md) |
| `POST` | `/mina/wx/member_fee/freePay` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_login` | [✨ LLM](docs/0d2fc8156b95733c.md) |

## WxMemberGuideController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/member_guide/getList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/151621d20b731157.md) |
| `GET` | `/mina/wx/member_guide/tabs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_mina_style_config`, `zp_job` ... | [✨ LLM](docs/63ae8aeda515e0cc.md) |
| `GET` | `/mina/wx/member_guide/roles` | 获取有风采数据的职级列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_mina_style_config`, `zp_job` ... | [✨ LLM](docs/a4ff458dd8d995e6.md) |
| `GET` | `/mina/wx/member_guide/jobs` | 获取有风采数据的职务列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_mina_style_config`, `zp_job` ... | [✨ LLM](docs/0dbf34f910b8c49e.md) |
| `GET` | `/mina/wx/member_guide/memberGuides` | 会员风采列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/ad325068753242ea.md) |
| `GET` | `/mina/wx/member_guide/{id}/detail` |  | `mina_public_readonly` | `COMPLEX` | `xhy_user`, `zp_job`, `zp_member_guide` | [✨ LLM](docs/f5e471ca0b50c4a9.md) |

## WxMemberOfferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/memberOffer/branchShowList` | 公开分支任职风采，不使用通讯录权限 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/53423a1b89cab0f0.md) |
| `GET` | `/mina/wx/memberOffer/offerCardDetail` | 公开任职名片，仅返回配置允许展示的资料 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/122cbfcc254f0484.md) |
| `GET` | `/mina/wx/memberOffer/applyJobList` | 申请职务列表 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/303557098e32353a.md) |
| `GET` | `/mina/wx/memberOffer/applyPageFields` | 任职申请字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/c9527a3c923c07a5.md) |
| `GET` | `/mina/wx/memberOffer/getApplyById` | 根据applyId获取任职申请信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/210555f3923f618b.md) |
| `POST` | `/mina/wx/memberOffer/commit` | 提交任职申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/17fe5baeb2af58ca.md) |
| `POST` | `/mina/wx/memberOffer/uploadApplyScanResource` | 上传任职申请扫描件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/043b12447bf7c2ad.md) |
| `POST` | `/mina/wx/memberOffer/getApplyDoc` | 根据填写表单生成word | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/7e1a27827ec73724.md) |
| `GET` | `/mina/wx/memberOffer/getApplyDocByApplyId` | 根据申请id生成word | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/0043987843a91b07.md) |

## WxMemberServiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/member/service/consult` | 提交咨询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/85eba6f506118e4f.md) |
| `POST` | `/mina/member/service/consultCommit` | 提交咨询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/440ee38f01a64e74.md) |
| `POST` | `/mina/member/service/continueConsult` | 继续咨询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_process_group_user` ... | [✨ LLM](docs/07bbd03765925c05.md) |
| `POST` | `/mina/member/service/reply` | 回复 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_process_group_user` ... | [✨ LLM](docs/bb967bec5fda276c.md) |
| `POST` | `/mina/member/service/update` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_member_consult`, `zp_member_service` | [✨ LLM](docs/ce383afb600a921c.md) |
| `POST` | `/mina/member/service/delete` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/69a3306eb2026874.md) |
| `GET` | `/mina/member/service/services` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `zp_member_consult` ... | [✨ LLM](docs/a64f978b42fa8348.md) |
| `GET` | `/mina/member/service/myConsult` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_process_group`, `xhy_user` ... | [✨ LLM](docs/858d4809bbbcd77b.md) |
| `GET` | `/mina/member/service/consultDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/0bd35b7f6512b3f4.md) |
| `POST` | `/mina/member/service/score` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_member_consult` | [✨ LLM](docs/a7d9277e5b3587b7.md) |
| `GET` | `/mina/member/service/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_process_group`, `xhy_process_group_user` ... | [✨ LLM](docs/d0a2cc5e0b5fa943.md) |

## WxMemberSuggestController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/suggest/commit` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_member_suggest` | [✨ LLM](docs/f334d8d3ee42cfbb.md) |

## WxMemberSupplementController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/memberSupplement/pageFields` | 单位会员信息补录表单（单位/代表人/联络人，空表） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/bb0bff7bb3218efa.md) |
| `POST` | `/mina/wx/memberSupplement/commit` | 会员信息补录提交 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form`, `xhy_form_answer` ... | [✨ LLM](docs/ca9c45bd93bfc757.md) |
| `POST` | `/mina/wx/memberSupplement/getApplyDoc` | 下载会员信息补录申请表（已入库会员资料+页面正在填写的内容） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/a663fd04d42a386d.md) |

## WxMessageController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/message/{id}/read` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user_message`, `zp_member_consult` | [✨ LLM](docs/49c007bc4853401b.md) |
| `GET` | `/mina/wx/message/receiptMessages` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/19c64820d794fb69.md) |
| `GET` | `/mina/wx/message/messages` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_task`, `xhy_task_executor`, `xhy_user_message` ... | [✨ LLM](docs/953c94a089b185e0.md) |
| `GET` | `/mina/wx/message/receiptDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_meeting_seat`, `xhy_meeting_seat_layout` ... | [✨ LLM](docs/ab124bc5ed39e1cd.md) |
| `POST` | `/mina/wx/message/updateReceiptAttachment` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_receipt_message` | [✨ LLM](docs/ec8290ede33e19b9.md) |
| `POST` | `/mina/wx/message/deal` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/d5e1f5a42977626e.md) |
| `GET` | `/mina/wx/message/unReadCount` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_user_message` | [✨ LLM](docs/dbeb2f64bb1e2ce1.md) |

## WxModuleBannerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/banner/banners` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_module_banner` | [✨ LLM](docs/778e38dc0e569973.md) |

## WxMyInfoController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/my/needPop` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_sms_record` | [✨ LLM](docs/a5416c9ac6159f31.md) |
| `GET` | `/mina/wx/my/helpDoc` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/c8203b26975a76e4.md) |
| `GET` | `/mina/wx/my/listForMap` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_company_party`, `xhy_member` ... | [✨ LLM](docs/1191fd2d94cdf163.md) |
| `GET` | `/mina/wx/my/companyRegions` |  | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/63d5134773713311.md) |
| `GET` | `/mina/wx/my/userNatives` | 查找用户所有的籍贯信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/a2245dc6a723d773.md) |
| `GET` | `/mina/wx/my/memberRegions` | 查找会员所有的区域信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member` | [✨ LLM](docs/770465ff61708884.md) |
| `GET` | `/mina/wx/my/companyMap` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_company`, `xhy_member`, `zp_chamber_branch` | [✨ LLM](docs/09627e9fc0d269bf.md) |
| `GET` | `/mina/wx/my/nearestCompany` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/a78ac27e333970c6.md) |
| `GET` | `/mina/wx/my/branchList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/2775b6fdc4d7e427.md) |
| `GET` | `/mina/wx/my/offerBranchList` | 可申请任职机构列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/bb74c63fe13d0f12.md) |
| `GET` | `/mina/wx/my/memberApplyBranchList` | 入会申请可选所属列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `zp_chamber`, `zp_chamber_branch` | [✨ LLM](docs/ca886b5d7e4af5b9.md) |
| `GET` | `/mina/wx/my/listWithOutSettledChamber` | 获取不包含入驻商会的分支机构列表，分页 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_chamber_branch` | [✨ LLM](docs/de42badb1c4972bb.md) |
| `GET` | `/mina/wx/my/companyInfo` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/59a2a2742743f8e3.md) |
| `GET` | `/mina/wx/my/checkPaymentYear` | 校验用户是否缴纳了某个年度的会费 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_membership_payment` | [✨ LLM](docs/061a6e3a4b6fae08.md) |
| `GET` | `/mina/wx/my/userInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_company_employee_permission` ... | [✨ LLM](docs/85fe1e3f4148c544.md) |
| `GET` | `/mina/wx/my/getJobMembership` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/80df8f0eceb8618d.md) |
| `GET` | `/mina/wx/my/defaultMemberFeePayYears` | 会费缴纳默认年数及任职机构当前届截止时间（不满足按年可选规则时 payYears 为 1） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/728bf38c7f21a68f.md) |
| `GET` | `/mina/wx/my/getRecordByMemberId` | 根据会员id获取会费缴纳记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_membership_payment`, `zp_job`, `zp_role` | [✨ LLM](docs/80888e792dc7642f.md) |
| `POST` | `/mina/wx/my/improveSelfInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a06b2b74e85e60dd.md) |
| `GET` | `/mina/wx/my/needImprove` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/77ba1cd75841609c.md) |
| `GET` | `/mina/wx/my/memberNeedImprove` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/e20216a21f733777.md) |
| `POST` | `/mina/wx/my/updateBasicInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/5d4edadeb412dd24.md) |
| `GET` | `/mina/wx/my/getSelfInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/d6423df2a3207af4.md) |
| `GET` | `/mina/wx/my/notify/member_ship` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/0603bc2837b618d7.md) |
| `GET` | `/mina/wx/my/industryList` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/58eb8e60104f472d.md) |
| `GET` | `/mina/wx/my/industryTags` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_classification`, `zp_member_industry` | [✨ LLM](docs/e80aa7aac3ea99b2.md) |
| `GET` | `/mina/wx/my/memberTagTree` | 会员标签分组树（一级分组+二级标签，小程序名录用） | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_tag`, `xhy_tag_group` | [✨ LLM](docs/fce3804adc03ff0b.md) |
| `GET` | `/mina/wx/my/regionList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_phone_list_config` ... | [✨ LLM](docs/0cffa2a470c42527.md) |
| `GET` | `/mina/wx/my/provinceList` | 获取其他标签的按省分类的省份列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_phone_list_config` ... | [✨ LLM](docs/b31933360b1aef36.md) |
| `GET` | `/mina/wx/my/nativeList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_phone_list_config` ... | [✨ LLM](docs/2baa2219248e58a0.md) |
| `GET` | `/mina/wx/my/subRegionList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_member`, `xhy_user`, `zp_region_district` | [✨ LLM](docs/19c87570c13bd186.md) |
| `GET` | `/mina/wx/my/region/all` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/95d34ebfb516914b.md) |
| `GET` | `/mina/wx/my/my_activity_list` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/4d9b2636fd106522.md) |
| `POST` | `/mina/wx/my/updateAvatar` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/d53b50072202daab.md) |
| `POST` | `/mina/wx/my/updateIdPhoto` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/54844ad2a0b4a323.md) |
| `GET` | `/mina/wx/my/update_mobile_private` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/3668fa90a4c7389b.md) |
| `GET` | `/mina/wx/my/userArchivesList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_login`, `zp_user_archives` | [✨ LLM](docs/126bde0eacf47013.md) |
| `GET` | `/mina/wx/my/userDegreeListV2` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_point` ... | [✨ LLM](docs/8ab30d2e83051941.md) |
| `GET` | `/mina/wx/my/memberPoints` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_point` | [✨ LLM](docs/786a571312c8c0a0.md) |
| `GET` | `/mina/wx/my/getUserHonestyPointAndTags` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_honesty_user_tags`, `zp_honesty_wx_evaluate`, `zp_honesty_wx_tag` | [✨ LLM](docs/1e3434faa85df277.md) |
| `POST` | `/mina/wx/my/addUserHonestyPoint` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_honesty_user_tags`, `zp_honesty_wx_evaluate` | [✨ LLM](docs/84b0d0429d88877a.md) |
| `GET` | `/mina/wx/my/getWxHonestyTagList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_honesty_wx_tag` | [✨ LLM](docs/90bce17196ac56d4.md) |
| `GET` | `/mina/wx/my/orgJobs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `zp_job` ... | [✨ LLM](docs/a68ca4436b0265af.md) |
| `GET` | `/mina/wx/my/coverPhoneList` | 通讯录接口 --数据脱敏 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/a2cbc9d2a74fb93b.md) |
| `GET` | `/mina/wx/my/phoneListV2` | 通讯录接口 --数据脱敏 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/4cdad3db954c0ccf.md) |
| `GET` | `/mina/wx/my/getMobileWithAuth` | 获取脱敏的手机号 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_biz_card_holder`, `xhy_company_employee_permission`, `xhy_member` ... | [✨ LLM](docs/17b75f2a7c699562.md) |
| `GET` | `/mina/wx/my/cardShareKey` | 获取递名片的秘钥 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_login` | [✨ LLM](docs/9783258f15791641.md) |
| `GET` | `/mina/wx/my/memberBranch` | 通讯录分支机构（存在会员数据） | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_member`, `xhy_member_offer`, `zp_chamber_branch` | [✨ LLM](docs/27a9d5578205adfc.md) |
| `GET` | `/mina/wx/my/jobList` | 通讯录职务（存在会员数据） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `zp_job` | [✨ LLM](docs/995907502a9a2e2f.md) |
| `GET` | `/mina/wx/my/notifyList` | 订单列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_membership_payment`, `xhy_process_node` ... | [✨ LLM](docs/128e24807c438110.md) |
| `POST` | `/mina/wx/my/uploadPayTicket` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_user` ... | [✨ LLM](docs/9efc8dfbcc5d6d8d.md) |
| `GET` | `/mina/wx/my/userRelations` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/6de4d9f73e44ed13.md) |
| `GET` | `/mina/wx/my/levelUpJobs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/44e8399ac930f6a3.md) |
| `GET` | `/mina/wx/my/attends` | 我的参与和我的发布 type 1 : 参与 2 发布，status 1 待参与 2 进行中 3 已参与 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_continue_education`, `xhy_user_attend`, `zp_examination` ... | [✨ LLM](docs/d424b2cb0425b726.md) |
| `GET` | `/mina/wx/my/attendYearReport` | 会员动态年度报告（按年、按类型计数） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_apply`, `xhy_member_offer` ... | [✨ LLM](docs/b9e9295438ceae74.md) |
| `GET` | `/mina/wx/my/userAttendList` | 会员动态列表，year 为空查全部，有值按自然年 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_continue_education`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/cf3bcbe5f8c7634b.md) |

## WxOaApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/process/form/getMyApply` | 我的申请列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_oa_apply`, `xhy_oa_template`, `xhy_process` ... | [✨ LLM](docs/02403fcd06465dee.md) |
| `GET` | `/mina/process/form/getMyTodo` | 我的待办列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member_offer`, `xhy_oa_apply` ... | [✨ LLM](docs/c3eb194fe8ce60d5.md) |
| `GET` | `/mina/process/form/countMyTodo` | 我的待办数量 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member_offer`, `xhy_oa_apply` ... | [✨ LLM](docs/f734217b13b850db.md) |
| `GET` | `/mina/process/form/searchProcessLogs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/70fa17c83ef42395.md) |
| `GET` | `/mina/process/form/list` | 上线的流程表单 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_admin`, `xhy_oa_template`, `xhy_user` | [✨ LLM](docs/54e62bc5e2fc9a87.md) |
| `GET` | `/mina/process/form/applyDetail` | 表单详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/ba7efd098e0f7125.md) |
| `POST` | `/mina/process/form/submit` | 表单提交 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/d55aaee0541c80b4.md) |
| `POST` | `/mina/process/form/reSubmit` | 表单重新提交 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/e605a5d540f2061a.md) |
| `POST` | `/mina/process/form/cancel` | 表单撤销 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_oa_apply`, `xhy_process` | [✨ LLM](docs/5f9d0c23430de858.md) |
| `POST` | `/mina/process/form/audit` | 流程审批 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/e9db7eb93ebbe0f3.md) |

## WxOfficialLetterController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/officialLetter/findByMemberApply` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/4b0a43438016e087.md) |
| `GET` | `/mina/wx/officialLetter/findByType` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_official_letter` | [✨ LLM](docs/31d4419cc5411313.md) |
| `GET` | `/mina/wx/officialLetter/findMemberFeeOfficialLetter` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/92d36c786610f883.md) |

## WxOnlineClassroomController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/onlineClassroom/list` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_article_interactive`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/155736e27ec9cbec.md) |
| `GET` | `/mina/onlineClassroom/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `zp_article_interactive`, `zp_online_classroom` | [✨ LLM](docs/e077506916135f94.md) |
| `POST` | `/mina/onlineClassroom/addClassHours` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_score_config`, `xhy_member`, `xhy_member_class_hour` ... | [✨ LLM](docs/fbdb0c142aed2f9e.md) |

## WxPayController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/pay/companyBusiness` | 获取单位的工商信息 | `public_ignore_path` | `COMPLEX` | `xhy_company_business` | [✨ LLM](docs/ecda3f0e1e682e98.md) |
| `GET` | `/mina/wx/pay/checkInvoiceHeader` | 校验发票抬头税号 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/7564dd8b02836ef6.md) |
| `GET` | `/mina/wx/pay/invoiceInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/b4e790e98097a48f.md) |
| `POST` | `/mina/wx/pay/saveInvoiceInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_chamber_order`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/d6c9c64f87a0923e.md) |
| `GET` | `/mina/wx/pay/paySetting` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_pay_invoice_setting` | [✨ LLM](docs/1f2e138dbdbe94db.md) |
| `POST` | `/mina/wx/pay/offlinePay` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_form_answer` ... | [✨ LLM](docs/675801d131608571.md) |
| `POST` | `/mina/wx/pay/preOrder` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/12900bae579acf5d.md) |
| `POST` | `/mina/wx/pay/freePay` |  | `mina_bearer_or_legacy` | `BRANCHED` | `zp_login` | [✨ LLM](docs/ebd118b5e4b8b8c3.md) |
| `POST` | `/mina/wx/pay/preOrder_post` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/11c164f1e2047030.md) |
| `GET` | `/mina/wx/pay/payStatus` | 轮询订单支付状态 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_pay_notify` | [✨ LLM](docs/25b8e52ceead95a9.md) |
| `ANY` | `/mina/wx/pay/pay-notify` |  | `public_ignore_path` | `COMPLEX` | `xhy_pay_log`, `zp_pay_mch`, `zp_pay_notify` | [✨ LLM](docs/f21b3d980fe32fc9.md) |

## WxPeriodicalController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/periodical/list` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `zp_periodical`, `zp_role` | [✨ LLM](docs/b15e7feae9f1f387.md) |
| `GET` | `/mina/wx/periodical/detail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/07d1bcbb502de598.md) |
| `GET` | `/mina/wx/periodical/getPeriodicalTypeList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_periodical` | [✨ LLM](docs/941a9d5171ca42fa.md) |

## WxPractitionerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/practitioner/typeList` | 从业类型列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_actor_type`, `xhy_practitioner_type_config`, `zp_cert` | [✨ LLM](docs/df249e93b91ad4c0.md) |
| `GET` | `/mina/practitioner/registrationTypes` | 登记类别列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_form_field`, `xhy_practitioner_type_config` ... | [✨ LLM](docs/8e5dae3d86af0232.md) |
| `GET` | `/mina/practitioner/getRegistrationNo` | 空接口，兼容3.2.3调用 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/1f71a637945877a0.md) |
| `GET` | `/mina/practitioner/showRegistrationNo` | 是否展示登记编号字段 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_no_rule` | [✨ LLM](docs/0d798d7b17c04308.md) |
| `GET` | `/mina/practitioner/registrations` | 从业登记列表，供单位管理员查看 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/1b8b373279d0ad83.md) |
| `GET` | `/mina/practitioner/registrationDetail` | 从业登记详情，从登记列表进入查看 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/1e2580720ad79a6a.md) |
| `POST` | `/mina/practitioner/saveRegistration` | 提交从业登记 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/ec9659e0cbf8e6e3.md) |
| `POST` | `/mina/practitioner/registrationDepart` | 注销登记 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/081e3a811f72d1f8.md) |
| `POST` | `/mina/practitioner/submitRegisterApply` | 个人提交从业注册登记申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM ⚠️截断](docs/047050790caa8958.md) |
| `POST` | `/mina/practitioner/submitDepartApply` | 个人提交离职申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM ⚠️截断](docs/48ca9cc45ad9b59e.md) |
| `POST` | `/mina/practitioner/submitChangeCompanyApply` | 个人提交变更执业机构申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM ⚠️截断](docs/6b243236278e4cfd.md) |
| `GET` | `/mina/practitioner/getCurrentEffectiveRegistrationForApply` | 获取个人当前有效登记，用于离职/变更执业机构申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/de2decb8738faa32.md) |
| `GET` | `/mina/practitioner/getPractitionerApplyDetail` | 个人从业申请详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_apply_field`, `xhy_form_answer` ... | [✨ LLM](docs/e20237d82be11a4e.md) |
| `GET` | `/mina/practitioner/applyDetail` | 小程序从业流程申请详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/fb5d00f204dc8131.md) |
| `POST` | `/mina/practitioner/auditRegistration` | 审核登记记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/698e06bb792e0856.md) |
| `GET` | `/mina/practitioner/conditions` | 获取已配置的搜索条件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_field_search_condition`, `xhy_form_field`, `zp_cert` | [✨ LLM](docs/fa76dd9a7c647733.md) |
| `GET` | `/mina/practitioner/directorySearchFields` | 从业名录-对外搜索字段配置（来自"名片名录设置-名录设置"location=4） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_classification`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/54e76a2ab97e9609.md) |
| `POST` | `/mina/practitioner/directoryList` | 从业名录-列表查询（location=4 输出 formAnswers，支持空条件） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/2659f67c9dd3ad95.md) |
| `GET` | `/mina/practitioner/directoryDetail` | 从业名录-名片详情（字段按"名片名录设置-名片详情"location=3 过滤） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/6a176fe35ef5fb19.md) |
| `POST` | `/mina/practitioner/searchByCondition` | 从业人员动态条件查询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/9e6328748de86dc7.md) |
| `GET` | `/mina/practitioner/searchResultDetail` | 某条搜索结果详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/58fd70290aac0d08.md) |
| `GET` | `/mina/practitioner/getRegistrationByPractitionerId` | 查询从业人员的登记记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_practitioner` ... | [✨ LLM](docs/ab29f93ccca6e988.md) |
| `GET` | `/mina/practitioner/getRegistrationByUserId` | 从业登记详情（含处理中申请状态），个人注册登记时调用 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/19a4e076a0aed8ba.md) |
| `GET` | `/mina/practitioner/searchCompanyPractitioner` | 从业机构查询 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_dynamic_field_show` ... | [✨ LLM](docs/1b8ffba12fbc92d7.md) |
| `GET` | `/mina/practitioner/nearestCompanyPractitioner` | 查找附近的从业机构 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/dd07cea2e99b2a80.md) |
| `GET` | `/mina/practitioner/companyPractitionerListForMap` | 获取从业机构列表 (地图用) | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/1a20dbccd47ac32f.md) |
| `GET` | `/mina/practitioner/getRegistrationByCompanyId` | 从业机构注册详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/194a0dd279afbdae.md) |
| `POST` | `/mina/practitioner/upsertPractitioner` | 添加/编辑从业机构信息（需审核） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/30c832bae6f2f5e0.md) |
| `GET` | `/mina/practitioner/equipment/list` | 从业机构仪器设备列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_practitioner` ... | [✨ LLM](docs/918696eeefe10ae4.md) |
| `POST` | `/mina/practitioner/equipment/upsert` | 新增/编辑从业机构仪器设备 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_practitioner` ... | [✨ LLM](docs/72efc18f6ad591a8.md) |
| `POST` | `/mina/practitioner/equipment/remove` | 删除从业机构仪器设备 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_practitioner_equipment` ... | [✨ LLM](docs/9ddb4808a4d92a5e.md) |
| `GET` | `/mina/practitioner/searchPractitioner` | 从业人员查询 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/c84b6470a49a4900.md) |
| `GET` | `/mina/practitioner/fieldList` | 从业字段列表 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/eb6433f2135793b9.md) |
| `GET` | `/mina/practitioner/getPersonDetail` | 获取个人详情-包含从业信息和专家信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/f721c909f028e0e6.md) |
| `POST` | `/mina/practitioner/updatePersonInfo` | 添加或修改个人信息-包含从业信息和专家信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/bd1705c6463784cb.md) |
| `GET` | `/mina/practitioner/userPractitioners` | 获取用户的从业信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/b293c5f3c342e5bc.md) |
| `GET` | `/mina/practitioner/companyPractitioners` | 获取单位的从业信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/732dbfb1c0078141.md) |
| `POST` | `/mina/practitioner/updateCompanyInfo` | 添加或修改从业机构信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/c7f0dbe2dfadd8b7.md) |
| `GET` | `/mina/practitioner/getCompanyDetail` | 获取单位从业机构信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/26483606b67b0b7a.md) |
| `GET` | `/mina/practitioner/getUserInfoByIdCard` | 根据身份证获取用户详情 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/28f853c366492911.md) |
| `GET` | `/mina/practitioner/getExistRegistration` | 获取用户未注销的登记信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/29cf20e7805001a4.md) |

## WxPractitionerEvaluationController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/practitionerEvaluation/getEvaluationRecordList` | 获取从业人员评价记录列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_practitioner_evaluation_level`, `xhy_practitioner_evaluation_record` | [✨ LLM](docs/5dba9eb9586f2720.md) |
| `GET` | `/mina/practitionerEvaluation/getEvaluationRecordDetail` | 获取评价记录的详情 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_practitioner_evaluation_record` | [✨ LLM](docs/b6890759ea2e5b76.md) |
| `GET` | `/mina/practitionerEvaluation/getEvaluationIndicator` | 获取某个从业类型的评价指标 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/5a6d391dd295bf4b.md) |
| `GET` | `/mina/practitionerEvaluation/getEvaluationIndicatorNew` | 获取某个从业类型的评价指标(新) | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/89ed0801eefabe00.md) |
| `POST` | `/mina/practitionerEvaluation/commitEvaluationRecord` | 提交评价记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/cdfef0568ff7041f.md) |

## WxProcessController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/process/audit` | 流程审批 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/237638fd2f25b7c8.md) |
| `GET` | `/mina/wx/process/getMyTodoNew` | 我的待办列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/6ee7ff0537ac9e45.md) |
| `GET` | `/mina/wx/process/getMyDeal` | 我处理过的 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/cb52baec7744316b.md) |
| `GET` | `/mina/wx/process/getMyCc` | 抄送给我的 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/6170c08d9a7d1980.md) |
| `GET` | `/mina/wx/process/countMyTodoNew` | 我的待办数量 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/a0d160e25d45d872.md) |
| `GET` | `/mina/wx/process/countMyTask` | 我的任务数量（待处理） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member_offer`, `xhy_org_session_member`, `xhy_task` ... | [✨ LLM](docs/c47ca74410652779.md) |
| `GET` | `/mina/wx/process/myTaskList` | 我的任务列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member_offer`, `xhy_org_session_member`, `xhy_task` ... | [✨ LLM](docs/b129dca98d79e820.md) |
| `GET` | `/mina/wx/process/getMyApplyNew` | 我的申请列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/046eda6285e938ef.md) |
| `GET` | `/mina/wx/process/getProcessNodes` | 查看流程进度 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/c669f1dcdc2c63e6.md) |
| `GET` | `/mina/wx/process/exportProcessLog2Doc` | 导出审批文件（仅 OA 流程） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_apply_field`, `xhy_company` ... | [✨ LLM](docs/c30958b830960b70.md) |
| `GET` | `/mina/wx/process/getCurNodeFormId` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_process`, `xhy_process_node`, `xhy_process_node_user` | [✨ LLM](docs/ee91f5a05eb74c19.md) |
| `GET` | `/mina/wx/process/getFirstNode` | 获取开始节点之后的第一个节点 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user`, `xhy_process_node` | [✨ LLM](docs/251b14f537f97591.md) |
| `GET` | `/mina/wx/process/getNodesByTemplateId` | 按模板ID获取流程节点列表（含单位审核节点解析单位组用） | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_process_node` | [✨ LLM](docs/9cb6028e381bfe3c.md) |
| `GET` | `/mina/wx/process/groupDetail` | 流程组详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_process_group`, `xhy_process_group_user` | [✨ LLM](docs/67561900599bbeea.md) |

## WxProductController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/product/showlist` | 产品列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_company`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/dbb448c03072e565.md) |
| `GET` | `/mina/product/mylist` | 我的产品列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_product` | [✨ LLM](docs/d633ea9926a4c1a0.md) |
| `POST` | `/mina/product/create` | 创建产品 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/91e5a07beeecdfe8.md) |
| `POST` | `/mina/product/update` | 编辑产品 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/748ddf68035441bb.md) |
| `POST` | `/mina/product/delete` | 删除产品 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_product`, `zp_supply_demand_tag` | [✨ LLM](docs/6e198d03833ed208.md) |
| `GET` | `/mina/product/detail` | 产品详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/49b604656cb77121.md) |
| `GET` | `/mina/product/getCompanyProducts` | 获取单位下的产品 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_product` | [✨ LLM](docs/bf77e413e75baada.md) |

## WxQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/qr/checkCode` |  | `public_ignore_path` | `BRANCHED` | - | [✨ LLM](docs/1f34d4bddbf8b5b9.md) |
| `GET` | `/qr/code/{qrId}` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_user` | [✨ LLM](docs/107119bd568c1345.md) |

## WxQrScanController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/qr/scanCode` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/745a52289da429a9.md) |

## WxQuestionExerciseController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/questionExercise/recordInfo` | 刷题记录详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_record`, `xhy_question_exercise` ... | [✨ LLM](docs/dcc72a0ef8b6ae90.md) |
| `GET` | `/mina/wx/questionExercise/exerciseQuestions` | 刷题题目 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_question_exercise`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/814ca6cf7835fdff.md) |
| `POST` | `/mina/wx/questionExercise/saveQuestion` | 提交答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise_record`, `xhy_exercise_wrong_question`, `xhy_question_exercise` ... | [✨ LLM](docs/03f267e9b3d6369b.md) |
| `POST` | `/mina/wx/questionExercise/endExercise` | 结束刷题 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_exercise_record` | [✨ LLM](docs/fad8fb249a4d7096.md) |
| `GET` | `/mina/wx/questionExercise/info` | 查询刷题信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_record`, `xhy_question_exercise` ... | [✨ LLM](docs/0ee3d801c7b5a67b.md) |
| `GET` | `/mina/wx/questionExercise/questions` | 考试刷题题目 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise_record`, `xhy_question_exercise`, `zp_examination` ... | [✨ LLM](docs/35bb9c74535da431.md) |
| `POST` | `/mina/wx/questionExercise/saveExercise` | 提交练习答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise_record`, `xhy_exercise_wrong_question`, `xhy_question_exercise` ... | [✨ LLM](docs/891a5408fc9303cd.md) |
| `GET` | `/mina/wx/questionExercise/wrongQuestions` | 错题集列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_exercise_wrong_question`, `zp_examination` ... | [✨ LLM](docs/ae72fe2b1c584d3b.md) |
| `POST` | `/mina/wx/questionExercise/deleteWrongQuestion` | 删除单条错题 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_exercise_wrong_question` | [✨ LLM](docs/46d3d4aee89d3b52.md) |

## WxQuestionnaireController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/questionnaire/list` | 问卷列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_form_field`, `zp_questionnaire` | [✨ LLM](docs/ec1b936931687b6f.md) |
| `GET` | `/mina/wx/questionnaire/questions_list_v2` | 题目列表带选项 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/5c09e7bab8775b70.md) |
| `GET` | `/mina/wx/questionnaire/detail` | 问卷详情 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_questionnaire` | [✨ LLM](docs/587b388ec314a163.md) |
| `POST` | `/mina/wx/questionnaire/commitAnswerBatch` | 提交考试答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_examination_resit`, `xhy_exercise`, `xhy_global_score_config` ... | [✨ LLM](docs/dd93310b08d68342.md) |
| `POST` | `/mina/wx/questionnaire/questionnaireCommit` | 提交问卷 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7542cc2ef26bcaac.md) |
| `POST` | `/mina/wx/questionnaire/commitAnswerBatchNew` | 提交问卷 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/6e223c9ced712fda.md) |
| `GET` | `/mina/wx/questionnaire/questionList` | 考试题目列表 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/8a695986b2de782b.md) |
| `GET` | `/mina/wx/questionnaire/getUserAnswerList` | 用户考试答案列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_exercise`, `xhy_questionnaire_answer`, `zp_exam_paper` ... | [✨ LLM](docs/b13ab9fa083c6b68.md) |
| `GET` | `/mina/wx/questionnaire/optionDetail` | 投票项详情 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/2b128f1c90d78e50.md) |
| `GET` | `/mina/wx/questionnaire/statisticalData` | 投票数据统计 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_questionnaire`, `zp_questionnaire_options`, `zp_questionnaire_questions` | [✨ LLM](docs/dad0ec5611b972e8.md) |
| `POST` | `/mina/wx/questionnaire/commitVote` | 提交投票 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_global_score_config`, `xhy_member` ... | [✨ LLM](docs/8161b148303eb3e0.md) |
| `GET` | `/mina/wx/questionnaire/markProblem` | 标识题目是否有问题 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_questionnaire_questions` | [✨ LLM](docs/8e0b92b7207d6923.md) |

## WxRegionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/region/getRegionList` | 获取省市区列表 | `mina_bearer_or_legacy` | `COMPLEX` | - | [✨ LLM](docs/3d5d8ea9f726c5e3.md) |

## WxSignConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/sign/secretKey` | 获取小程序签名密钥（RSA 加密） | `mina_bearer_or_legacy` | `BRANCHED` | - | [✨ LLM](docs/63efbe852ab2755a.md) |

## WxSignQrController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/sign/qr/scan` | 标记已扫码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/26631b9cd3264c2c.md) |
| `POST` | `/mina/wx/sign/qr/submit` | 提交签名图 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/ddf349424cae51d9.md) |

## WxSignUpController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/signUp/signInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_fee` ... | [✨ LLM](docs/7bc5a4f14e5ed83f.md) |
| `GET` | `/mina/wx/signUp/getImportExcel` | 获取会员端报名导入模板 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_point_relation` ... | [✨ LLM](docs/141d01104dd3caf1.md) |
| `POST` | `/mina/wx/signUp/parseSignUpImport` | 解析会员端报名导入文件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_point_relation`, `xhy_sign_up_info` ... | [✨ LLM](docs/2199de2fa95edb2d.md) |
| `GET` | `/mina/wx/signUp/activityExpertFormContext` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/de86e7c13e92203f.md) |
| `GET` | `/mina/wx/signUp/activityExpertsPreview` | 活动参会专家预览 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_expert`, `xhy_user`, `zp_expert_info` | [✨ LLM](docs/6f4fb53ab13f56c7.md) |
| `POST` | `/mina/wx/signUp/submitActivityExpertForm` | 活动专家提交表单 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/ea81fa887fded5ee.md) |
| `GET` | `/mina/wx/signUp/signFees` |  | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_fee_type`, `xhy_sign_up_fee`, `xhy_sign_up_info` | [✨ LLM](docs/a50c47af1aa6007c.md) |
| `GET` | `/mina/wx/signUp/userDetail` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_user` | [✨ LLM](docs/bc05ea2f4252c29a.md) |
| `GET` | `/mina/wx/signUp/myRegistration` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/38d1955361ff511b.md) |
| `POST` | `/mina/wx/signUp/companyPre/cancel` | 取消单位预报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_request_pre`, `xhy_sign_up_user`, `xhy_voucher` ... | [✨ LLM](docs/dbe0552c71a31ffe.md) |
| `POST` | `/mina/wx/signUp/companyPre/submit` | 提交单位预报名（asAdmin=true 为单位管理员代加） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM](docs/904b6457cc5ef84a.md) |
| `POST` | `/mina/wx/signUp/companyPre/update` | 单位管理员修改待报名池预报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_company_employee_permission` ... | [✨ LLM](docs/13817e7e93ce46f3.md) |
| `GET` | `/mina/wx/signUp/companyPre/pendingPool` | 单位待报名池 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/848dbb21fe0134e9.md) |
| `POST` | `/mina/wx/signUp/companyPre/reject` | 单位管理员拒绝预报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_sign_up_info` ... | [✨ LLM](docs/d9e0edea14ea2e80.md) |
| `POST` | `/mina/wx/signUp/companyPre/batchSubmit` | 单位管理员分批提交预报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_company`, `xhy_company_employee_permission` ... | [✨ LLM](docs/0229f64ab67557c3.md) |
| `POST` | `/mina/wx/signUp/getSingleUserFee` | 获取单个用户当前需要支付的金额以及折扣信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_fee_type` ... | [✨ LLM](docs/f42a6c27a7e7bf5f.md) |
| `POST` | `/mina/wx/signUp/getBatchUserFee` | 批量获取多人报名费用 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_company_employee_permission`, `xhy_fee_type` ... | [✨ LLM](docs/a3a43ebba8bb33cf.md) |
| `POST` | `/mina/wx/signUp/signUpCommit` | 提交报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_cert_audit`, `xhy_company` ... | [✨ LLM ⚠️截断](docs/b6956afe3e0f3406.md) |
| `GET` | `/mina/wx/signUp/getSignUpFee` | 获取当前requestId对应的报名提交记录应支付的金额 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_sign_request_fee`, `xhy_sign_up_request`, `zp_pay_notify` | [✨ LLM](docs/e02895e1c8d95343.md) |
| `GET` | `/mina/wx/signUp/getSignPayTimer` | 获取当前报名支付倒计时 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/c26e8e514956490a.md) |
| `GET` | `/mina/wx/signUp/signUpFeeDetail` | 获取当前requestId对应的报名提交记录应支付的费用列表 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_fee_type`, `xhy_sign_request_fee`, `xhy_sign_up_fee` | [✨ LLM](docs/b1b601689066cef5.md) |
| `GET` | `/mina/wx/signUp/getUserByMobile` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/7172b2df347471cc.md) |
| `POST` | `/mina/wx/signUp/applyCert` | 免费申领证书 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_ship_address`, `xhy_sign_up_code` ... | [✨ LLM](docs/e84ddfd86193ae5a.md) |
| `POST` | `/mina/wx/signUp/updateSingleFieldAns` | 修改单个报名表单字段答案 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/8cdbfc08b243821e.md) |
| `GET` | `/mina/wx/signUp/getSignUpInfoByRequestId` | 根据订单ID获取报名信息，用于重新报名 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config`, `xhy_member` ... | [✨ LLM](docs/2f709f22fc8b95e1.md) |
| `POST` | `/mina/wx/signUp/checkFee` | 验票/环节入场 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info`, `xhy_sign_up_material` ... | [✨ LLM](docs/756b3fda6db815c3.md) |
| `POST` | `/mina/wx/signUp/materialDetail` | 物料详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_material`, `xhy_sign_up_material_receive` ... | [✨ LLM](docs/80529a464e210218.md) |
| `POST` | `/mina/wx/signUp/receiveMaterial` | 领取物料 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_fee`, `xhy_sign_up_info`, `xhy_sign_up_material` ... | [✨ LLM](docs/d646d3b5d7619cf9.md) |
| `GET` | `/mina/wx/signUp/materialReceives` | 根据报名id和用户id获取物料领取列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_material`, `xhy_sign_up_material_receive`, `xhy_sign_up_user` | [✨ LLM](docs/d554a72f434b17d2.md) |
| `GET` | `/mina/wx/signUp/getAddFeeRequiredConfig` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_info` | [✨ LLM](docs/428962cdc5b8b1fc.md) |

## WxSmsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/sms/send` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `zp_chamber`, `zp_sms_record` | [✨ LLM](docs/37221ec9c4b9ebd0.md) |
| `GET` | `/mina/wx/mail/send` | 给电话绑定的邮箱地址发送验证码 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/16c69453ce0c0496.md) |
| `GET` | `/mina/wx/sms/checkCode` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/dbb0d4f6400a6d9e.md) |
| `GET` | `/mina/wx/mail/sendByEmail` | 给邮箱地址发送验证码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/a9af94dd10cb550b.md) |
| `POST` | `/mina/wx/mail/loginByEmailCode` | 根据邮箱验证码登陆 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/bf9a656d4a3c2539.md) |
| `POST` | `/mina/wx/mail/submitUserInfo` | 邮箱绑定用户信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_global_config` ... | [✨ LLM](docs/e80c42e3ece4ffb5.md) |
| `GET` | `/mina/wx/getShortLink` | 获取小程序页面短链接 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/5fca3c01412160a2.md) |
| `POST` | `/mina/wx/getMinaSchema` | 短链换取小程序scheme码 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_short_link`, `zp_chamber` | [✨ LLM](docs/a54dd0901aaea1ee.md) |

## WxSpecialFileController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/specialFile/list` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/18fd2716221cac9f.md) |
| `GET` | `/mina/wx/specialFile/getListWithRoleCode` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_global_config`, `xhy_member` ... | [✨ LLM](docs/bfbb65710ecfdf6a.md) |
| `GET` | `/mina/wx/specialFile/getTagList` | 获取文件库分类 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/c5de270a5c2231a0.md) |
| `GET` | `/mina/wx/specialFile/read` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/2d3142336085286d.md) |
| `GET` | `/mina/wx/specialFile/fileDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/0443b19d8057b531.md) |

## WxSubjectServiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/subjectService/getSubjectServiceByType` | 根据商会id和主体类型查询绑定的服务窗口id | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_subject_service` | [✨ LLM](docs/b6483983a2ae98d0.md) |

## WxSubscribeTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/subscribe/templateId` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_subscribe_template` | [✨ LLM](docs/5efbc9581a8fe715.md) |

## WxSupplyDemandController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/supplyDemand/list` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/9d3e6e51245f142b.md) |
| `GET` | `/mina/wx/supplyDemand/detail/{id}` | 供求详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/2efcdbd6495be7b7.md) |
| `GET` | `/mina/wx/supplyDemand/{id}/detail` | 供求详情 --数据脱敏 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/7b5f4148c2d4f89a.md) |
| `GET` | `/mina/wx/supplyDemand/{id}/mobile` | 供求联系方式 --数据脱敏 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/e9dfe7b5e1b59bcc.md) |
| `GET` | `/mina/wx/supplyDemand/mySupplyDemand` | 查询用户的供求合作 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_supply_demand` | [✨ LLM](docs/0c27ecd4f25a84bc.md) |
| `POST` | `/mina/wx/supplyDemand/addCount` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_supply_demand` | [✨ LLM](docs/8d0728cfa3c054d2.md) |
| `GET` | `/mina/wx/supplyDemand/newList` | 获取最新供求列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_supply_demand` | [✨ LLM](docs/1c4d5f919f5282b9.md) |

## WxSupplyDemandTagController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/supply/checkReleaseAuth` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/5833c978b0b65f3d.md) |
| `POST` | `/mina/wx/supply/release` | 发布供需 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/15e157139fa755be.md) |
| `POST` | `/mina/wx/supply/checkSupplyDemandWriteAuthority` | 校验当前用户是否有可编写供求的权限 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/cda8be35e306ac93.md) |
| `POST` | `/mina/wx/supply/update` | 修改供需 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/8a09b351f995144c.md) |
| `GET` | `/mina/wx/supply/delete` | 删除供需 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/b3aef250199ec501.md) |
| `GET` | `/mina/wx/supply/supplyOrDemand/branchList` | 获取分会发布的供需列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_user` ... | [✨ LLM](docs/4219cec16eb0bcb8.md) |
| `GET` | `/mina/wx/supply/supplyOrDemand/AllList` | 获取所有的供需列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/e3d1fce860267559.md) |
| `GET` | `/mina/wx/supply/supplyOrDemand/info` | 获取供需详情信息 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_classification`, `zp_supply_demand`, `zp_supply_demand_tag` | [✨ LLM](docs/619151e7b0e19fa7.md) |
| `POST` | `/mina/wx/supply/online` | 上下线online false-下线 true-上线 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_supply_demand` | [✨ LLM](docs/f8a7b309a81f2bf4.md) |
| `GET` | `/mina/wx/supply/tagList` | 标签列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/57252e5a9a4c4478.md) |
| `GET` | `/mina/wx/supply/tagTree` | 标签树形结构 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification` | [✨ LLM](docs/eda2755e0da80f4f.md) |

## WxTaskController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/task/executorDetail` | 任务执行详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_member`, `xhy_member_offer` ... | [✨ LLM](docs/48b485010c11771c.md) |

## WxTrainingCourseController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/training/courseList` | 获取课程列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_sign_up_info`, `xhy_sign_up_user` ... | [✨ LLM](docs/e0a49addff2477ae.md) |
| `GET` | `/mina/training/sections` | 培训章节列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_training_section`, `zp_training_course` | [✨ LLM](docs/002208afb48b4ea7.md) |
| `GET` | `/mina/training/courseDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_exercise`, `xhy_member_class_hour` ... | [✨ LLM](docs/7d034b4d3c8e354d.md) |
| `GET` | `/mina/training/myCourse` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_training_course` | [✨ LLM](docs/15216f29c1d7db41.md) |
| `GET` | `/mina/training/myExamination` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `xhy_user` ... | [✨ LLM](docs/1d8522bd527f9109.md) |
| `POST` | `/mina/training/payFree` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/1d1de3c7f9218571.md) |
| `GET` | `/mina/training/tagList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_training_course` | [✨ LLM](docs/e94b4b76e4e439b9.md) |
| `GET` | `/mina/training/tabs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_online_classroom`, `zp_tencent_meeting`, `zp_training_course` | [✨ LLM](docs/3ef79983e4d4dcfd.md) |
| `GET` | `/mina/training/tencentMeetings` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_sign_up_info`, `xhy_sign_up_user`, `zp_tencent_meeting` ... | [✨ LLM](docs/2590dea27d7b9ef7.md) |

## WxUserApplyConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/user_apply_config/applyTypes` | 获取入会申请类型列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_form`, `xhy_member_apply_type` | [✨ LLM](docs/1a5adf7d8e3180ae.md) |
| `GET` | `/mina/wx/user_apply_config/applyFields` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/5cb8b7a5c2a2eaf4.md) |
| `GET` | `/mina/wx/user_apply_config/applyPageFields` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/5e007f2fcd28e342.md) |
| `GET` | `/mina/wx/user_apply_config/home_desc` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_apply_describe` | [✨ LLM](docs/e6dbd810ac0ca44f.md) |
| `GET` | `/mina/wx/user_apply_config/getApplyById` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_admin`, `xhy_admin_user_role` ... | [✨ LLM](docs/43508472570820b2.md) |
| `POST` | `/mina/wx/user_apply_config/commit` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_admin` ... | [✨ LLM](docs/53fb570c08ec6e0e.md) |
| `POST` | `/mina/wx/user_apply_config/uploadApplyScanResource` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/b14725fe784ff913.md) |
| `POST` | `/mina/wx/user_apply_config/multiApply` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/df95def877254f0a.md) |
| `POST` | `/mina/wx/user_apply_config/getApplyDoc` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/4e0b96d6a735f17a.md) |
| `GET` | `/mina/wx/user_apply_config/getApplyDocByApplyId` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/f84aff595e6f390b.md) |
| `GET` | `/mina/wx/user_apply_config/getProcessInfo` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_process_config`, `xhy_process_node` | [✨ LLM](docs/709d921444b00f21.md) |

## WxUserApplyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/user_apply/apply` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/3c49b3561d45bc7b.md) |
| `GET` | `/mina/wx/user_apply/isWaitCheck` | 判断当前用户是否有等待审核的申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_apply` ... | [✨ LLM](docs/b6fd2096e238de72.md) |
| `GET` | `/mina/wx/user_apply/getUnfinishedRecord` | 获取未结束的申请记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_apply` ... | [✨ LLM](docs/0a6bcc6342e70a9e.md) |
| `GET` | `/mina/wx/user_apply/getApplyJobInfo` | 获取申请的职务信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type`, `xhy_company_employee_permission`, `xhy_global_config` ... | [✨ LLM](docs/774af9766cbc555f.md) |
| `POST` | `/mina/wx/user_apply/claim` | 验证码登录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/7c67a33983710cbf.md) |
| `GET` | `/mina/wx/user_apply/getJobs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_member_apply` ... | [✨ LLM](docs/736a60b8d65c77c8.md) |
| `GET` | `/mina/wx/user_apply/apply_circle_job` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/bf46be929d3a3c43.md) |
| `GET` | `/mina/wx/user_apply/apply_chamber_job` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/b272033e07db3d68.md) |
| `GET` | `/mina/wx/user_apply/settleJobs` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber_branch`, `zp_job` | [✨ LLM](docs/ce48a172df114f65.md) |
| `GET` | `/mina/wx/user_apply/getApplyList` | 申请记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member_apply`, `zp_chamber`, `zp_chamber_branch` ... | [✨ LLM](docs/85abfc028a95fc62.md) |
| `GET` | `/mina/wx/user_apply/revokeApply` | 用户撤回申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_member_apply`, `xhy_process` ... | [✨ LLM](docs/c550c2edd6062964.md) |

## WxUserController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/user/thirdTicketLogin` | 第三方ticket自动登录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/dcd80c2cd74000fd.md) |
| `GET` | `/mina/wx/user/wxLogin` | 微信授权获取openId | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/e1a9665847061833.md) |
| `GET` | `/mina/wx/user/loginInfo` | 获取登录信息，静默登录 | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/1b92837d4ba68e21.md) |
| `GET` | `/mina/wx/user/adminTicket` | 获取管理小程序跳转ticket | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_user` | [✨ LLM](docs/b3a859f517ab590c.md) |
| `GET` | `/mina/wx/user/branchList` | 分支机构列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_classification`, `zp_chamber_branch` | [✨ LLM](docs/0ff4b7f16c7b475b.md) |
| `POST` | `/mina/wx/user/authMobile` | 手机号授权登录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_global_config`, `xhy_global_form_config` ... | [✨ LLM](docs/3ef14d0b10c72bd0.md) |
| `GET` | `/mina/wx/user/getMobileByCode` | 获取授权手机号 | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/d7f5acafa328633c.md) |
| `POST` | `/mina/wx/user/bindingMember` | 绑定会员身份 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_login` ... | [✨ LLM](docs/b9f0c3d349624b9f.md) |
| `POST` | `/mina/wx/user/logout` | 退出登录 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_login` | [✨ LLM](docs/eb325f1434c6276d.md) |
| `POST` | `/mina/wx/user/cancelAccount` | 纯用户注销账号 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/10bddd3ce304e93a.md) |
| `POST` | `/mina/wx/user/updateBizFieldAnswer` | 编辑会员业务字段答案 | `mina_bearer_or_legacy` | `COMPLEX` | `<unknown>`, `xhy_actor_type_ref`, `xhy_company` ... | [✨ LLM](docs/3923aa1a42b93199.md) |
| `POST` | `/mina/wx/user/changeMobile` | 更换当前用户手机号 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/99cde03cafd9e36d.md) |
| `GET` | `/mina/wx/user/checkChangeMobile` | 校验更换手机号是否可用 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_user` | [✨ LLM](docs/1bf65281195f4dcf.md) |
| `POST` | `/mina/wx/user/addContact` | 添加联络人 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/33acc3afad90a0b0.md) |
| `POST` | `/mina/wx/user/deleteContact` | 删除联络人 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_global_config`, `xhy_member`, `xhy_member_user` ... | [✨ LLM](docs/348396121d4ddb7c.md) |
| `GET` | `/mina/wx/user/userList` | 单位会员人员列表（含已认证单位员工） | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_user`, `xhy_user` ... | [✨ LLM](docs/c3ee0bfe60348c54.md) |
| `GET` | `/mina/wx/user/unLoginRoleResource` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `zp_role_resource` | [✨ LLM](docs/50cf88a35c5bae23.md) |
| `GET` | `/mina/wx/user/userForm` | 用户详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/57c94fd1a54f7cff.md) |
| `GET` | `/mina/wx/user/companyForm` | 单位详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_apply_field`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7a2990cf4da6226a.md) |
| `GET` | `/mina/wx/user/memberInfo` | 获取会员字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/356285367c7ff2f0.md) |
| `GET` | `/mina/wx/user/delegateFields` | 获取代表人字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/1b42264b8c7628d8.md) |
| `GET` | `/mina/wx/user/contacts` | 联络人列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_form_page` ... | [✨ LLM](docs/58f7f36b9b767f38.md) |
| `GET` | `/mina/wx/user/staffList/{companyId}` | 单位员工列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_apply`, `xhy_member_user` ... | [✨ LLM](docs/831dd0ed71292f68.md) |
| `POST` | `/mina/wx/user/authCompanyEmployee` | 认证单位的单位员工 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/05b9a8289c5681ce.md) |
| `POST` | `/mina/wx/user/deleteCompanyEmployee` | 删除单位的单位员工 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user` | [✨ LLM](docs/2f6a95193cb26668.md) |
| `GET` | `/mina/wx/user/getEmail` | 根据手机号和商会id查询邮箱地址,用于获取邮箱验证码登录 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_user` | [✨ LLM](docs/c4468bc10aad2a1c.md) |
| `POST` | `/mina/wx/user/loginByEmail` | 根据邮箱验证码登陆 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/a99c62c068ead921.md) |
| `GET` | `/mina/wx/user/baseTicket` | 获取ticket供第三方平台获取用户信息 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f5720423fddcd84f.md) |
| `GET` | `/mina/wx/user/getGeoInfo` | 根据地址获取经纬度 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/5af39ba374aa5df3.md) |
| `GET` | `/mina/wx/user/showFields` | 获取名录表头 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/040a184139fa7f1f.md) |
| `GET` | `/mina/wx/user/searchFields` | 获取名录搜索条件 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_field` ... | [✨ LLM](docs/92e78532b08fe200.md) |
| `POST` | `/mina/wx/user/getMemberList` | 获取会员列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/855a1774aedccd6b.md) |

## WxUserOldApiController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/mina/wx/user/sysLogin` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/bf7a06e896f5a190.md) |
| `GET` | `/mina/wx/user/getUsersByMobile` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/80a2f583856a913b.md) |
| `GET` | `/mina/wx/user/mobile_jobName` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/97f8040380a31ff3.md) |
| `POST` | `/mina/wx/user/updateMemberUser` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/f7c19d3a404a81e3.md) |
| `POST` | `/mina/wx/user/deleteMemberUser` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/425fa6f73daf0d34.md) |
| `POST` | `/mina/wx/user/createMemberUser` | 添加联系人 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/c8707b0166d4d051.md) |
| `GET` | `/mina/wx/user/getExpandFieldList` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/32e05b5bf0ce141d.md) |
| `GET` | `/mina/wx/user/getExpandFieldValue` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/4676e5f557f83fbf.md) |
| `GET` | `/mina/wx/user/getExpandFieldWithValues` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/0b16fccb0a750103.md) |
| `POST` | `/mina/wx/user/updateExpandFieldValue` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/6150ddcc9fb5887b.md) |
| `GET` | `/mina/wx/user/getExtendFieldValuesByType` | 用户根据字段类型获取拓展字段的值 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/6a210b3c23db6263.md) |
| `POST` | `/mina/wx/user/updateExpandValueBySubId` | 根据主体id保存拓展字段的值 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/ad9d5c62053b2356.md) |
| `GET` | `/mina/wx/user/getMemberFields` | 获取默认字段 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/c1bc1bf79db6ab31.md) |
| `GET` | `/mina/wx/user/getStaticFieldsByType` | 获取特定类型的默认字段及答案 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/4c283defb82d2edd.md) |
| `POST` | `/mina/wx/user/updateStaticFieldValues` | 用户更新默认字段的值 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/aa4772f859e1ffbe.md) |
| `GET` | `/mina/wx/user/userFields` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/d6c50d0c2a033c0d.md) |
| `GET` | `/mina/wx/user/expertFields` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/609015dd9c9b4e8e.md) |
| `GET` | `/mina/wx/user/companyFields` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | - | [✨ LLM](docs/91f4e9f56d5cf7ae.md) |
| `GET` | `/mina/wx/user/memberFields` | 获取会员字段 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/f8ebf3846618ddc0.md) |
| `POST` | `/mina/wx/user/updatePerson` | 添加或修改个人信息-包含从业信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/bee47816800f4b1a.md) |
| `POST` | `/mina/wx/user/updateCompanyInfo` | 修改单位信息-包含从业信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/3e80f06a7b689d56.md) |
| `POST` | `/mina/wx/user/updateCompanyInfoNew` | 修改单位信息 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/d6db47ce0dade1d1.md) |
| `POST` | `/mina/wx/user/updateMemberInfo` | 修改会员信息 | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/4b78bc4751b7e87f.md) |
| `GET` | `/mina/wx/user/getImproveFieldConfig` | 获取完善信息字段配置 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/fc64599a207148bf.md) |

## WxUserPointController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/point/activeList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_point`, `xhy_point_rule_new`, `zp_login` | [✨ LLM](docs/0345ad1e7d285d10.md) |
| `GET` | `/mina/wx/point/userScoreList` |  | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_point`, `xhy_point_rule_new`, `zp_login` | [✨ LLM](docs/e6615a19034940ba.md) |
| `GET` | `/mina/wx/point/integralDetail` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_point`, `xhy_point_rule_new`, `xhy_user` | [✨ LLM](docs/13db736f18022b09.md) |
| `GET` | `/mina/wx/point/contributionList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_point`, `xhy_point_rule_new` ... | [✨ LLM](docs/4452920078925fcb.md) |
| `GET` | `/mina/wx/point/memberScoreList` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_point`, `xhy_point_rule_new` ... | [✨ LLM](docs/2a39866854763bdd.md) |
| `GET` | `/mina/wx/point/pointRules` | 积分规则列表 | `mina_bearer_or_legacy` | `SIMPLE_CRUD` | `xhy_point_rule_new` | [✨ LLM](docs/23677d3704b453d1.md) |
| `POST` | `/mina/wx/point/commitPointApply` | 提交积分申请 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_admin`, `xhy_admin_user_role`, `xhy_company` ... | [✨ LLM](docs/e41b09d1ba011112.md) |
| `GET` | `/mina/wx/point/applyRecords` | 积分申请记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_point_apply`, `xhy_point_rule_new`, `xhy_process` ... | [✨ LLM](docs/5f47f296985cba41.md) |

## WxVoteController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/vote/myVoteList` | 我的表决列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_user_message`, `xhy_vote_group`, `zp_receipt_message` ... | [✨ LLM](docs/21e8418c4f823f51.md) |
| `GET` | `/mina/wx/vote/{id}/detail` | 表决详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/dd92079b7606653e.md) |
| `GET` | `/mina/wx/vote/activityVotes` | 表决详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_vote_group`, `zp_login` ... | [✨ LLM](docs/def8ee83bf7ce673.md) |
| `POST` | `/mina/wx/vote/submit` | 表决提交 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/3cd3ede3165123dd.md) |
| `POST` | `/mina/wx/vote/batchSubmit` | 批量提交表决 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/3b0072dfa7ada522.md) |
| `POST` | `/mina/wx/vote/batchVote` | 批量提交表决 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_activity`, `xhy_activity_task`, `xhy_company` ... | [✨ LLM](docs/656574aeaf6ff3a6.md) |
| `POST` | `/mina/wx/vote/{id}/dealResult` | 表决结果阅读 | `mina_bearer_or_legacy` | `BRANCHED` | `zp_login`, `zp_vote_user` | [✨ LLM](docs/113bcedfc20be25e.md) |
| `GET` | `/mina/wx/vote/statVote` | 表决统计 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/af134547f12ca768.md) |
| `GET` | `/mina/wx/vote/groupDetail` | 分组详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_process_group_user` ... | [✨ LLM](docs/e54d729262d8582d.md) |
| `GET` | `/mina/wx/vote/groupVotes` | 表决列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_user`, `xhy_vote_group` ... | [✨ LLM](docs/d22c00c7c21337a8.md) |

## WxVoucherController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/voucher/getAvailableVouchers` | 查询可用代金券列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/bd1e1eae3bdde33d.md) |

## WxWorksCommissionController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/worksCommission/questionnaireDetail` | 投稿详情 | `mina_bearer_or_legacy` | `BRANCHED` | `xhy_works_commission`, `zp_questionnaire` | [✨ LLM](docs/0af6baf73aa9d1dd.md) |
| `GET` | `/mina/wx/worksCommission/list` | 投稿列表，传userId时为我的投稿列表 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/99c0e417970d14ba.md) |
| `GET` | `/mina/wx/worksCommission/detail` | 作品详情 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/877f5ecf8fd92a65.md) |
| `POST` | `/mina/wx/worksCommission/commit` | 提交投稿 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/286dae6ef3728136.md) |
| `GET` | `/mina/wx/worksCommission/records` | 问卷/投稿记录 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_works_commission`, `zp_login`, `zp_questionnaire` ... | [✨ LLM](docs/4568517174943b6d.md) |
| `POST` | `/mina/wx/worksCommission/deleteRecord` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/7fc941d80ad08102.md) |

## WxacodeController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/mina/wx/supply/{id}/generateQrCode` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/2897719f1c072c06.md) |
| `GET` | `/mina/wx/album/getGenerateQrCode` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/22570820b16700a1.md) |
| `GET` | `/mina/wx/userCardInfo` | 个人名片信息 --数据脱敏 | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_company_employee_permission`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/886d842571e5e602.md) |
| `GET` | `/mina/wx/companyCard` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/ee410d4d099991f3.md) |
| `GET` | `/mina/wx/getCompanyCardByUser` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/201abbb7e521d67c.md) |
| `GET` | `/mina/wx/getCompanyCardByCompanyId` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_classification`, `xhy_dynamic_field_show`, `xhy_form_answer` ... | [✨ LLM](docs/cf374181c8ee2bf4.md) |
| `POST` | `/mina/wx/update_member_card` |  | `mina_bearer_or_legacy` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/f1fc3b98ad5f24db.md) |
| `GET` | `/mina/wx/getMemberCardInfo` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/025a461d079119d7.md) |
| `POST` | `/mina/wx/updateMemberInfo` |  | `mina_bearer_or_legacy` | `TRIVIAL` | - | [✨ LLM](docs/7eb56820c85eeff2.md) |
| `GET` | `/mina/wx/getWxCode` |  | `mina_bearer_or_legacy` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/6e4f6fe3cee039b3.md) |

## interactiveServer

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/server/interactive/getDataByTypeAndArticleIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_article_interactive` | [✨ LLM](docs/5cdba2c0fa7660a9.md) |
| `POST` | `/server/interactive/getDataByTypeAndArticleIds` |  | `public_ignore_path` | `SIMPLE_CRUD` | `zp_article_interactive` | [✨ LLM](docs/f50c398b468927a2.md) |
| `GET` | `/server/interactive/getStatisticsByArticleId` |  | `public_ignore_path` | `BRANCHED` | `zp_article_interactive`, `zp_comment` | [✨ LLM](docs/8faffc1b0da2dfd5.md) |
| `GET` | `/server/interactive/addViews` |  | `public_ignore_path` | `COMPLEX` | `zp_article_interactive` | [✨ LLM](docs/d3438925ba99ad23.md) |
| `GET` | `/server/interactive/getViewList` |  | `public_ignore_path` | `COMPLEX` | `xhy_member`, `xhy_member_offer`, `xhy_member_user` ... | [✨ LLM](docs/c631be5df3bf2781.md) |
