package com.shy.db.service;

import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyMemberDepartApplyType;
import com.shy.db.vo.MemberDepartApplyFormConfigVo;

import java.util.List;

public interface MemberDepartApplyTypeService {

    /**
     * 退会申请类型列表。个人、单位各一条，不存在时补齐。
     */
    List<XhyMemberDepartApplyType> applyTypes(Integer shId);

    /**
     * 按会员类型查询退会申请类型，不存在返回 null。
     */
    XhyMemberDepartApplyType getByMemberType(Integer shId, Integer memberType);

    /**
     * C 端按会员查询退会表单配置，未初始化时 formId 为空。
     */
    MemberDepartApplyFormConfigVo getFormConfig(Integer shId, Long memberId);

    /**
     * 上传或清空退会申请 Word 模板。
     */
    void updateDocTemplate(Integer shId, Integer id, String docTemplate);

    /**
     * 退会表单中尚未配置的默认字段，供后台「添加字段」勾选恢复。
     */
    List<XhyFormField> getChosenAbleDefaultFields(Integer shId, Long formId);
}
