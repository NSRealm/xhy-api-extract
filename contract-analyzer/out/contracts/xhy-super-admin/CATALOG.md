# xhy-super-admin 接口契约与行为目录

- 路由总数：**229** 条（其中含 LLM 行为说明：**229** 条）

## AdminDataTransferController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/df/transDtoSingle` |  | `admin_required` | `COMPLEX` | `xhy_classification`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/04efef99ba277d0c.md) |
| `GET` | `/admin/df/transFieldPool` |  | `admin_required` | `COMPLEX` | `xhy_actor_type`, `xhy_actor_type_ref`, `xhy_form_answer` ... | [✨ LLM](docs/40528ba76eefd05a.md) |
| `GET` | `/admin/df/initMemberOfferForm` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_form`, `xhy_form_page` ... | [✨ LLM](docs/ff6a2b1513584bb7.md) |
| `GET` | `/admin/df/transDyFieldId` |  | `admin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/b59e9b27afddd782.md) |
| `GET` | `/admin/df/transDefaultCert` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/261e950b996cafc5.md) |
| `GET` | `/admin/df/transMinaConfig` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_mina_style_config`, `zp_chamber` | [✨ LLM](docs/3a443e7cead8b211.md) |
| `GET` | `/admin/df/transOfferJob` |  | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/e584a9e268eab2b8.md) |
| `GET` | `/admin/df/resetOfferJob` |  | `admin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_job` | [✨ LLM](docs/b6f1c1b5bd2e1b41.md) |
| `GET` | `/admin/df/initPointApplyProcess` |  | `admin_required` | `COMPLEX` | `xhy_admin`, `xhy_global_process_config`, `xhy_process_group` ... | [✨ LLM](docs/7b9a4dd861c3aaa6.md) |
| `GET` | `/admin/df/transFieldCount` |  | `admin_required` | `SIMPLE_CRUD` | `xhy_form_field` | [✨ LLM](docs/e7d2f6be36b645be.md) |
| `GET` | `/admin/df/fillExpertNodeForm` |  | `admin_required` | `COMPLEX` | `xhy_form`, `xhy_form_page`, `xhy_process_node` | [✨ LLM](docs/2e1b0712201c0671.md) |
| `GET` | `/admin/df/transAttachFieldAns` |  | `admin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/10c0763e142af527.md) |
| `GET` | `/admin/df/fillExpertSignScore` |  | `admin_required` | `COMPLEX` | `xhy_process`, `xhy_process_group_user`, `xhy_process_log` ... | [✨ LLM](docs/52cf50dcfe11fead.md) |

## SuperAdminController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/admin/list` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_admin` | [✨ LLM](docs/dc378abb3f9c9b0a.md) |
| `POST` | `/superAdmin/admin/create` | 添加管理员 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_global_config`, `xhy_user` | [✨ LLM](docs/8561d4d048fae628.md) |
| `POST` | `/superAdmin/admin/deleteAdmin` | 删除管理员 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_admin` | [✨ LLM](docs/ed1dc1f46f6ee41e.md) |
| `POST` | `/superAdmin/admin/updateAdmin` | 编辑管理员 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_user` | [✨ LLM](docs/88ebef6bdfd2ac05.md) |
| `POST` | `/superAdmin/admin/bindingChamber` |  | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/c717784a6b54ad9d.md) |
| `GET` | `/superAdmin/admin/allAreaMobileCode` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/216a2e3573b5020d.md) |

## SuperAdminEleInvoiceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/eleInvoice/eleInvoiceInfo` | 获取自动开票配置 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_ele_invoice_info` | [✨ LLM](docs/2dc2720f09c96086.md) |
| `GET` | `/superAdmin/eleInvoice/autoInvoiceData` | 获取自动开票数据 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_ele_invoice_info` ... | [✨ LLM](docs/b6a5262c12227860.md) |
| `GET` | `/superAdmin/eleInvoice/getRedirectUrl` | 获取跳转地址 | `superadmin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/593e8812e13d9479.md) |
| `POST` | `/superAdmin/eleInvoice/submitInvoice` | 提交开票信息 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_ele_invoice_info` | [✨ LLM](docs/53f49756bb93a5c4.md) |
| `GET` | `/superAdmin/eleInvoice/getInvoiceImage` | 获取发票图片 | `superadmin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/5b5513b3dacda6e0.md) |
| `POST` | `/superAdmin/eleInvoice/invoiceConfirm` | 确认开票 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_ele_invoice_info` ... | [✨ LLM](docs/22d56238c00bd8fc.md) |
| `GET` | `/superAdmin/eleInvoice/getInvoiceType` | 获取发票类型 | `superadmin_required` | `BRANCHED` | `xhy_ele_invoice_info` | [✨ LLM](docs/6ea4b46a2290b378.md) |
| `GET` | `/superAdmin/eleInvoice/getCompanyType` | 获取协会易可选开票公司 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/74505acb55c1fd98.md) |
| `POST` | `/superAdmin/eleInvoice/saveInvoiceInfo` | 保存发票信息 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9c606ed74ba81516.md) |
| `GET` | `/superAdmin/eleInvoice/getAppIdList` | 获取appid列表 | `superadmin_required` | `COMPLEX` | `xhy_ele_invoice_info`, `xhy_user` | [✨ LLM](docs/49b4ef5aeb40948c.md) |
| `GET` | `/superAdmin/eleInvoice/getProductCodeTree` | 获取商品编码 | `superadmin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/aa8b8c9662970c38.md) |
| `GET` | `/superAdmin/eleInvoice/getLastInvoiceInfo` | 获取最新开票信息 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_chamber_order`, `zp_invoice_record` | [✨ LLM](docs/e6d26fa77d05ced1.md) |

