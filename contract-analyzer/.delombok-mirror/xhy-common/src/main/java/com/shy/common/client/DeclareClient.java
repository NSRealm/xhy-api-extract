package com.shy.common.client;

import com.shy.common.bo.FormBo;
import com.shy.common.dto.DeclareCertFillDto;
import com.shy.common.dto.DeclareRecordResultLabelDto;
import com.shy.common.dto.DeclareResultTypeDto;
import com.shy.common.dto.ExpertGroupDto;
import com.shy.common.dto.ExpertReviewCloseRoundRequest;
import com.shy.common.dto.ExpertReviewMigrationApplyRoundRequest;
import com.shy.common.dto.ExpertReviewMigrationApplyRoundResult;
import com.shy.common.dto.ExpertReviewOpenRoundRequest;
import com.shy.common.dto.ExpertReviewOpenRoundResult;
import com.shy.common.dto.ExpertReviewSubmitRequest;
import com.shy.common.dto.ExpertReviewSubmitResult;
import com.shy.common.dto.ScoreCategoryEmptyCorrectConfig;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.common.vo.ExpertReviewRoundVo;
import com.shy.common.vo.ExpertReviewSubmissionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-declare",path = "/admin/declaration/server")
public interface DeclareClient {

    @PostMapping("/modifyRecordStatus")
    void modifyRecordStatus(@RequestParam Long recordId, @RequestParam Integer status, @RequestParam(required = false)String remark);

    @GetMapping("/getApplySubject")
    Map<Long, String> getApplySubject(@RequestParam Integer shId, @RequestParam List<Long> subjectIds);

    @GetMapping("getDeclareByIds")
    @Operation(summary = "获取申请主题")
    Map<Long, String> getDeclareByIds(@RequestParam Integer shId, @RequestParam List<Long> decIds);

    @GetMapping("/searchApplySubject")
    List<Long> searchApplySubject(@RequestParam Integer shId, @RequestParam String applySubject);

    @GetMapping("getRecordById")
    DeclareRecordVo getRecordById(@RequestParam Long recordId);

    @GetMapping("recordDetail")
    DeclareRecordVo recordDetail(@RequestParam Long recordId);

    @PostMapping("getRecordInfo")
    @Operation(summary = "批量获取获取record信息")
    List<DeclareRecordVo> getRecordInfo(@RequestParam Integer shId, @RequestParam List<Long> declareRecordIds);

    @PostMapping("/updatePay")
    Object updatePay(@RequestParam Long recordId, @RequestParam Integer payNotifyId, @RequestParam Integer payStatus);

    @GetMapping("/getDeclareFormId")
    Long getDeclareFormId(@RequestParam Integer shId, @RequestParam Long declareId);

    @PostMapping("/allocateDefaultGroup")
    Boolean allocateDefaultGroup(@RequestParam Integer shId, @RequestParam Long processId);

    @GetMapping("/getExpertGroupByProcessId")
    ExpertGroupDto getExpertGroupByProcessId(@RequestParam Integer shId, @RequestParam Long processId);

    @PostMapping("getExpertGroupByProcessIdsByPost")
    Map<Long, ExpertGroupDto> getExpertGroupByProcessIdsByPost(@RequestBody ProcessIdsQueryDto queryDto);

    @PostMapping("/setDeclareResultByProcessId")
    @Operation(summary = "根据流程id设置全局评审结果", parameters = {
            @Parameter(name = "processId", description = "流程id"),
            @Parameter(name = "typeId", description = "评审结果类型id")
    })
    Boolean setDeclareResultByProcessId(@RequestParam Integer shId, @RequestParam Long processId, @RequestParam Long typeId);

    @PostMapping("/bindRecordMcId")
    @Operation(summary = "申报记录绑定已颁发证书 mcId")
    Boolean bindRecordMcId(@RequestParam Integer shId, @RequestParam Long recordId, @RequestParam Long mcId);

    @PostMapping("/clearRecordMcId")
    @Operation(summary = "按 mcId 清空申报记录证书绑定")
    Boolean clearRecordMcId(@RequestParam Integer shId, @RequestParam List<Long> mcIds);

    @GetMapping("/certFillInfo")
    @Operation(summary = "项目申报发证预填信息")
    DeclareCertFillDto getCertFillInfo(@RequestParam Long recordId);

    @PostMapping("/getResultTypeByProcessIds")
    @Operation(summary = "根据流程id获取评审结果", parameters = {
            @Parameter(name = "processIds", description = "流程id集合"),
            @Parameter(name = "nodeId", description = "节点id")
    })
    List<DeclareResultTypeDto> getResultTypeByProcessIds(@RequestParam Integer shId, @RequestParam List<Long> processIds, @RequestParam Long nodeId);

    /**
     * 按申报记录批量取评审结果名称：优先流程节点对应日志，无则回落全局（node_id 为空）日志
     */
    @PostMapping("/getDeclareResultDisplayNamesByRecordIds")
    List<DeclareRecordResultLabelDto> getDeclareResultDisplayNamesByRecordIds(
            @RequestParam Integer shId,
            @RequestParam List<Long> recordIds,
            @RequestParam(required = false) Long processNodeId);

    @PostMapping("/bindingForm")
    String bindingForm(@RequestParam Integer shId, @RequestParam String decTitle, @RequestParam Long formId);

    @PostMapping("/bindingExpertCommonForm")
    String bindingExpertCommonForm(@RequestParam Integer shId, @RequestParam String decTitle, @RequestParam String nodeName, @RequestParam Long formId);

    @GetMapping("getNeedTrimMin")
    Boolean getNeedTrimMin(@RequestParam Long recordId);

    // ── 专家评审历史迁移（declare 库读写） ──
    @PostMapping("/expertReviewMigration/applyRound")
    Boolean applyExpertReviewMigrationRound(
            @RequestBody List<ExpertReviewMigrationApplyRoundRequest> request);

    @GetMapping("getNeedTrimMinByShId")
    Map<Long, Boolean> getNeedTrimMinByShId(@RequestParam Integer shId);

    /**
     * 统计未删除的项目申报中「管理部门」为指定秘书处部门的条数。
     * <p>
     * 供 xhy-api 删除秘书处部门前校验引用：仍有申报占用该部门时拒绝删除，
     * 避免申报的 manage_dept_id 指向已删除部门、对普通管理员变成不可见数据。
     */
    @GetMapping("/countByManageDept")
    Long countDeclareByManageDept(@RequestParam Integer shId, @RequestParam Long deptId);

    // ── 专家评审运行时（round / submission） ──

    @PostMapping("/expertReview/openRound")
    @Operation(summary = "打开专家评审轮次")
    ExpertReviewOpenRoundResult openExpertReviewRound(@RequestBody ExpertReviewOpenRoundRequest request);

    @PostMapping("/expertReview/closeRound")
    @Operation(summary = "结束专家评审轮次")
    void closeExpertReviewRound(@RequestBody ExpertReviewCloseRoundRequest request);


}
