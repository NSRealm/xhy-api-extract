package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.admin.aop.AdminPerm;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.bo.ExpertExportBo;
import com.shy.common.bo.ExpertSearchBo;
import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.enums.ExpertStatusEnum;
import com.shy.db.service.ExpertService;
import com.shy.db.service.XhyNoService;
import com.shy.db.vo.ExpertGuideInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
@RestController
@RequestMapping("/admin/expert")
@Tag(name= "专家库管理")
public class AdminExpertController {

    @Autowired
    private ExpertService expertService;
    @Resource
    private XhyNoService xhyNoService;
    @Resource
    private RedisUtil redisUtil;

    @PostMapping("list")
    @Operation(summary = "专家库列表")
    public Object list(@RequestBody ExpertSearchBo expertSearchBo, @RequestUser Long userId) {
        Map<String, Object> map = expertService.getListWithFields(expertSearchBo, userId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("getCurrentExpertNo")
    @Operation(summary = "获取自动生成的编号")
    public Object getCurrentExpertNo(@RequestShId Integer shId, @RequestParam Long expertInfoId) {
        String currentNo = expertService.genExpertNo(shId, expertInfoId);
        return ResponseUtil.ok(currentNo);
    }

    @GetMapping("expertDetail")
    @Operation(summary="专家详情")
    public Object getExpertDetail(@RequestShId Integer shId, @RequestParam Long expertId) {
        ExpertFormInfo expertDetail = expertService.expertDetail(shId, expertId);
        return ResponseUtil.ok(expertDetail);
    }

    @GetMapping("formPages")
    @Operation(summary="新增专家用的空白页签（按专家类型出个人信息页字段）")
    public Object formPages(@LoginInfo XhyPrincipal principal, Long actorTypeId) {
        // 协会取自登录态：页签结构（字段名/必填/属性）不该被别的协会的 shId 读走
        return ResponseUtil.ok(expertService.getExpertFormPages(principal.getShId(), actorTypeId));
    }

    @PostMapping("updateSingleFieldAns")
    @AdminPerm("expertList.edit")
    @Operation(summary="修改单个表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        return ResponseUtil.ok(expertService.updateSingleFieldAns(fieldAnswer, false, -1L));
    }

    @PostMapping("save")
    @AdminPerm("expertList.edit")
    @Operation(summary = "新增专家")
    public Object update(@RequestBody @Validated ExpertFormInfo expertFormInfo) {
        expertService.saveExpertInfoByAdmin(expertFormInfo);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary="删除专家")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        expertService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDelete")
    @Operation(summary = "批量删除专家库")
    public Object batchDelete(@RequestParam List<Long> ids, @RequestShId Integer shId) {
        if (ids.isEmpty()) {
            return ResponseUtil.fail(456, "请选择需要删除的数据！");
        }
        expertService.batchDelete(shId, ids);
        return ResponseUtil.ok();
    }

    @PostMapping("updateAllExpertSort")
    @Operation(summary = "整理专家序号")
    public Object updateAllExpertSort(@RequestShId Integer shId) {
        expertService.updateAllExpertSort(shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchUpdateTags")
    @Operation(summary = "批量修改专家标签")
    public Object batchUpdateTags(@RequestParam List<Long> expertIds, @RequestParam List<Integer> tagIds, @RequestShId Integer shId) {
        if (tagIds.isEmpty()) {
            return ResponseUtil.fail(456, "请选择专家分类！");
        }
        if (expertIds.isEmpty()) {
            return ResponseUtil.fail(456, "请选择专家！");
        }
        expertService.batchUpdateTags(shId, expertIds, tagIds);
        return ResponseUtil.ok();
    }

    @GetMapping("excelTemplate")
    @Operation(summary = "获取用户导入模板（可按专家类型）")
    @Idempotent
    public Object userExcelTemplate(@RequestShId Integer shId, Long actorTypeId){
        String excelTemplate = expertService.getExcelTemplate(shId, actorTypeId);
        return ResponseUtil.ok(excelTemplate);
    }

    @PostMapping("importExpert")
    @Operation(summary="导入专家信息（按专家类型）")
    @Idempotent
    public Object importExpert(@RequestParam MultipartFile file, @RequestShId Integer shId, Long actorTypeId) throws IOException {
        List<String> list = expertService.importExpert(file, shId, actorTypeId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("exportExpert")
    @Operation(summary="导出专家信息")
    public Object exportExpert(@RequestBody ExpertExportBo exportBo, @RequestUser Long userId) {
        // 导出口径与列表一致：搜索条件（关键字/分类/更多搜索/专家类型）随导出参数一起提交
        expertService.exportExpert(exportBo, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSort")
    @Operation(summary = "修改专家序号")
    public Object updateSort(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer sortOrder) {
        expertService.updateSort(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("guideList")
    @Operation(summary="专家风采列表")
    public Object guideList(@RequestShId Integer shId, String keyword, Boolean publishStatus, Integer tagId, @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> guideList = expertService.getGuideList(shId, keyword, tagId, publishStatus, page, size, null);
        return ResponseUtil.ok(guideList);
    }

    @GetMapping("guideDetail")
    @Operation(summary="专家风采详情")
    public Object guideDetail(@RequestShId Integer shId, @RequestParam Integer id) {
        ExpertGuideInfo guideDetail = expertService.getGuideDetail(id, shId);
        return ResponseUtil.ok(guideDetail);
    }

    @GetMapping("guideExist")
    @Operation(summary = "获取专家风采是否已存在")
    public Object guideExist(@RequestShId Integer shId, @RequestParam Long expertId) {
        ExpertGuideInfo guideDetail = expertService.getGuideExist(expertId, shId);
        return ResponseUtil.ok(guideDetail);
    }

    @PostMapping("guide/create")
    @Operation(summary="创建专家风采")
    public Object createGuide(@RequestBody @Validated(Valid.Create.class) ZpExpertGuide guide) {
        expertService.createGuide(guide);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/update")
    @Operation(summary = "修改专家风采")
    public Object updateGuide(@RequestBody @Validated(Valid.Update.class) ZpExpertGuide guide) {
        expertService.updateGuide(guide);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/publish")
    @Operation(summary="修改专家风采状态")
    public Object guidePublish(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Boolean publishStatus) {
        expertService.guidePublish(id, publishStatus, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/batchPublish")
    @Operation(summary="批量上下线专家风采")
    public Object guideBatchPublish( @RequestShId Integer shId,
                                     @RequestParam List<Integer> ids,
                                     @RequestParam Boolean publishStatus) {
        expertService.guideBatchPublish(shId, ids, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/batchUpdateThumbImg")
    @Operation(summary="批量修改风采配图")
    public Object batchUpdateThumbImg( @RequestShId Integer shId,
                                     @RequestParam List<Integer> ids,
                                     @RequestParam String thumbImg) {
        expertService.batchUpdateThumbImg(shId, ids, thumbImg);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/delete")
    @Operation(summary="删除专家风采")
    public Object guideDelete(@RequestShId Integer shId, @RequestParam Integer id) {
        expertService.guideDelete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/batchDelete")
    @Operation(summary="批量删除专家风采")
    public Object batchDelete( @RequestShId Integer shId,
                               @RequestParam List<Integer> ids) {
        expertService.deleteExpertGuideByIds(shId, ids);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/updateSort")
    @Operation(summary = "修改专家风采序号")
    public Object updateGuideSort(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder) {
        expertService.updateGuideSort(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("guide/batchCreateGuide")
    @Operation(summary = "批量自动生成专家风采")
    public Object batchCreateGuide(@RequestShId Integer shId) {
        expertService.batchCreateGuide(shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchCreateCert")
    @Operation(summary = "批量生成专家证书")
    @Idempotent
    public Object batchCreateCert(@RequestShId Integer shId) {
        // 单批按专家 id 游标推进，返回统计与 hasMore，前端据此连续调用直到处理完（bug 7459）
        return ResponseUtil.ok(expertService.batchCreateCert(shId));
    }

    @PostMapping("batchGenExpertNo")
    @Operation(summary = "批量生成专家编号")
    public Object batchGenExpertNo(@RequestShId Integer shId, @RequestParam(name = "expertInfoIds") List<Long> expertInfoIds) {
        String lockKey = "batchGenExpertNo:" + shId;
        if (redisUtil.tryLock(lockKey, 5 * 60 * 1000)) {
            //同步执行
            try {
                expertService.batchGenExpertNo(shId, expertInfoIds, lockKey);
            }finally {
                redisUtil.del(lockKey);
            }
        } else {
            throw new ValidateException("编号生成中，请不要重复操作！");
        }
        return ResponseUtil.ok();
    }

    @PostMapping("/depart")
    @Operation(summary="专家离库", parameters = {
            @Parameter(name = "id", description = "专家id")
    })
    public ApiResult<Boolean> depart(@RequestShId Integer shId, @RequestParam Long id) {
        return ApiResult.ok(expertService.updateStatusById(id, ExpertStatusEnum.DEPART, shId));
    }

    @PostMapping("/departRecover")
    @Operation(summary="专家离库重新入库", parameters = {
            @Parameter(name = "id", description = "专家id")
    })
    public ApiResult<Boolean> departRecover(@RequestShId Integer shId, @RequestParam Long id) {
        return ApiResult.ok(expertService.updateStatusById(id, ExpertStatusEnum.NORMAL, shId));
    }

    @GetMapping("/guideSort")
    @Operation(summary = "专家风采调整排序号", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "sortBy", description = "排序规则 现支持:username")
    })
    public Object guideSort(@RequestShId Integer shId, @RequestParam String sortBy) {
        expertService.guideSort(shId, sortBy);
        return ResponseUtil.ok();
    }

}