## SuperAdminOrderController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/order/list` |  | `superadmin_required` | `COMPLEX` | `xhy_activity`, `xhy_chamber_order`, `xhy_chamber_order_item` ... | [✨ LLM](docs/128dabee6224e524.md) |
| `GET` | `/superAdmin/order/listWithInvoice` | 订单列表 携带发票信息 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_chamber_order`, `xhy_chamber_order_item` ... | [✨ LLM](docs/fa3505627ef9869a.md) |
| `GET` | `/superAdmin/order/sslList` | SSL 证书订单列表（按购买时间倒序，排序由后端固定） | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_chamber_order`, `xhy_chamber_order_item` ... | [✨ LLM](docs/500d45f422fd24b2.md) |
| `POST` | `/superAdmin/order/updateFinanceInfo` | 财务填报支付时间/收款方（服务订单对账用） | `superadmin_required` | `BRANCHED` | `xhy_chamber_order` | [✨ LLM](docs/d2c98440270086f6.md) |
| `GET` | `/superAdmin/order/dealBusiness` | 处理订单业务逻辑 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_user` ... | [✨ LLM](docs/3407cd0d19942bbe.md) |
| `POST` | `/superAdmin/order/sslConfig` | SSL证书一键配置 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_user` ... | [✨ LLM](docs/b85ba4106e7059e6.md) |
| `POST` | `/superAdmin/order/sslRedeploy` | SSL证书重新部署（不重新申请，拉取已有证书后部署） | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item` | [✨ LLM](docs/3fb793b7d9e378de.md) |
| `GET` | `/superAdmin/order/confirmPayment` | 确认已到账 并执行业务相关逻辑 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_user` ... | [✨ LLM](docs/9548b08d9af9a4cb.md) |
| `GET` | `/superAdmin/order/orderItemList` | 查询订单内容明细列表 | `superadmin_required` | `BRANCHED` | `xhy_chamber_order`, `xhy_chamber_order_item`, `zp_chamber` | [✨ LLM](docs/2155c0e01e2c7ece.md) |
| `POST` | `/superAdmin/order/updateOrderNote` | 更新订单备注 | `superadmin_required` | `BRANCHED` | `xhy_chamber_order` | [✨ LLM](docs/be8fef241f2ee1a9.md) |
| `POST` | `/superAdmin/order/voidOrder` | 作废订单 | `superadmin_required` | `BRANCHED` | `xhy_chamber_order` | [✨ LLM](docs/652fe8a04f2259a3.md) |
| `POST` | `/superAdmin/order/updatePurchaseType` | 更改购买类型 | `superadmin_required` | `BRANCHED` | `xhy_chamber_order` | [✨ LLM](docs/8101f64b99eac7d9.md) |
| `GET` | `/superAdmin/order/exportServiceOrderItems` | 按购买项导出服务订单，一条订单多个购买项时每个购买项导出为一行 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_chamber_order`, `xhy_chamber_order_item` ... | [✨ LLM](docs/b376fbf540d97663.md) |

## SuperAdminPayController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/pay/ali/refund` | 支付退款 | `superadmin_required` | `BRANCHED` | `xhy_chamber_order` | [✨ LLM](docs/fcfead6161fb71ed.md) |

## SuperAdminSmsController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/sms_recharge` |  | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_form_answer` ... | [✨ LLM](docs/47d841ca41b1eedc.md) |
| `POST` | `/superAdmin/smsCode` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/b7438d8675b41b5d.md) |
| `GET` | `/superAdmin/recharge_list` | 获取充值短信记录 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `zp_chamber`, `zp_invoice_record` ... | [✨ LLM](docs/12a7da1f313ef038.md) |

## SuperAdminSubscribeTemplateController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/subscribe/template/list` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_subscribe_template` | [✨ LLM](docs/9972ad953cb688b1.md) |
| `POST` | `/superAdmin/subscribe/template/submit` |  | `superadmin_required` | `BRANCHED` | `zp_subscribe_template` | [✨ LLM](docs/25fd9fb8a0d92516.md) |

## SuperAdminWebDeployController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/webDeploy/publishHttp` | 发布官网 HTTP 配置到 COS | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/c548a4a7c492d9a4.md) |
| `POST` | `/superAdmin/webDeploy/publishHttps` | 发布官网 HTTPS 配置和证书到 COS | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/80eb7e84b29ae903.md) |
| `POST` | `/superAdmin/webDeploy/refreshManifest` | 按 COS 现有文件重算 md5 并更新 current.json（手动改配置/证书后调用） | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/c74f861d1a9cbf7d.md) |

## SuperAdminWebReptileController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/webReptile/parseHtml` | 抓取并解析Html网页 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f15f05d763200aac.md) |

## SuperAiAgentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/aiAgent/list` | 已配置AI智能体的商会列表 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_ai_agent_config`, `zp_chamber` | [✨ LLM](docs/b8e6ad65917686cf.md) |
| `GET` | `/superAdmin/aiAgent/detail` | 租户AI智能体配置详情 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_ai_agent_config` | [✨ LLM](docs/9dc63a83c7a7be6c.md) |
| `POST` | `/superAdmin/aiAgent/saveConfig` | 保存租户AI智能体配置（名字/头像/欢迎语） | `superadmin_required` | `COMPLEX` | `xhy_ai_agent_config` | [✨ LLM](docs/c72b45e93ed40e03.md) |
| `POST` | `/superAdmin/aiAgent/toggleOnline` | 切换AI智能体上下线（下线后悬浮球隐藏、对话不可用） | `superadmin_required` | `COMPLEX` | `xhy_ai_agent_config` | [✨ LLM](docs/140835fd72923de6.md) |

## SuperAiChatRecordController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/aiChatRecord/list` | AI会话记录列表（一行=一个会话） | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/424265c1c5b7e073.md) |
| `GET` | `/superAdmin/aiChatRecord/detail` | AI咨询会话详情（原始行，手机号已掩码） | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/f1dd60d93e7e3931.md) |
| `GET` | `/superAdmin/aiChatRecord/stat` | AI咨询token按商会汇总（只统计回答行） | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/d6f903053d8bd62a.md) |

## SuperCertController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/cert/certList` | 证书列表 | `superadmin_required` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/b81bd8c4e2cb6e8d.md) |
| `POST` | `/superAdmin/cert/createCert` | 创建证书模板 | `superadmin_required` | `COMPLEX` | `xhy_dynamic_field_show`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/ff63f70d38b12aed.md) |

## SuperChamberAccountController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/account/detail` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_account_info` | [✨ LLM](docs/676f28747a384dbf.md) |
| `POST` | `/superAdmin/account/create` |  | `superadmin_required` | `COMPLEX` | `zp_chamber_account_info` | [✨ LLM](docs/950bdc6dd478a356.md) |
| `POST` | `/superAdmin/account/update` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_account_info` | [✨ LLM](docs/d0d35aa7ccc82194.md) |

## SuperChamberConfigController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/chamberConfig/globalConfig` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_global_config` | [✨ LLM](docs/6bf66c8c6ea9f1f4.md) |
| `GET` | `/superAdmin/chamberConfig/formConfig` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_global_form_config` | [✨ LLM](docs/a59e5dff457b0995.md) |
| `POST` | `/superAdmin/chamberConfig/updateGlobalConfig` |  | `superadmin_required` | `BRANCHED` | `xhy_global_config` | [✨ LLM](docs/d2dad3d991eeb493.md) |

## SuperChamberController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/chamber/branchList` | 分支机构列表 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_branch` | [✨ LLM](docs/21e541cbb6d6a465.md) |
| `GET` | `/superAdmin/chamber/list` | 协会列表 | `superadmin_required` | `BRANCHED` | `xhy_tech_support_chamber`, `zp_chamber` | [✨ LLM](docs/78bf833c5f800bb6.md) |
| `GET` | `/superAdmin/chamber/listWithLimit` | 受限的协会列表 只返回基础信息 | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/3099f5b8acc74e1b.md) |
| `GET` | `/superAdmin/chamber/otherInfo` |  | `superadmin_required` | `COMPLEX` | `xhy_member`, `xhy_user`, `zp_chamber` ... | [✨ LLM](docs/b3c0528c6f8ea5f3.md) |
| `GET` | `/superAdmin/chamber/techSupportInfo` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_tech_support_chamber` | [✨ LLM](docs/5ba4ffa38065190d.md) |
| `GET` | `/superAdmin/chamber/followList` | 协会跟进记录 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_tech_support_follow` | [✨ LLM](docs/86cbb12fb7c7485d.md) |
| `GET` | `/superAdmin/chamber/addChamberFollow` | 添加协会跟进记录 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_tech_support_follow`, `zp_chamber` | [✨ LLM](docs/cb59068c28a88d2a.md) |
| `GET` | `/superAdmin/chamber/getAll` | 协会列表 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/a00d7a3ec2ca2156.md) |
| `POST` | `/superAdmin/chamber/updateCooperateStatus` |  | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/4d016abde7b17796.md) |
| `POST` | `/superAdmin/chamber/updateSiteTransport` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/ea10a9a8caa856b7.md) |
| `POST` | `/superAdmin/chamber/updateFilings` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/7d6f6c78356b05bf.md) |
| `POST` | `/superAdmin/chamber/updateBuildStatus` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/0534800ebaef72eb.md) |
| `POST` | `/superAdmin/chamber/login` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_company`, `xhy_member` ... | [✨ LLM](docs/aae4a56a8649b8ca.md) |
| `POST` | `/superAdmin/chamber/detail` | 查询协会详情 | `superadmin_required` | `BRANCHED` | `xhy_global_config`, `xhy_mina_style_config`, `zp_chamber` | [✨ LLM](docs/4f225a11bd3ee30b.md) |
| `POST` | `/superAdmin/chamber/add` |  | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/60e24a3fc934bd98.md) |
| `POST` | `/superAdmin/chamber/update_chamber` | 保存协会信息 | `superadmin_required` | `COMPLEX` | `xhy_global_config`, `xhy_mina_style_config`, `zp_chamber` | [✨ LLM](docs/d99494c9548dc1db.md) |
| `POST` | `/superAdmin/chamber/delete` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/71dd882c79c54636.md) |
| `GET` | `/superAdmin/chamber/getWxCode` | 生成小程序码或QR码 | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/ad32153a0e371a27.md) |
| `GET` | `/superAdmin/chamber/getProductCodeTree` | 获取税收编码 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/eda07db584e3428b.md) |
| `GET` | `/superAdmin/chamber/getFavouredPolicy` | 获取税收优惠策略 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/27cba4f33d2d3750.md) |
| `POST` | `/superAdmin/chamber/insertOrUpdateElecInvoice` | 添加或更新电子发票信息 | `superadmin_required` | `COMPLEX` | `xhy_ele_invoice_info` | [✨ LLM](docs/e0fa17f85a322445.md) |
| `GET` | `/superAdmin/chamber/getElecInvoice` | 获取电子发票信息 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_ele_invoice_info` | [✨ LLM](docs/1f884c49622271a8.md) |
| `GET` | `/superAdmin/chamber/getEleAuthUrl` | 获取诺诺电子发票授权地址 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/58bcb86d705f3407.md) |
| `POST` | `/superAdmin/chamber/insertOrUpdatePrinter` | 添加或更新打印机信息 | `superadmin_required` | `BRANCHED` | `xhy_fdd_printer` | [✨ LLM](docs/999955cc7040bc41.md) |
| `GET` | `/superAdmin/chamber/getPrinter` | 获取打印机信息 | `superadmin_required` | `BRANCHED` | `xhy_fdd_printer` | [✨ LLM](docs/b97a731b1e9b7083.md) |
| `POST` | `/superAdmin/chamber/addSupportRelation` | 添加协会和技术支持关联 | `superadmin_required` | `COMPLEX` | `xhy_tech_support_chamber` | [✨ LLM](docs/8dac9a29e5b767b6.md) |

## SuperChamberFlowController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/chamber/flow/recentYear` | 从上一个归零日到现在的流量汇总 | `superadmin_required` | `COMPLEX` | `zp_chamber`, `zp_sh_flow_statis` | [✨ LLM](docs/5657c0cae42513a2.md) |
| `GET` | `/superAdmin/chamber/flow/stat` | 流量月统计 | `superadmin_required` | `BRANCHED` | `zp_sh_flow_statis` | [✨ LLM](docs/4378b878dbbd1d83.md) |
| `GET` | `/superAdmin/chamber/flow/detail` | 流量资源明细 | `superadmin_required` | `BRANCHED` | `xhy_flow_detail`, `zp_sh_flow_statis` | [✨ LLM](docs/e183b44282fecef1.md) |

