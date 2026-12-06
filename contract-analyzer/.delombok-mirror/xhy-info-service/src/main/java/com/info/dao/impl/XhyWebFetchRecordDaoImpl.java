package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyWebFetchRecordDao;
import com.info.entity.bo.XhyWebFetchRecordBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebFetchRecord;
import com.info.entity.vo.XhyWebFetchRecordVo;
import com.info.mapper.XhyWebFetchRecordMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author 
 * @since 2025-05-07
 */
@Service
public class XhyWebFetchRecordDaoImpl extends XhyBaseDaoImpl<XhyWebFetchRecordMapper, XhyWebFetchRecord, XhyWebFetchRecordBo> implements XhyWebFetchRecordDao {

    @Resource
    private XhyWebFetchRecordMapper webFetchRecordMapper;

    @Override
    public List<XhyWebFetchRecordBo> getCurNum(List<Integer> ids) {
        LambdaQueryWrapper<XhyWebFetchRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyWebFetchRecord::getId, ids);
        wrapper.select(XhyWebFetchRecord::getId, XhyWebFetchRecord::getStatus, XhyWebFetchRecord::getCurNum, XhyWebFetchRecord::getTotalNum, XhyWebFetchRecord::getEndTime);
        wrapper.orderByDesc(XhyWebFetchRecord::getStartTime);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyWebFetchRecordVo> getByShId(Integer shId, Integer page, Integer size) {
        XhyPage<XhyWebFetchRecordVo> rsPage = new XhyPage<>(page, size);
        return webFetchRecordMapper.getByShId(rsPage, shId);
    }

}
