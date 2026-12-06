package com.shy.admin.controller;

import com.alibaba.fastjson.JSON;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpSupplyDemandTag;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SupplyDemandTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 供求标签管理。
 * <p>
 * URL（/admin/supplyTag/*）与前端请求字段（type=0/1/2/3）保持不变；
 * 底层数据已统一迁移到 xhy_classification（type=19/20/21/22），
 * 由 {@link SupplyTypeMapper} 做入参/出参的 type 端到端映射，调用方完全无感。
 */
@RestController
@RequestMapping("/admin/supplyTag")
@Tag(name = "供求标签管理")
public class AdminSupplyTagController {

    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private SupplyDemandTagService supplyDemandTagService;

    @GetMapping("/list")
    @Operation(summary = "标签列表")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer type, Integer parentId,
                          @RequestParam Integer page, @RequestParam Integer limit) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        Map<String, Object> map = classificationService.getListWithTotal(shId, storeType,
                parentId == null ? 0 : parentId, page, limit, null, null);

        @SuppressWarnings("unchecked")
        List<XhyClassification> list = (List<XhyClassification>) map.get("list");
        toClientView(list);

        // 兼容前端契约：返回字段 count（原 SupplyTagService.getList 字段名）
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", map.get("total"));
        return ResponseUtil.ok(result);
    }

    @GetMapping("tagTree")
    @Operation(summary = "标签树形结构")
    public Object getTagTree(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer type) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        List<XhyClassification> tree = classificationService.getTagTree(shId, storeType);
        toClientView(tree);
        return ResponseUtil.ok(tree);
    }

    @PostMapping("/add")
    @Operation(summary = "添加标签")
    public Object add(XhyClassification tag, @RequestShId Integer shId) {
        if (StringUtils.isBlank(tag.getTagName())) {
            return ResponseUtil.badArgument();
        }
        tag.setShId(shId);
        // 二级标签的父级必须属于当前租户，避免挂到其他协会的分类下
        if (tag.getParentId() != null && tag.getParentId() > 0
                && classificationService.getById(tag.getParentId(), shId) == null) {
            return ResponseUtil.fail(-1, "父级分类不存在");
        }
        if (tag.getType() == null) {
            tag.setType(0);
        }
        tag.setType(SupplyTypeMapper.toClassificationType(tag.getType()));
        if (tag.getIsShow() == null) {
            tag.setIsShow(true);
        }
        classificationService.addOne(tag);
        return ResponseUtil.ok();
    }

    @PostMapping("/update")
    @Operation(summary = "编辑标签")
    public Object update(XhyClassification record, @RequestShId Integer shId) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 回填关键字段（前端 update 通常只带 id+tagName/tagImg/btnText/unfoldText），
        // 保留原 SupplyTagServiceImpl.update 的语义：以原记录的 shId/type/parentId 为准做同名校验
        XhyClassification old = classificationService.getById(record.getId(), shId);
        if (old == null) {
            return ResponseUtil.fail(-1, "分类不存在");
        }
        record.setShId(shId);
        record.setType(old.getType());
        record.setParentId(old.getParentId());
        // 编辑不修改 sort_order，与原 SupplyTagServiceImpl 行为保持一致
        record.setSortOrder(null);
        classificationService.updateOne(record, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "标签排序保存")
    @PostMapping("saveTagSort")
    public Object saveTagSort(@RequestParam String tags, @RequestShId Integer shId) {
        List<XhyClassification> list = JSON.parseArray(tags, XhyClassification.class);
        if (list == null || list.isEmpty()) {
            return ResponseUtil.ok();
        }
        // 复刻原 SupplyTagServiceImpl.saveTagSort：按入参顺序重新分配 sort_order = 1,2,3...
        int sort = 0;
        List<XhyClassification> updateList = new ArrayList<>(list.size());
        for (XhyClassification tag : list) {
            sort++;
            XhyClassification upd = new XhyClassification();
            upd.setId(tag.getId());
            upd.setSortOrder(sort);
            upd.setUpdateTime(new Date());
            updateList.add(upd);
        }
        classificationService.batchUpdate(updateList, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除标签")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        XhyClassification record = classificationService.getById(id, shId);
        if (record == null) {
            return ResponseUtil.ok();
        }
        // 保留原 SupplyTagServiceImpl.delete 的"被使用即拒删"语义
        List<ZpSupplyDemandTag> used = supplyDemandTagService.getSdTagsByTagId(shId, id);
        if (used != null && !used.isEmpty()) {
            return ResponseUtil.fail(-1, "该分类名称已被使用，无法删除！");
        }
        classificationService.logicDeleteOne(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "调整标签排序号")
    public Object moveUp(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        classificationService.moveUpOrDown(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    /**
     * 递归把 List 中每个节点（含 childTags）的 type 从存储 type 还原为客户端 type。
     */
    private void toClientView(List<XhyClassification> list) {
        if (list == null) {
            return;
        }
        for (XhyClassification c : list) {
            c.setType(SupplyTypeMapper.toClientType(c.getType()));
            if (c.getChildTags() != null && !c.getChildTags().isEmpty()) {
                toClientView(c.getChildTags());
            }
        }
    }

}