## SuperChamberPaymentController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/chamber/payment/sslGoodsList` | SSL证书商品列表 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/ea283765019ffbbe.md) |
| `GET` | `/superAdmin/chamber/payment/domainGoodsList` | 域名续费商品列表 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/84516256c053da52.md) |
| `POST` | `/superAdmin/chamber/payment/productCharge` | 产品缴费 | `superadmin_required` | `COMPLEX` | `xhy_chamber_order`, `xhy_chamber_order_item`, `xhy_form_answer` ... | [✨ LLM](docs/86c2ebb98b522b1d.md) |
| `GET` | `/superAdmin/chamber/payment/productChargeList` | 产品缴费记录列表 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_chamber_order`, `xhy_chamber_order_item` ... | [✨ LLM](docs/5e7042583ae9bb9b.md) |

## SuperChamberRoutingController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/routing/list` | 系统路由列表 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_route` | [✨ LLM](docs/449c2fe91b68c8d8.md) |
| `POST` | `/superAdmin/routing/update` | 编辑/删除路由 | `superadmin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_chamber_mms_route` ... | [✨ LLM](docs/32b7463f97655bdd.md) |
| `POST` | `/superAdmin/routing/create` | 创建路由 | `superadmin_required` | `COMPLEX` | `xhy_admin_role`, `xhy_admin_role_routing`, `xhy_chamber_mms_route` ... | [✨ LLM](docs/7b42fef09979a6f9.md) |
| `POST` | `/superAdmin/routing/createPackage` | 新增插件包 | `superadmin_required` | `BRANCHED` | `xhy_route`, `xhy_route_package` | [✨ LLM](docs/f57c07103b9bdfad.md) |
| `POST` | `/superAdmin/routing/updatePackage` | 编辑插件包 | `superadmin_required` | `BRANCHED` | `xhy_route`, `xhy_route_package` | [✨ LLM](docs/ec6433231a3b2f9e.md) |
| `POST` | `/superAdmin/routing/deletePackage` | 删除插件包 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_route_package` | [✨ LLM](docs/a7f3ad0c90af1a0e.md) |
| `GET` | `/superAdmin/routing/packageList` | 插件包列表 | `superadmin_required` | `SIMPLE_CRUD` | `xhy_route_package` | [✨ LLM](docs/2ea9638adf383d98.md) |
| `GET` | `/superAdmin/routing/minaPages` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_mina_page` | [✨ LLM](docs/2b15502a37ddfb20.md) |
| `POST` | `/superAdmin/routing/createMinaPage` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_mina_page` | [✨ LLM](docs/cbb6cce500c061f2.md) |
| `POST` | `/superAdmin/routing/updateMinaPage` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_mina_page` | [✨ LLM](docs/33ad0f5b3c6d4908.md) |

## SuperCompressUrlController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/compressUrl/list` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_compress_url`, `zp_online_classroom`, `zp_training_course` | [✨ LLM](docs/8e51a3194faf9857.md) |
| `POST` | `/superAdmin/compressUrl/startCompress` |  | `superadmin_required` | `COMPLEX` | `xhy_compress_url`, `zp_online_classroom` | [✨ LLM](docs/78408168407346fe.md) |
| `ANY` | `/superAdmin/compressUrl/callback` |  | `public_ignore_path` | `COMPLEX` | `xhy_compress_url`, `zp_online_classroom` | [✨ LLM](docs/2c6f6c7db4e96708.md) |
| `POST` | `/superAdmin/compressUrl/updateCompress` |  | `superadmin_required` | `COMPLEX` | `xhy_compress_url`, `zp_online_classroom` | [✨ LLM](docs/74bc637752ad57e5.md) |
| `POST` | `/superAdmin/compressUrl/deleteCompress` |  | `superadmin_required` | `BRANCHED` | `xhy_compress_url` | [✨ LLM](docs/1443cc7119a4ed95.md) |

## SuperHelpDocController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/help/doc/create` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/97d97b9316c8651e.md) |
| `POST` | `/superAdmin/help/doc/update` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/be0891cb4ca24618.md) |
| `GET` | `/superAdmin/help/doc/detail` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_help_doc` | [✨ LLM](docs/f9819cbc871a5ec8.md) |

## SuperPayMchController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/payMch/payInfo` | 获取微信支付账号列表，不含分账子账号 | `superadmin_required` | `SIMPLE_CRUD` | `zp_pay_mch` | [✨ LLM](docs/9b24a4d57bceea7d.md) |
| `POST` | `/superAdmin/payMch/addPayInfo` | 添加微信支付账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_pay_mch` | [✨ LLM](docs/8904d31917f1c145.md) |
| `POST` | `/superAdmin/payMch/updatePayInfo` | 修改微信支付账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_pay_mch` | [✨ LLM](docs/57c365a03107b2c2.md) |
| `POST` | `/superAdmin/payMch/deletePayInfo` | 删除微信支付账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_pay_mch` | [✨ LLM](docs/124e10c68111a45d.md) |
| `GET` | `/superAdmin/payMch/getMBPayInfo` | 获取mb分账账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_pay_mch` | [✨ LLM](docs/d185a9e5a11091e2.md) |
| `GET` | `/superAdmin/payMch/getCorporateAccount` | 获取对公转账账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_corporate_account` | [✨ LLM](docs/d20c7f67c83e573a.md) |
| `POST` | `/superAdmin/payMch/saveCorporateAccount` | 保存对公转账账户 | `superadmin_required` | `COMPLEX` | `zp_corporate_account` | [✨ LLM](docs/da560855148f89e3.md) |

## SuperSetupAcceptanceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/api/setupAcceptance/check` | 按协会检查搭建验收项 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_form_field`, `xhy_global_config` ... | [✨ LLM](docs/0e06158fff044b9c.md) |

## SuperSetupChecklistController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/api/setupChecklist/detail` | 按协会查询搭建清单详情（含各步骤填写内容） | `superadmin_required` | `SIMPLE_CRUD` | `xhy_setup_checklist` | [✨ LLM](docs/883abfc9121fde0f.md) |

