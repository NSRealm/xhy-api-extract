package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpMemberIndustryMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpMemberIndustry;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.UserIndustryService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CompanyInfoVo;
import com.shy.db.vo.IndustryStatVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
@Service
public class UserIndustryServiceImpl implements UserIndustryService {

    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ZpMemberIndustryMapper memberIndustryMapper;

    @EventListener(TagDeleteEvent.class)
    public void deleteByTagId(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.INDUSTRY.getType())) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        ZpMemberIndustry memberIndustry = new ZpMemberIndustry();
        memberIndustry.setDeleted(1);
        example.or().andEqualTo("industryId", event.getTagId()).andEqualTo("shId", event.getShId());
        memberIndustryMapper.updateByExampleSelective(memberIndustry, example);
    }

    @Override
    public void updateOrInsertUserIndustry(Integer shId, List<Integer> industryIds, Long companyId) {
        List<ZpMemberIndustry> industryList = getIndustryByCompanyId(companyId);
        List<Integer> oldIds = industryList.stream().map(ZpMemberIndustry::getIndustryId).collect(Collectors.toList());
        List<Integer> newIds = industryIds.stream().filter(e -> e != null && e > 0)
                .filter(e -> !oldIds.contains(e))
                .collect(Collectors.toList());
        Date now = new Date();
        List<ZpMemberIndustry> adds = newIds.stream()
                .map(e -> {
                    ZpMemberIndustry industry = new ZpMemberIndustry();
                    industry.setShId(shId);
                    industry.setCompanyId(companyId);
                    industry.setIndustryId(e);
                    industry.setCreateTime(now);
                    industry.setUpdateTime(now);
                    industry.setId(SequenceUtils.getLongSequence());
                    return industry;
                }).collect(Collectors.toList());
        if (!adds.isEmpty()) {
            memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
        }
        List<Integer> deleteIds = oldIds.stream().filter(e -> e != null && e > 0)
                .filter(e -> !industryIds.contains(e))
                .collect(Collectors.toList());
        deleteMemberIndustryByCompanyId(deleteIds, companyId);
    }

    @Override
    public List<XhyClassification> getListByShIdWithMember(Integer shId, Boolean used) {
        List<XhyClassification> industryTagList = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
        if (used) {
            List<Integer> memberIndustry = getMemberIndustryByShId(shId);
            industryTagList.removeIf(e -> !memberIndustry.contains(e.getId()));
        }
        return industryTagList;
    }

    @Override
    public List<Long> getCompanyIdsByIndustryId(Integer industryId) {
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("industryId", industryId).andEqualTo("deleted", 0);
        return memberIndustryMapper.selectByExample(example).stream().map(ZpMemberIndustry::getCompanyId).collect(Collectors.toList());
    }


    @Override
    public void batchInsert(List<ZpMemberIndustry> addAll) {
        memberIndustryMapper.batchInsertSelectiveWithoutGeneratedKeys(addAll);
    }


    @Override
    public Map<Long, List<Integer>> getMiByCompanyIds(Integer shId, List<Long> companyIds) {
        if (CollUtil.isEmpty(companyIds)) {
            return new HashMap<>(0);
        }
        List<Long> distinctCompanyIds = companyIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<ZpMemberIndustry> industries = new ArrayList<>(distinctCompanyIds.size());
        // 单位 id 数量随导入文件行数增长，按批查询避免超长 IN（与仓库批量查询口径一致）
        for (int from = 0; from < distinctCompanyIds.size(); from += CallerStackUtil.DEFAULT_BATCH_SIZE) {
            int to = Math.min(from + CallerStackUtil.DEFAULT_BATCH_SIZE, distinctCompanyIds.size());
            ZPExample example = new ZPExample(ZpMemberIndustry.class);
            example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                    .andIn("companyId", new ArrayList<>(distinctCompanyIds.subList(from, to)));
            industries.addAll(memberIndustryMapper.selectByExample(example));
        }
        // 过滤有效数据
        return industries.stream()
                .filter(e -> e.getCompanyId() != null)
                .collect(Collectors.groupingBy(ZpMemberIndustry::getCompanyId, Collectors.mapping(ZpMemberIndustry::getIndustryId, Collectors.toList())));
    }

    @Override
    public List<ZpMemberIndustry> getMapByShIdAndCompany(Integer shId, Long companyId) {
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("companyId", companyId);
        return memberIndustryMapper.selectByExample(example);
    }

    @Override
    public List<Integer> getByCompanyId(Long companyId) {
        if (companyId == null || companyId == 0) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        List<ZpMemberIndustry> memberIndustries = memberIndustryMapper.selectByExample(example);
        return memberIndustries.stream().map(ZpMemberIndustry::getIndustryId).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> companyInfoList(Integer shId, String companyName, String tagName, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<CompanyInfoVo> list = memberIndustryMapper.companyInfoList(shId, companyName, tagName);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public List<String> getTagsByIndustryIds(Integer shId, List<Integer> ids) {
        List<Integer> tagIds = ids.stream().filter(e -> e > 0).collect(Collectors.toList());
        if (tagIds.isEmpty()) {
            return null;
        }
        List<XhyClassification> tagList = classificationService.getTagByIds(tagIds);
        return tagList.stream().map(XhyClassification::getTagName).collect(Collectors.toList());
    }

    @Override
    public List<String> getTagNamesByMemberId(Integer shId, Long companyId) {
        List<Integer> tagIds = getByCompanyId(companyId);
        return getTagsByIndustryIds(shId, tagIds);
    }

    @Override
    public Map<Long, List<ZpMemberIndustry>> getByCompanyIds(List<Long> companyIds) {
        if (companyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andIn("companyId", companyIds).andEqualTo("deleted", 0);
        return memberIndustryMapper.selectByExample(example).stream().collect(Collectors.groupingBy(ZpMemberIndustry::getCompanyId));
    }

    @Override
    public void recoverByMemberId(Integer shId, Long companyId) {
        if (companyId == 0) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("companyId", companyId);
        ZpMemberIndustry record = new ZpMemberIndustry();
        record.setDeleted(0);
        memberIndustryMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<IndustryStatVo> statIndustry(Integer shId) {
        List<XhyClassification> industryTags = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
        Map<Integer, String> industryMap = industryTags.stream().filter(e -> StringUtils.isNotBlank(e.getTagName()))
                .collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));

        //获取行业关联表中所有会员单位的数据
        List<ZpMemberIndustry> memberIndustryList = memberIndustryMapper.getMemberDataByShId(shId);

        if (memberIndustryList == null || memberIndustryList.size() == 0) {
            return null;
        }
        Map<Integer, List<ZpMemberIndustry>> memberIndustryMap = memberIndustryList.stream().filter(e -> e.getIndustryId() != null)
                .collect(Collectors.groupingBy(ZpMemberIndustry::getIndustryId));

        List<IndustryStatVo> list = new ArrayList<>();
        for (Map.Entry<Integer, List<ZpMemberIndustry>> memberIndustry : memberIndustryMap.entrySet()) {
            IndustryStatVo industryStatVo = new IndustryStatVo();
            Integer industryId = memberIndustry.getKey();
            List<ZpMemberIndustry> value = memberIndustry.getValue();
            String industryName = industryMap.get(industryId);
            if (industryName == null || StringUtils.isBlank(industryName) || value == null) {
                continue;
            }
            industryStatVo.setIndustry(industryName);
            industryStatVo.setNum(value.size());
            list.add(industryStatVo);
        }

        //处理没有被使用的行业标签
        Set<Integer> usedIndustryId = memberIndustryMap.keySet();
        Set<Integer> allIndustryId = industryMap.keySet();
        allIndustryId.removeIf(usedIndustryId::contains);
        for (Integer industryId : allIndustryId) {
            IndustryStatVo industryStatVo = new IndustryStatVo();
            String industryName = industryMap.get(industryId);
            if (industryName == null || StringUtils.isBlank(industryName)) {
                continue;
            }
            industryStatVo.setIndustry(industryName);
            industryStatVo.setNum(0);
            list.add(industryStatVo);
        }

        return list;
    }

    @Override
    public Map<String, Integer> getIndustryIdsByTags(Integer shId, String answer) {
        return classificationService.getByTypeAndName(shId, ClassificationTypeEnum.INDUSTRY.getType(),
                        Arrays.asList(answer.split(","))).stream()
                .collect(Collectors.toMap(XhyClassification::getTagName, XhyClassification::getId, (a, b) -> a));
    }

    @Override
    public void deleteCompanyIndustry(Integer shId, List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return;
        }

        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("companyId", companyIds);

        ZpMemberIndustry record = new ZpMemberIndustry();
        record.setDeleted(1);

        memberIndustryMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<Long> getCompanyIdsByIndustryIds(Integer shId, List<Integer> industryIds) {
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andIn("industryId", industryIds).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        return memberIndustryMapper.selectByExample(example).stream().map(ZpMemberIndustry::getCompanyId).collect(Collectors.toList());
    }

    public List<Integer> getMemberIndustryByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return memberIndustryMapper.selectByExample(example).stream().map(ZpMemberIndustry::getIndustryId).collect(Collectors.toList());
    }


    private void deleteMemberIndustryByCompanyId(List<Integer> deleteIds, Long companyId) {
        if (CollUtil.isEmpty(deleteIds)) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        ZpMemberIndustry memberIndustry = new ZpMemberIndustry();
        memberIndustry.setDeleted(1);
        example.or().andIn("industryId", deleteIds).andEqualTo("companyId", companyId);
        memberIndustryMapper.updateByExampleSelective(memberIndustry, example);
    }

    private List<ZpMemberIndustry> getIndustryByCompanyId(Long companyId) {
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        return memberIndustryMapper.selectByExample(example);
    }

}
