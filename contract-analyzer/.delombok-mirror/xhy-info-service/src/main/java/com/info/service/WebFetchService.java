package com.info.service;

import com.info.entity.bo.XhyWebFetchRecordBo;
import com.info.entity.common.XhyPage;
import com.info.entity.vo.XhyWebFetchRecordVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface WebFetchService {

    XhyPage<XhyWebFetchRecordVo> getPage(Integer shId, Integer page, Integer size);

    List<XhyWebFetchRecordBo> getCurNum(Integer[] ids);

    int stopWebFetch(Integer id);

}