## SuperSupportToolController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/supportTool/batchAddWebDomain` |  | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/ae8c8274504ced68.md) |
| `POST` | `/superAdmin/supportTool/batchAddServerDomain` | 批量添加小程序服务器域名 | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/f56b306efb792120.md) |
| `GET` | `/superAdmin/supportTool/exceptionLogDetail` | 根据 traceId 查询异常日志 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_exception_log`, `xhy_user` | [✨ LLM](docs/31abac0f06308e4a.md) |
| `GET` | `/superAdmin/supportTool/exceptionLogList` | 异常日志分页列表 | `superadmin_required` | `COMPLEX` | `xhy_admin`, `xhy_exception_log`, `xhy_user` ... | [✨ LLM](docs/f5ec54fe44af24d2.md) |
| `POST` | `/superAdmin/supportTool/importExpertFormAnswerJson` | 通过json导入专家信息 | `superadmin_required` | `COMPLEX` | `xhy_actor_type_ref`, `xhy_company`, `xhy_form_answer` ... | [✨ LLM](docs/21fedb15496eb9ef.md) |
| `GET` | `/superAdmin/supportTool/attachFields` | 获取附件类型的字段列表 | `superadmin_required` | `COMPLEX` | `xhy_form_field`, `xhy_global_form_config` | [✨ LLM](docs/d5f1c712d01d704c.md) |
| `POST` | `/superAdmin/supportTool/uploadAttach` | 上传某个字段的附件 | `superadmin_required` | `COMPLEX` | `<unknown>`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/9f7de29792cf9e68.md) |
| `GET` | `/superAdmin/supportTool/checkMobileRepeat` | 获取某个协会重复的手机号数据 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/fb549b4e049d36e2.md) |
| `GET` | `/superAdmin/supportTool/certTemplates` | 获取某协会下所有证书模板 | `superadmin_required` | `SIMPLE_CRUD` | `zp_cert` | [✨ LLM](docs/7dc8be99b3415e8e.md) |
| `GET` | `/superAdmin/supportTool/certFields` | 获取证书模板字段 | `superadmin_required` | `COMPLEX` | `xhy_form_field` | [✨ LLM](docs/25d84fc94061f534.md) |
| `POST` | `/superAdmin/supportTool/uploadCertAttach` | 上传证书附件 | `superadmin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/a21406ed46ee8822.md) |
| `POST` | `/superAdmin/supportTool/fixPayStatus` | 修正订单支付状态，用户回调失败后的补救 | `superadmin_required` | `BRANCHED` | - | [✨ LLM](docs/d4afe8165a82ece5.md) |
| `POST` | `/superAdmin/supportTool/transBranchMemberJob2Chamber` | 迁移分支机构的会员的会籍到总会，同时保留管理机构的id | `superadmin_required` | `COMPLEX` | `xhy_form_answer`, `xhy_form_field`, `xhy_global_form_config` ... | [✨ LLM](docs/9a0712b7cea2bccb.md) |
| `POST` | `/superAdmin/supportTool/transBranchMemberJob2Offer` | 迁移分支机构的会员的会籍到任职 | `superadmin_required` | `COMPLEX` | `xhy_company`, `xhy_form_answer`, `xhy_form_field` ... | [✨ LLM](docs/e9d1f27e3b93aab7.md) |
| `POST` | `/superAdmin/supportTool/copyChamberData` |  | `superadmin_required` | `COMPLEX` | `xhy_apply_field`, `xhy_form`, `xhy_form_field` ... | [✨ LLM](docs/6e98d4addc3d0704.md) |

