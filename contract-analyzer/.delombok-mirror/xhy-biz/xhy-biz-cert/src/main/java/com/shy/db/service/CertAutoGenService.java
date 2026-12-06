package com.shy.db.service;

import com.shy.common.dto.MemberCertImgDto;
import com.shy.db.entity.XhyCertAutoGenRecord;
import com.shy.db.entity.ZpMemberCert;

import java.util.List;
import java.util.Map;

/**
 * 证书图片自动生成域。
 * <p>
 * 职责包括：按模板批量/单条触发出图、出图任务队列与记录、回调写入证书图片。
 * 不含模板定义（见 {@link CertTemplateService}）与实例 CRUD（见 {@link MemberCertService}）。
 */
public interface CertAutoGenService {

    void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts);

    /**
     * @param taskSource 任务来源，见 {@link com.shy.db.enums.CertAutoGenTaskSourceEnum}
     */
    void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts, Integer taskSource);

    void certAutoGenerateImg(Integer shId, Integer certId);

    void certAutoGenerateImgById(Integer shId, Integer certId, List<Long> memberCertIds);

    void certImgTaskComplete(Integer certId, Integer recordId);

    void saveAutoCertImg(MemberCertImgDto dto);

    Map<String, Object> certAutoGenerateRecord(Integer shId, Integer page, Integer size);

    /**
     * 拉取指定来源的待处理生图任务
     *
     * @param taskSource 见 {@link com.shy.db.enums.CertAutoGenTaskSourceEnum}，null 按人工/即时处理
     */
    XhyCertAutoGenRecord getCertGenTodoRecord(Integer taskSource);

    void updateCertGenRecord(XhyCertAutoGenRecord certGenRecord);
}
