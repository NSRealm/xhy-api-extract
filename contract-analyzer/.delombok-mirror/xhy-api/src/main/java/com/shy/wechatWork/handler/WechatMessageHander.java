package com.shy.wechatWork.handler;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.db.entity.ZpWechatWork;
import com.shy.db.entity.ZpWechatWorkMapping;
import com.shy.db.service.WechatWorkService;
import com.shy.common.util.RedisBlockQueue;
import com.shy.common.util.WechatWorkUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

@Component
public class WechatMessageHander implements CommandLineRunner {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private RedisBlockQueue redisBlockQueue;
    @Resource
    private WechatWorkService wechatWorkService;
    @Resource
    private WechatWorkUtil wechatWorkUtil;

    @Override
    public void run(String... args) {
        redisBlockQueue.bRPopLPush(WechatWorkUtil.REDIS_KEY_CONTACT_MSG, (val) -> {
            logger.info("============消息队列处理=============" + val);
            // 在这里处理具体的业务逻辑
            try {
                JSONObject result = JSONObject.parseObject(val);
                if ("wechatCallBack".equals(result.getString("type"))) {
                    //企业微信回调新增或者删除联系人事件
                    wechatWorkService.dealWechatMsg(result.getJSONObject("content"));
                } else if ("suiteAuth".equals(result.getString("type"))) {
                    //客户从应用市场授权访问
                    wechatWorkService.auth(result.getString("authCode"), null);
                } else if ("syncMapping".equals(result.getString("type"))) {
                    //添加新用户后，判断新用户是否已经同步过映射关系，如果没有映射关系，则全量同步当前协会客户关系
                    Integer shId = result.getInteger("shId");
                    ZpWechatWorkMapping mapping = null;
                    if (result.containsKey("externalUserId")) {
                        String externalUserId = result.getString("externalUserId");
                        mapping = wechatWorkService.findByExternalUserId(shId, externalUserId);
                        if (mapping == null) {
                            ZpWechatWork wechatWork = wechatWorkService.findByShId(shId);
                            //获取pendingId,使用pendingId做映射
                            JSONArray array = new JSONArray();
                            array.add(externalUserId);
                            JSONArray resObj = wechatWorkUtil.exTernalToPendingId(array, wechatWork.getCorpId(), wechatWork.getPermanentCode());
                            if (resObj != null && resObj.size() > 0) {
                                String pendingId = resObj.getJSONObject(0).getString("pending_id");
                                mapping = wechatWorkService.findByPendingId(shId, pendingId);
                                if (mapping != null) {
                                    //将映射表的externalUserId填入
                                    ZpWechatWorkMapping updateMapping = new ZpWechatWorkMapping();
                                    updateMapping.setId(mapping.getId());
                                    updateMapping.setExternalUserId(externalUserId);
                                    updateMapping.setUpdateTime(new Date());
                                    wechatWorkService.updateWechatWorkMapping(updateMapping);
                                }
                            }
                        }
                    }
                    //如果没有找到映射关系则将当前协会全量同步
                    if (mapping == null) {
                        wechatWorkService.syncMapping(shId);
                    }
                }
            } catch (Exception e) {
                logger.error("==========企业微信消息处理异常：{}", e.getMessage());
            }
        });
    }
}
