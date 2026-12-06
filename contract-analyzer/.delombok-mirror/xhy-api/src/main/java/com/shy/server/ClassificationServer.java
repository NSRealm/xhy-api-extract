package com.shy.server;

import com.shy.common.dto.JudgDeclareNoDto;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.TrainingService;
import com.shy.db.service.XhyNoService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server/classification")
public class ClassificationServer {

    @Resource
    private ClassificationService classificationService;
    @Resource
    private XhyNoService xhyNoService;
    @Resource
    private TrainingService trainingService;

    @GetMapping("findByIds")
    public List<XhyClassification> findByIds(@RequestParam Integer shId, @RequestParam List<Integer> ids) {
        return classificationService.getByIds(shId, ids);
    }

    @PostMapping("genRecordNo")
    public Object genRecordNo(@RequestBody JudgDeclareNoDto declareNoDto) {
        // 详情补号要报「未设规则」；正式提交不报，避免卡住申报
        boolean throwIfNoRule = Boolean.TRUE.equals(declareNoDto.getThrowIfNoRule());
        return xhyNoService.genDeclareRecordNo(declareNoDto, true, throwIfNoRule);
    }

    @GetMapping("getTagNameByIds")
    Map<Integer, String> getTagNameByIds(@RequestParam Integer shId, @RequestParam List<Integer> tagIds){
        return classificationService.getTagNameByIds(shId, tagIds);
    }

    @GetMapping("getListByType")
    List<XhyClassification> getListByType(@RequestParam Integer shId, @RequestParam Integer type, @RequestParam Boolean isShow){
        return classificationService.getListByType(shId, type, isShow);
    }

    @GetMapping("getTagListWithUsed")
    List<XhyClassification> getTagListWithUsed(@RequestParam Integer shId){
        return trainingService.getTagListWithUsed(shId);
    }
}
