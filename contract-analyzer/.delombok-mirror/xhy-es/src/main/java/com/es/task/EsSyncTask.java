package com.es.task;

import com.es.service.ArticleService;
import com.es.service.InfoSetService;
import com.es.service.MemberService;
import com.shy.common.bo.ChamberBo;
import com.shy.common.client.ChamberClient;
import com.shy.common.enums.Constants;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;

@Component
public class EsSyncTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EsSyncTask.class);
    @Resource
    private ArticleService articleService;
    @Resource
    private InfoSetService infoSetService;
    @Resource
    private MemberService memberService;
    @Resource
    private ChamberClient chamberClient;

    /**
     * 将article内容同步到es
     */
    @Scheduled(fixedDelay = 30 * 1000)
    public void syncArticle() {
        if (Constants.isDev()) {
            return;
        }
        log.info("=================开始将article内容同步到es===============");
        articleService.syncArticleToEs();
        log.info("=================结束将article内容同步到es===============");
    }

    /**
     * 将信息查询内容同步到es
     */
    @Scheduled(fixedDelay = 3 * 60 * 1000)
    public void syncInfoSet() {
        if (Constants.isDev()) {
            return;
        }
        log.info("=================开始将infoSet内容同步到es===============");
        List<ChamberBo> chamberList = chamberClient.getAll();
        for (ChamberBo chamber : chamberList) {
            if (chamber.getCooperateStatus() && chamber.getId() != 500) {
                try {
                    infoSetService.syncInfoSetToEs(chamber.getId());
                } catch (Exception e) {
                    log.error("同步shId:{}的info_set出错", chamber.getId(), e);
                }
            }
        }
        //最后同步500
        try {
            infoSetService.syncInfoSetToEs(500);
        } catch (Exception e) {
            log.error("同步shId:500的info_set出错", e);
        }
        log.info("=================结束将infoSet内容同步到es===============");
    }

    /**
     * 将会员表单信息同步到es
     */
    @Scheduled(fixedDelay = 3 * 60 * 1000)
    public void syncMember() {
        log.info("=================开始将member内容同步到es===============");
        List<ChamberBo> chamberList = chamberClient.getAll();
        for (ChamberBo chamber : chamberList) {
            if (chamber.getCooperateStatus()) {
                if (!Constants.isProd() && chamber.getId() != 624) {
                    continue;
                }
                try {
                    memberService.syncMemberToEs(chamber.getId(), 1);
                    memberService.syncMemberToEs(chamber.getId(), 2);
                } catch (Exception e) {
                    log.error("同步shId:{}的member出错", chamber.getId(), e);
                }
            }
        }
    }
}
