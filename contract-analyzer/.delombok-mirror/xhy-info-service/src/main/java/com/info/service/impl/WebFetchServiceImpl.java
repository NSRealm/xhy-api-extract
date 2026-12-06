package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.ChamberClient;
import com.info.dao.XhyWebFetchRecordDao;
import com.info.entity.bo.XhyWebFetchRecordBo;
import com.info.entity.common.XhyPage;
import com.info.entity.vo.XhyWebFetchRecordVo;
import com.info.service.WebFetchService;
import com.shy.common.bo.ChamberBo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WebFetchServiceImpl implements WebFetchService {
    @Resource
    private XhyWebFetchRecordDao webFetchRecordDao;
    @Resource
    private ChamberClient chamberClient;

    @Override
    public XhyPage<XhyWebFetchRecordVo> getPage(Integer shId, Integer page, Integer size) {
        XhyPage<XhyWebFetchRecordVo> rsPage = webFetchRecordDao.getByShId(shId, page, size);
        if(CollUtil.isNotEmpty(rsPage.getRecords())){
            List<Integer> shIds = rsPage.getRecords().stream().map(XhyWebFetchRecordVo::getShId).collect(Collectors.toList());
            Map<Integer, ChamberBo> chamberMap = chamberClient.getChamberByIds(shIds);
            rsPage.getRecords().forEach(e -> e.setShName(chamberMap.getOrDefault(e.getShId(), new ChamberBo()).getName()));
        }
        return rsPage;
    }

    @Override
    public List<XhyWebFetchRecordBo> getCurNum(Integer[] ids) {
        if (ids.length == 0) {
            return null;
        }
        return webFetchRecordDao.getCurNum(Arrays.asList(ids));
    }

    @Override
    public int stopWebFetch(Integer id) {
        XhyWebFetchRecordBo webFetchRecord = new XhyWebFetchRecordBo();
        webFetchRecord.setId(id);
        webFetchRecord.setStatus(-2);
        webFetchRecord.setEndTime(new Date());
        webFetchRecordDao.updateById(webFetchRecord);
        return 1;
    }
}
