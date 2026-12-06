//package com.shy.admin.task;
//
//import com.github.binarywang.wxpay.config.WxPayConfig;
//import com.github.binarywang.wxpay.service.WxPayService;
//import com.shy.db.dao.TkPayMchMapper;
//import com.shy.db.entity.TkPayMch;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//
///**
// * @author lxl
// * @Description 定时任务获取微信支付流水
// * @createTime 2026年04月07日 09:55:00
// */
//@Slf4j
//@Component
//public class WechatFundFlowTask {
//    @Autowired
//    private TkPayMchMapper payMchMapper;
//    @Autowired
//    private WxPayService wxPayService;
//
//    /**
//     * 定期获取子商户的交易明细
//     */
////    @Scheduled(cron = "0 0 10 * * ?")
////    @Scheduled(fixedDelay = 3000)
//    @Transactional(rollbackFor = Exception.class)
//    public void addWechatFundFlow() {
//        log.info("===================定时任务获取微信支付流水=================");
////        if (!CommonUtil.isAppOne()) {
////            return;
////        }
//        List<TkPayMch> mchList = payMchMapper.selectAll();
//        for (TkPayMch mch : mchList) {
//            try {
//                if (mch.getType() != 2) {
//                    continue;
//                }
//                WxPayConfig config = wxPayService.getConfig();
//                config.setStrictlyNeedWechatPaySerial(true);
//                config.initApiV3HttpClient();
//                String url = "https://api.mch.weixin.qq.com/v3/bill/sub-merchant-fundflowbill?sub_mchid=%s&bill_date=%s&account_type=BASIC&algorithm=AEAD_AES_256_GCM";
//                url = String.format(url, mch.getMchId(), "2026-03-17");
//                String string = wxPayService.getV3(url);
//                System.out.println(string);
//            } catch (Exception e) {
//                log.error("定时任务获取微信支付流水:", e);
//            }
//        }
//    }
//}
