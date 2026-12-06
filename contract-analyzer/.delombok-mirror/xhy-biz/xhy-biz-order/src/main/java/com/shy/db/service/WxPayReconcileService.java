package com.shy.db.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.Map;

public interface WxPayReconcileService {

    Map<String, Object> list(Integer shId, Date startTime, Date endTime, Integer status, Integer page, Integer limit);

    Map<String, Object> detail(Integer shId, Long reconcileId);

    Map<String, Object> checkDate(Integer shId, String billDate);

    Map<String, Object> importBill(Integer shId, String billDate, MultipartFile file);

    void clear(Integer shId, Long reconcileId, String billDate);

    void rerun(Integer shId, Long reconcileId);

    void updateDetail(Integer shId, Long detailId, String matchResult, String remark);
}