## SuperThirdOpenController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/third/create` | 创建第三方平台 | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_account` | [✨ LLM](docs/71813f0b450c97fe.md) |
| `POST` | `/superAdmin/third/update` | 编辑第三方平台 | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_account` | [✨ LLM](docs/ff498f3a201357fa.md) |
| `GET` | `/superAdmin/third/list` | 第三方平台列表 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_open_account` | [✨ LLM](docs/640d6a7a4099b1f8.md) |
| `POST` | `/superAdmin/third/delete/{id}` | 删除第三方平台 | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_account` | [✨ LLM](docs/933c49ac7546b4f8.md) |

## SuperWechatWorkController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/wechatWork/internalJsSdkConfig` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/2a7aa6b0aaed7965.md) |
| `GET` | `/superAdmin/wechatWork/supportWorkbench` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_chamber_build`, `xhy_tech_support_chamber` ... | [✨ LLM](docs/8c0af7d13edbd029.md) |
| `GET` | `/superAdmin/wechatWork/supportStaff` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_tech_support_chamber`, `xhy_user` | [✨ LLM](docs/df7a8ac04391c8d7.md) |
| `GET` | `/superAdmin/wechatWork/groupChatInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_tech_support_chamber`, `xhy_wechat_room`, `zp_chamber` ... | [✨ LLM](docs/51ba44351e761e80.md) |
| `POST` | `/superAdmin/wechatWork/bindGroupChamber` |  | `public_ignore_path` | `COMPLEX` | `xhy_tech_support_chamber`, `xhy_wechat_room`, `zp_chamber` ... | [✨ LLM](docs/345ef304cbbf3210.md) |
| `GET` | `/superAdmin/wechatWork/minaAuthInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_wechat_room`, `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/84c7f1ddcb46d279.md) |
| `GET` | `/superAdmin/wechatWork/minaIcpInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_wechat_room`, `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/2b08962e10a0bd82.md) |
| `GET` | `/superAdmin/wechatWork/phoneQuickVerifyUsage` |  | `public_ignore_path` | `COMPLEX` | `xhy_wechat_room`, `zp_chamber` | [✨ LLM](docs/fb0fa0b62f83201b.md) |
| `GET` | `/superAdmin/wechatWork/chamberBuild` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_chamber_build`, `xhy_wechat_room` | [✨ LLM](docs/f30df3ee5f249f3a.md) |
| `GET` | `/superAdmin/wechatWork/followList` |  | `public_ignore_path` | `SIMPLE_CRUD` | `xhy_tech_support_follow`, `xhy_wechat_room` | [✨ LLM](docs/dbcd2712fde2f62f.md) |
| `POST` | `/superAdmin/wechatWork/follow` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_tech_support_chamber`, `xhy_tech_support_follow` ... | [✨ LLM](docs/7e5d3064e99c1c73.md) |
| `POST` | `/superAdmin/wechatWork/followAttach` |  | `public_ignore_path` | `COMPLEX` | `xhy_wechat_room` | [✨ LLM](docs/734c4637bf9b2085.md) |
| `POST` | `/superAdmin/wechatWork/completeFollow` |  | `public_ignore_path` | `BRANCHED` | `xhy_tech_support_follow` | [✨ LLM](docs/c10fa2dd3efb5480.md) |
| `GET` | `/superAdmin/wechatWork/operatorInfo` |  | `public_ignore_path` | `COMPLEX` | `xhy_admin`, `xhy_tech_support_chamber`, `xhy_user` ... | [✨ LLM](docs/604e4fe34b736140.md) |
| `POST` | `/superAdmin/wechatWork/chamberBuild` |  | `public_ignore_path` | `COMPLEX` | `xhy_chamber_build`, `xhy_tech_support_chamber`, `xhy_wechat_room` | [✨ LLM](docs/35329fb446ec1905.md) |

