package com.shy.db.service;

import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.db.entity.XhyActorTypeRef;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.vo.ActorTypeVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 从业只读查询（member 域内）。
 */
public interface PractitionerQueryService {

    List<PractitionerInfo> getPractitionerInfoBySubjectId(Integer shId, Long subjectId, Integer subjectType);

    /**
     * 按 id 查从业类型（评价等级展示要用类型信息）
     */
    ActorTypeVo getTypeInfo(Long practitionerType);

    Map<Long, List<PractitionerInfo>> getCompanyPractitionerType(Integer shId, List<Long> companyIds);

    /**
     * 按从业类型查询已审核通过的从业主体id集合
     *
     * @param shId        协会id
     * @param typeId      从业类型id（xhy_practitioner_type.id）
     * @param subjectType 从业主体类型 1 个人（返回 userId）、2 单位（返回 companyId）
     * @return 从业主体id集合
     */
    List<Long> getApprovedSubjectIds(Integer shId, Long typeId, Integer subjectType);

    /**
     * 取从业主体当前有效的登记记录（status=1、auditStatus=1、按 create_time desc 取一条）；
     * 原 PractitionerRegistrationService#getEffectiveRegistration 原样下沉，供 PractitionerFormService 直用（#4049 环5）
     */
    XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId);

    /**
     * 按 id 批量取从业主体（原 PractitionerFormService#findPractitionerByIds 原样下沉）
     */
    List<XhyPractitioner> findPractitionerByIds(List<Long> practitionerIds);

    /**
     * 从业表单详情（含字段答案、待审答案、类型与证书信息）；
     * 原 PractitionerFormService#practitionerDetail 两个重载原样下沉，供只读装配方直用（#4049 环5）
     */
    PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId);

    PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers);

    /**
     * 从业登记详情（主体详情 + 登记表单答案 + 单位/登记类型展示字段）；
     * 原 PractitionerRegistrationService#getRegistrationDetail 原样下沉，供 PractitionerFormService 直用（#4049 环5）
     */
    PractitionerFormDto getRegistrationDetail(Long regId);

    /**
     * 取某条从业记录对应的**主体与类型归属**。
     * <p>
     * 拆表后 {@code xhy_practitioner} 不再自带 {@code subject_id} / {@code type}，
     * 归属改为独立表 {@code xhy_actor_type_ref}，且两者**共享同一个 id**，
     * 所以按从业记录 id 就能取到归属行。
     * <p>
     * **不过滤 deleted**：关联被解除（软删）之后，历史从业记录仍要能显示出它当时属于谁、属于哪个类型。
     * <p>
     * 实现已下沉到主体域的 {@code ActorTypeRefService}（归属表的唯一入口）；这里保留方法是为了
     * 不让十余处调用方改签名，**新代码请直接用 {@code ActorTypeRefService}**。
     *
     * @return 不存在时返回 null（理论上不该发生：从业记录与关联行是同一事务里成对建立的）
     */
    XhyActorTypeRef getActorTypeRef(Long practitionerId);

    /**
     * 批量取归属行（key = 从业记录 id），给列表/循环场景用，**避免逐条查库**。
     * <p>
     * 入参会做空值与去重处理；返回的 Map 只包含查到的行。
     */
    Map<Long, XhyActorTypeRef> getActorTypeRefMap(Collection<Long> practitionerIds);

}
