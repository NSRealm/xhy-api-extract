package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.StaticFieldPool;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.FormService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberOfferService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 官网任职名录接口
 */
@RestController
@RequestMapping("pcWeb/memberOffer")
@Tag(name = "官网任职名录")
public class PcMemberOfferController {

    @Resource
    private FormService formService;
    @Resource
    private MemberOfferService memberOfferService;
    @Resource
    private DynamicFieldShowService dynamicFieldShowService;
    @Resource
    private JobService jobService;
    @Resource
    private ChamberBranchService chamberBranchService;

    @GetMapping("branchShowList")
    @Operation(summary = "公开分支任职风采")
    public Object branchShowList(@DomainMapping Integer mappingShId, @RequestParam Integer branchId,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "20") Integer size) {
        return ResponseUtil.ok(memberOfferService.getBranchShowList(mappingShId, branchId, page, size));
    }

    @GetMapping("showFields")
    @Operation(summary = "获取任职名录表头/详情字段")
    public Object showFields(@DomainMapping Integer mappingShId, @RequestParam(defaultValue = "2") Integer location) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(mappingShId);
        return ResponseUtil.ok(dynamicFieldShowService.getShowFields(mappingShId, formConfig.getOfferForm(), location));
    }

    @GetMapping("searchFields")
    @Operation(summary = "获取任职名录搜索条件")
    public Object searchFields(@DomainMapping Integer mappingShId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(mappingShId);
        List<SearchFieldVo> searchFields = dynamicFieldShowService.getShowFields2Search(mappingShId, formConfig.getOfferForm(), 2);
        fillOfferDirectorySearchOptions(mappingShId, searchFields);
        return ResponseUtil.ok(searchFields);
    }

    @PostMapping("getOfferDirectory")
    @Operation(summary = "获取任职名录")
    public Object getOfferDirectory(@DomainMapping Integer mappingShId, @RequestBody(required = false) OfferSearchBo searchBo) {
        return ResponseUtil.ok(memberOfferService.searchOfferDirectory(mappingShId, searchBo));
    }

    @GetMapping("branchList")
    @Operation(summary = "获取任职名录有数据的分支机构")
    public Object branchList(@DomainMapping Integer mappingShId) {
        List<Integer> branchIds = memberOfferService.getOfferDirectoryBranchIds(mappingShId);
        if (branchIds == null || branchIds.isEmpty()) {
            return ResponseUtil.ok(Collections.emptyList());
        }

        Set<Integer> branchIdSet = new HashSet<>(branchIds);
        List<TkChamberBranch> branchList = chamberBranchService.getChamberBranchesWithoutSettle(mappingShId).stream()
                .filter(branch -> branchIdSet.contains(branch.getId()))
                .collect(Collectors.toList());
        return ResponseUtil.ok(branchList);
    }

    @GetMapping("offerDirectoryDetail")
    @Operation(summary = "任职名录详情")
    public Object offerDirectoryDetail(@DomainMapping Integer mappingShId, @RequestParam Long offerId) {
        return ResponseUtil.ok(memberOfferService.offerDirectoryDetail(mappingShId, offerId));
    }

    private void fillOfferDirectorySearchOptions(Integer shId, List<SearchFieldVo> searchFields) {
        List<FormOption> branchOptions = null;
        List<FormOption> offerJobOptions = null;
        for (SearchFieldVo searchField : searchFields) {
            String fieldProperty = searchField.getFieldProperty();
            if (StaticFieldPool.BRANCH_ID.getFieldProperty().equals(fieldProperty)
                    || StaticFieldPool.OFFER_BRANCH.getFieldProperty().equals(fieldProperty)) {
                if (branchOptions == null) {
                    branchOptions = chamberBranchService.getChamberBranchesWithoutSettle(shId).stream()
                            .map(this::branchToOption)
                            .collect(Collectors.toList());
                }
                searchField.setOptions(branchOptions);
                continue;
            }
            if (StaticFieldPool.JOB_ID.getFieldProperty().equals(fieldProperty)
                    || StaticFieldPool.APPLY_JOB.getFieldProperty().equals(fieldProperty)
                    || StaticFieldPool.OFFER_JOB.getFieldProperty().equals(fieldProperty)) {
                if (offerJobOptions == null) {
                    offerJobOptions = jobService.findByShId(shId, null, 2).stream()
                            .map(this::jobToOption)
                            .collect(Collectors.toList());
                }
                searchField.setOptions(offerJobOptions);
            }
        }
    }

    private FormOption branchToOption(TkChamberBranch branch) {
        FormOption option = new FormOption();
        option.setId(branch.getId());
        option.setT(branch.getBranchName());
        return option;
    }

    private FormOption jobToOption(TKJob job) {
        FormOption option = new FormOption();
        option.setId(job.getId());
        option.setT(job.getJobName());
        return option;
    }
}
