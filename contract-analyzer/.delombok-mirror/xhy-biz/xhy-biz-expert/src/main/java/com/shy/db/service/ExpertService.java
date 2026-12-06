package com.shy.db.service;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.bo.ExpertExportBo;
import com.shy.common.bo.ExpertSearchBo;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.PcExpertSearchBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.ExpertStatusEnum;
import com.shy.db.vo.ExpertGuideInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
public interface ExpertService {

    Map<String, Object> getList(Integer shId, String keyword, Integer tagId, Integer page, Integer size);

    void delete(Long id);

    void delete(Long id, Integer shId);

    List<String> importExpert(MultipartFile file, Integer shId) throws IOException;

    /**
     * 按专家类型导入：字段与归属都按该类型，一次只导一个类型
     */
    List<String> importExpert(MultipartFile file, Integer shId, Long actorTypeId) throws IOException;

    Integer getMaxSort(Integer shId);

    void updateSort(Long id, Integer sortOrder);

    void updateSort(Long id, Integer sortOrder, Integer shId);

    Map<String, Object> getGuideList(Integer shId, String keyword, Integer tagId, Boolean publishStatus, Integer page, Integer size, Integer isShow);

    List<Long> getExpertIdsByTagId(Integer shId, Integer tagId);

    ExpertGuideInfo getGuideDetail(Integer id);

    ExpertGuideInfo getGuideDetail(Integer id, Integer shId);

    void createGuide(ZpExpertGuide guide);

    void updateGuide(ZpExpertGuide guide);

    void guidePublish(Integer id, Boolean publishStatus);

    void guidePublish(Integer id, Boolean publishStatus, Integer shId);

    void guideBatchPublish(Integer shId, List<Integer> ids, Boolean publishStatus);

    void guideDelete(Integer id);

    void guideDelete(Integer id, Integer shId);

    void deleteExpertGuideByIds(Integer shId, List<Integer> ids);

    void updateGuideSort(Integer id, Integer sortOrder);

    void updateGuideSort(Integer id, Integer sortOrder, Integer shId);

    ExpertGuideInfo getGuideExist(Long expertId);

    ExpertGuideInfo getGuideExist(Long expertId, Integer shId);

    Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> existUserIds);

    void processExpertTagItems(Long id, Integer shId, List<Integer> classificationIds);

    void batchDelete(Integer shId, List<Long> ids);

    void batchUpdateTags(Integer shId, List<Long> expertIds, List<Integer> tagIds);

    void batchCreateGuide(Integer shId);

    ZpExpertInfo getByUserId(Long userId);

    /**
     * 指定商协会下、与登录用户绑定的专家档案（正常状态、未删除）
     */
    ZpExpertInfo getByUserIdAndShId(Long userId, Integer shId);

    Map<String,Object> getGuideListForPc(Integer shId, Integer tagId, String keyword, Integer page, Integer size);

    /**
     * 按专家类型生成导入模板；0/空 = 默认专家类型
     */
    String getExcelTemplate(Integer shId, Long actorTypeId);

    /**
     * 导出专家信息
     *
     * @param exportBo 导出参数：沿用专家库列表的搜索条件（关键字/分类/更多搜索/专家类型），叠加是否带附件与勾选的专家id
     * @param userId   当前登录人id
     */
    void exportExpert(ExpertExportBo exportBo, Long userId);

    /**
     * 导出到指定路径
     * @return
     */
    void exportExpertWithDefinitePath(Integer shId, List<Long> expertIds, String keyword, Integer tagId, Boolean needAttachments,
                                      String saveKey, Long taskId);

    List<ExpertSimpleInfo> getExpertsByShId(Integer shId, String keyword);

    List<ZpExpertInfo> getExpertByIds(Integer shId, List<Long> expertIds);

    List<ExpertReviewVo> getExpertReviewsByIds(Integer shId, List<Long> expertIds);

    void updateAllExpertSort(Integer shId);

    BatchCreateCertResultBo batchCreateCert(Integer shId);

    void genExpertCert(Integer shId, Long expertId);

    Map<Long, Map<Long, List<List<FormFieldBo>>>> getExpertFields(Integer shId, Long expertId);

    Map<Long, List<List<FormFieldBo>>> getExpertFieldMap(Integer shId, Long userId);

    void batchInsert(List<ExpertFormDto> addExpertInfos, Integer shId);

    void batchUpdate(List<ExpertFormDto> updateExpertInfos, Integer shId);

    ZpExpertInfo getExpertById(Long id);

    List<ZpExpertInfo> findByExpertNos(Integer shId, List<String> expertNos);

    void batchUpdate(List<ZpExpertInfo> expertInfos);

    List<ZpExpertInfo> findWithOutExpertNo(Integer shId, List<Long> expertInfoIds);

    Map<String, Object> getListWithFields(ExpertSearchBo expertSearchBo, Long userId);

    List<ExpertSimpleInfo> getExpertsByCondition(ExpertSearchBo expertSearchBo, Long userId);

    void batchGenExpertNo(Integer shId, List<Long> expertInfoIds, String lockKey);

    ExpertFormInfo expertDetail(Integer shId, Long expertId);

    /**
     * 新增专家用的空白页签（不含答案），按所选专家类型出「个人信息」页字段。
     *
     * @param actorTypeId 人员类型id；空或 0 = 默认专家类型，页签与专家表单原样一致
     */
    List<FormPageBo> getExpertFormPages(Integer shId, Long actorTypeId);

    void saveExpertInfo(ExpertFormInfo expertFormInfo);

    /**
     * 秘书处手工添加 / 编辑专家：**必须先选专家类型**（{@code actorTypeId} 不能为空，0 表示默认专家类型），
     * 且所选类型必须是该协会启用中的专家类型。
     * <p>
     * 与 {@link #saveExpertInfo(ExpertFormInfo)} 的差别只在"类型必选且可用"这道校验：
     * 审核入库的类型来自申请记录（提交时已归一），不能用这条规则拦。
     */
    void saveExpertInfoByAdmin(ExpertFormInfo expertFormInfo);

    List<ExpertSimpleInfo> getByIds(Integer shId, List<Long> expertIds);

    List<ExpertSimpleInfo> getByUsername(Integer shId, String keyword);

    /**
     * @return 0 审核中 1 修改成功
     */
    Integer updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Long userId);

    void auditField(Long id, Integer auditStatus, String auditRemark);

    void updateMcId(Integer shId, List<ZpMemberCert> mcs);

    /**
     * 更新专家状态
     * @param expertId
     * @param statusEnum
     */
    boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum);

    boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum, Integer shId);

    /**
     * 专家风采 根据姓名整理排序值
     * @param shId
     */
    void guideSort(Integer shId, String sortBy);

    /**
     * 获取专家可用的统计字段
     * @param shId
     * @return
     */
    List<XhyFormField> getStatFields(Integer shId);

    /**
     * 专家字段统计结果
     * @return
     */
    List<FieldStatVo> fieldStat(Integer shId, Long fieldId);

    List<SearchFieldVo> getSearchField(Integer shId);

    Map<String, Object> getExpertListForPc(Integer mappingShId, PcExpertSearchBo expertSearchBo);

    ExpertSimpleInfo expertDetailForPc(Integer mappingShId, Long expertId);

    void batchUpdateThumbImg(Integer shId, List<Integer> ids, String thumbImg);

    Map<Long, List<FormAnswerItem>> bringFieldAnswers(Integer shId, Long formId, Long userId);

    void updateExpertInfoByForm(ZpExpertInfo expert, List<FormFieldBo> answers);

    String genExpertNo(Integer shId, Long expertInfoId);
}
