//package com.shy.superAdmin.service;
//
//import com.shy.db.dao.XhyWebFetchRecordMapper;
//import com.shy.db.entity.XhyWebFetchRecord;
//import com.shy.db.util.ZPExample;
//import com.shy.db.vo.XhyWebFetchRecordVo;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.Arrays;
//import java.util.Date;
//import java.util.List;
//
//@Service
//public class WebFetchService {
//    @Autowired
//    private XhyWebFetchRecordMapper webFetchRecordMapper;
//
//    public List<XhyWebFetchRecordVo> getList(Integer shId) {
//        return webFetchRecordMapper.selectList(shId);
//    }
//
//    public List<XhyWebFetchRecord> getCurNum(Integer[] ids) {
//        if (ids.length == 0) {
//            return null;
//        }
//        ZPExample example = new ZPExample(XhyWebFetchRecord.class);
//        example.or().andIn("id", Arrays.asList(ids));
//        example.selectProperties("id", "status", "curNum", "totalNum", "endTime");
//        example.setOrderByClause("start_time desc");
//        return webFetchRecordMapper.selectByExample(example);
//    }
//
//    public int stopWebFetch(Integer id) {
//        XhyWebFetchRecord webFetchRecord = new XhyWebFetchRecord();
//        webFetchRecord.setId(id);
//        webFetchRecord.setStatus((byte) -2);
//        webFetchRecord.setEndTime(new Date());
//        return webFetchRecordMapper.updateByPrimaryKeySelective(webFetchRecord);
//    }
//}
