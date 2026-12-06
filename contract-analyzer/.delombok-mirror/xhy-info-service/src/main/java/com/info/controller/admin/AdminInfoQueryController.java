package com.info.controller.admin;

import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.bo.XhyInfoSetBo;
import com.info.service.InfoQueryService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.client.FormClient;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author lxl
 * @Description 信息查询api
 * @createTime 2023年09月28日 09:32:00
 */
@RestController
@RequestMapping("/admin/${application.prefix}/infoQuery")
@Tag(name= "信息查询api")
public class AdminInfoQueryController {

    @Autowired
    private InfoQueryService infoQueryService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private FormClient formClient;

    @GetMapping("list")
    @Operation(summary = "信息查询列表")
    public Object list(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(infoQueryService.getList(shId, page, size));
    }

    @PostMapping("delete")
    @Operation(summary = "删除信息查询")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer id){
        infoQueryService.delete(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "编辑信息查询")
    public Object update(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) XhyInfoQueryBo infoQuery) {
        // 租户取登录态，覆盖请求体里的 shId
        infoQuery.setShId(shId);
        infoQueryService.update(shId, infoQuery);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary = "创建信息查询")
    public Object create(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyInfoQueryBo infoQuery) {
        // 租户取登录态，覆盖请求体里的 shId
        infoQuery.setShId(shId);
        infoQueryService.create(infoQuery);
        return ResponseUtil.ok();
    }

    @PostMapping("importInfo")
    public Object importInfo(@RequestShId Integer shId, @RequestPart MultipartFile file, @RequestParam Integer infoId) throws IOException {
        boolean tryLock = redisUtil.tryLock(Constants.FILE_IMPORT_LOCK + infoId, 30 * 1000 * 60);
        if (!tryLock) {
            return ResponseUtil.fail(456, "系统处理中，请耐心等待！");
        }
        List<FieldSearchConditionBo> conditions = formClient.getConditions(shId, infoId.longValue(), SubjectEnum.INFO_QUERY.getSubjectType());
        infoQueryService.importInfoSet(infoId, file, conditions);
        return ResponseUtil.ok();
    }

    @PostMapping("searchByCondition")
    @Operation(summary="动态条件搜索")
    public Object searchByCondition(@RequestShId Integer shId, @RequestBody(required = false) List<SearchFieldVo> conditions, @RequestParam Integer infoId, @RequestParam Integer page,
                                    @RequestParam Integer size) {
        return ResponseUtil.ok(infoQueryService.searchInfoQueryByCondition(shId, conditions, infoId, page, size, true));
    }

    @PostMapping("updateInfoSet")
    @Operation(summary="编辑信息查询结果")
    public Object updateInfoSet(@RequestShId Integer shId, @RequestBody @Validated XhyInfoSetBo infoSet) {
        infoQueryService.updateInfoSet(shId, infoSet);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteInfoSet")
    @Operation(summary="删除信息查询结果")
    public Object deleteInfoSet(@RequestShId Integer shId, @RequestParam Long id) {
        infoQueryService.deleteInfoSet(shId, id);
        return ResponseUtil.ok();
    }

    @GetMapping("/searchFields")
    @Operation(summary = "当前可选择的搜索字段")
    public Object searchFields(@RequestShId Integer shId, @RequestParam Integer subjectId) {
        List<SearchFieldVo> searchFields = infoQueryService.getSearchField(shId, subjectId);
        return ResponseUtil.ok(searchFields);
    }

    @GetMapping("/sortFields")
    @Operation(summary = "当前可选择的排序字段")
    public Object sortFields(@RequestShId Integer shId, @RequestParam Integer subjectId) {
        List<SearchFieldVo> searchFields = infoQueryService.getSortFields(shId, subjectId);
        return ResponseUtil.ok(searchFields);
    }

}