## SuperWxMaController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/api/auth/goto_auth_url123` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/0a0152738f06891b.md) |
| `GET` | `/superAdmin/api/getAuthorizerBaseInfo` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/d5af92d2d4566078.md) |
| `GET` | `/superAdmin/api/getTesterList` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_tester` | [✨ LLM](docs/3fd490a111235926.md) |
| `GET` | `/superAdmin/api/getVersions` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/5d6f24f548dded0e.md) |
| `GET` | `/superAdmin/api/getAllVersionList` |  | `superadmin_required` | `SIMPLE_CRUD` | `xhy_tech_support_chamber`, `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/6a6502c32f6fe403.md) |
| `POST` | `/superAdmin/api/updateNote` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/6e9cfd817bf98724.md) |
| `GET` | `/superAdmin/api/getAccountBasicInfo` | 查询小程序认证信息 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/414823fbc282d88a.md) |
| `POST` | `/superAdmin/api/submitWxaAuth` | 提交小程序微信认证（wxa/sec/wxaauth） | `superadmin_required` | `BRANCHED` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/f5f0ab280e0d859a.md) |
| `GET` | `/superAdmin/api/queryWxaAuthProgress` | 查询小程序微信认证进度（wxa/sec/queryauth） | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/19d38df1044980f5.md) |
| `POST` | `/superAdmin/api/checkMiniProgramNickname` | 小程序名称检测 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/3c28b5a87d403bf3.md) |
| `POST` | `/superAdmin/api/uploadMiniProgramNicknameMaterial` | 上传小程序改名临时素材 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/d6342c519af95352.md) |
| `POST` | `/superAdmin/api/uploadMiniProgramHeadImageMaterial` | 上传小程序头像临时素材 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/9d8fccd9578cf574.md) |
| `POST` | `/superAdmin/api/uploadMiniProgramWxAuthMaterial` | 上传小程序微信认证补充材料 | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/93e2bb8a0495d4b8.md) |
| `POST` | `/superAdmin/api/setMiniProgramHeadImage` | 修改小程序头像 | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/771f24d3ee820105.md) |
| `POST` | `/superAdmin/api/setMiniProgramSignature` | 设置小程序功能介绍 | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/4618680324c48c42.md) |
| `POST` | `/superAdmin/api/setMiniProgramNickname` | 设置小程序名称 | `superadmin_required` | `COMPLEX` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/7950ea1297eb5e5b.md) |
| `POST` | `/superAdmin/api/getMiniProgramNicknameAuditStatus` | 查询小程序名称审核状态 | `superadmin_required` | `BRANCHED` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/d94fa2c5632b3f5d.md) |
| `GET` | `/superAdmin/api/getIcpEntranceInfo` | 查询小程序ICP备案状态 | `superadmin_required` | `BRANCHED` | `zp_chamber_version` | [✨ LLM](docs/d23b6b72dc983ef2.md) |
| `GET` | `/superAdmin/api/getAuthorizerInfo` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/128000dd4a9baf92.md) |
| `GET` | `/superAdmin/api/auth/goto_auth_url` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/866ac28de545f19e.md) |
| `GET` | `/superAdmin/api/auth/jump` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version`, `zp_wx_mp_authorize` | [✨ LLM](docs/56474a3a3993c300.md) |
| `GET` | `/superAdmin/api/auth/fastRegister/goto_auth_url` | 获取复用公众号快速注册小程序的授权URL | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/bfc22d47ad7f7a20.md) |
| `GET` | `/superAdmin/api/auth/fastRegister/jump` |  | `public_ignore_path` | `COMPLEX` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/c859ce296b8350f1.md) |
| `GET` | `/superAdmin/api/modifyDomain` |  | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/375baddda6cb0948.md) |
| `POST` | `/superAdmin/api/addWebDomain` |  | `superadmin_required` | `COMPLEX` | `zp_chamber` | [✨ LLM](docs/8418fed2e346dbf4.md) |
| `GET` | `/superAdmin/api/getVersion` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/d8c3c75d7a5b1a64.md) |
| `GET` | `/superAdmin/api/getTemplateList` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/7b8cc585a25d7045.md) |
| `POST` | `/superAdmin/api/deleteTemplate` | 删除代码模板 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/4d9d52e2159a5497.md) |
| `POST` | `/superAdmin/api/promoteLatestDraftToTemplate` |  | `public_ignore_path` | `TRIVIAL` | - | [✨ LLM](docs/306f943014bce8d2.md) |
| `GET` | `/superAdmin/api/getDomain` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/842b2a936740f6b3.md) |
| `POST` | `/superAdmin/api/changeVisitstatus` |  | `superadmin_required` | `BRANCHED` | `zp_chamber` | [✨ LLM](docs/9faa83e202cb38b8.md) |
| `GET` | `/superAdmin/api/getTestQrcode` |  | `superadmin_required` | `COMPLEX` | `zp_chamber_version` | [✨ LLM](docs/db6ed978e413ea19.md) |
| `GET` | `/superAdmin/api/codeCommit` |  | `superadmin_required` | `BRANCHED` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/4f1d547767564299.md) |
| `POST` | `/superAdmin/api/updateOrgType` | 更新小程序版本类型 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/553367b0a3d75327.md) |
| `GET` | `/superAdmin/api/bindTester` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_tester` | [✨ LLM](docs/ebb0f4cbf58d52cd.md) |
| `GET` | `/superAdmin/api/unbindTester` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_open_tester` | [✨ LLM](docs/8678007badba3905.md) |
| `POST` | `/superAdmin/api/applyPrivacy` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/1c12dd282e6f2e77.md) |
| `GET` | `/superAdmin/api/getPrivacyStatus` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/9cb4be99f90c0d4f.md) |
| `GET` | `/superAdmin/api/applyPlugin` |  | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/1f31fa12007ac531.md) |
| `POST` | `/superAdmin/api/uploadMediaToCodeAudit` | 上传提审素材 | `superadmin_required` | `BRANCHED` | - | [✨ LLM](docs/fe82ef7a22ec128d.md) |
| `POST` | `/superAdmin/api/submitAudit` | 将第三方提交的代码包提交审核 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/3d0046975ba8ba49.md) |
| `POST` | `/superAdmin/api/speedupCodeAudit` | 审核加急 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/4028f0bf209cd9a0.md) |
| `GET` | `/superAdmin/api/getLatestAuditStatus` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_chamber_version` | [✨ LLM](docs/234d0f603c90063a.md) |
| `POST` | `/superAdmin/api/releaseAudited` |  | `superadmin_required` | `COMPLEX` | `zp_chamber_version` | [✨ LLM](docs/f5dd7bd98a96e775.md) |
| `POST` | `/superAdmin/api/revertCodeRelease` |  | `superadmin_required` | `BRANCHED` | `zp_chamber_version` | [✨ LLM](docs/83a11609edfdcea2.md) |
| `POST` | `/superAdmin/api/undoCodeAudit` |  | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber_version` | [✨ LLM](docs/8f38fef8188baffb.md) |
| `GET` | `/superAdmin/api/getPageList` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/7e81676389dfd3ad.md) |
| `GET` | `/superAdmin/api/getCategoryList` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/534d20d7d46288b9.md) |
| `GET` | `/superAdmin/api/getAccessToken` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/b487b4d5611ab21a.md) |

## SuperWxOpenController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/open/list` | 小程序和授权公众号列表 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber`, `zp_wx_mp_authorize` | [✨ LLM](docs/2add98e51f2a23f8.md) |
| `POST` | `/superAdmin/open/deleteMp` | 删除授权的公众号 | `superadmin_required` | `SIMPLE_CRUD` | `zp_wx_mp_authorize` | [✨ LLM](docs/ec1a4bd9598dd8b0.md) |
| `POST` | `/superAdmin/open/unbinding` | 解绑小程序或公众号到开放账户 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/e89dd7aa972ef066.md) |
| `GET` | `/superAdmin/open/getComponentAccessToken` |  | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/339279466517d079.md) |
| `GET` | `/superAdmin/open/getAccessToken` | 获取小程序或公众号的访问令牌 | `superadmin_required` | `TRIVIAL` | - | [✨ LLM](docs/0aee4ef09bf92af6.md) |
| `GET` | `/superAdmin/open/bindingOpen` | 创建开放账户，并绑定小程序到开放账户 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/861f9458e70678ae.md) |
| `POST` | `/superAdmin/open/bindingMiniApp` | 绑定小程序到开放账户 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/be63a72f7c96e022.md) |
| `GET` | `/superAdmin/open/getMiniApp` | 获取小程序绑定的开放账户下所有的应用 | `superadmin_required` | `SIMPLE_CRUD` | - | [✨ LLM](docs/ec3efcf0b4dc8e59.md) |
| `POST` | `/superAdmin/open/saveWebDomain` | 添加业务域名 | `superadmin_required` | `SIMPLE_CRUD` | `zp_chamber` | [✨ LLM](docs/e2dc82b9126092f0.md) |

## SuperWxOpenNotifyController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `ANY` | `/superAdmin/wx_auth_notice` |  | `public_ignore_path` | `BRANCHED` | `zp_wx_mp_authorize` | [✨ LLM](docs/05b42c4bf4bd015a.md) |
| `ANY` | `/superAdmin/{appId}/wx_msg_notice` |  | `public_ignore_path` | `TRIVIAL` | - | [✨ LLM](docs/c50a535ed17e2bca.md) |

## SuperXinChaChaController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/superAdmin/xinchacha/getProduct` | 获取用户可提交产品 | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/8a203d6e85101644.md) |
| `POST` | `/superAdmin/xinchacha/submitOrder` | 提交证书订单 | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/7904da4b8c0d2d66.md) |
| `GET` | `/superAdmin/xinchacha/getCertificate` | 获取证书信息 | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/83d409821f692d74.md) |
| `GET` | `/superAdmin/xinchacha/getValidationValue` | 获取域名验证值 | `superadmin_required` | `COMPLEX` | - | [✨ LLM](docs/6775d017ccde5fb0.md) |

## SuperXinChaChaEventController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/superAdmin/xinchacha/eventCallback` | 信查查事件推送回调 | `public_ignore_path` | `COMPLEX` | `xhy_chamber_order`, `zp_chamber` | [✨ LLM](docs/759f327f73db7158.md) |
| `POST` | `/superAdmin/xinchacha/autoUpdateCallback` | 信查查自动更新回调 | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/67986d3e1c7bda68.md) |
