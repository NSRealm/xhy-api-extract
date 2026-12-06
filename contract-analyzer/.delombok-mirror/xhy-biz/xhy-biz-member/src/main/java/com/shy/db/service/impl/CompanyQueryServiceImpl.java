package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.dao.XhyCompanyMapper;
import com.shy.db.dao.ZpCompanyContentMapper;
import com.shy.db.entity.*;
import com.shy.db.service.support.CompanyPoolFormSupport;
import com.shy.db.spi.company.CompanyBusinessSpi;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.MemberCompanyQueryService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CompanyInfoVo;
import com.shy.db.vo.CompanyPartyVo;
import com.shy.db.vo.IndustryMemberCompanyVo;
import com.shy.db.vo.SimpleCompanyInfoVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CompanyQueryServiceImpl implements MemberCompanyQueryService {

    @Autowired
    private XhyCompanyMapper companyMapper;
    @Autowired
    private ZpCompanyContentMapper companyContentMapper;
    @Autowired
    private CompanyPoolFormSupport companyPoolFormSupport;
    @Autowired
    private MemberQueryService memberQueryService;
    // 单位管理员/成员查询改直查 XhyMemberUserMapper（原 MemberUserService.getUsersByCompanyId 为一行透传）：
    // 断开 CompanyQueryService ⇄ MemberUserService 环（xhy Bean 循环依赖治理 #4049 环1）
    @Autowired
    private XhyMemberUserMapper memberUserMapper;

    @Value("${company.nearest.kilometers}")
    private Integer nearestKilometers;

    @Override
    public XhyCompany findById(Long companyId) {
        return findById(companyId, false);
    }

    @Override
    public XhyCompany findByIdAndShId(Long companyId, Integer shId) {
        // 单位 id 来自前端，必须与当前租户一起作为查询条件
        if (companyId == null || companyId == 0 || shId == null) {
            return null;
        }
        return companyMapper.selectByPrimaryKeyWithTenant(companyId, shId);
    }

    @Override
    public XhyCompany findById(Long companyId, boolean withContent) {
        if (companyId == null || companyId == 0) {
            return null;
        }
        XhyCompany company = companyMapper.selectByPrimaryKey(companyId);
        if (company == null || !withContent) {
            return company;
        }
        ZpCompanyContent companyContent = companyContentMapper.selectByPrimaryKey(companyId);
        if (companyContent != null) {
            BeanUtils.copyProperties(companyContent, company);
        }
        Float avg = companyMapper.getAverage(companyId);
        company.setAverage(Math.round(avg * 10) / 10f);
        companyPoolFormSupport.enrichCompanyDetail(company);
        return company;
    }

    @Override
    public List<XhyCompany> findByIdsWithContent(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<XhyCompany> list = new ArrayList<>();
        Map<Long, ZpCompanyContent> contentMap = getContentByIds(companyIds);
        Map<Long, XhyCompany> companyMap = getByIds(companyIds);
        companyMap.forEach((companyId, xhyCompany) -> {
            ZpCompanyContent companyContent = contentMap.get(companyId);
            if (companyContent != null) {
                BeanUtils.copyProperties(companyContent, xhyCompany);
            }
            list.add(xhyCompany);
        });
        return list;
    }

    @Override
    public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andIn("id", companyIds);
        return companyMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(XhyCompany::getId, e -> e, (a, b) -> a));
    }

    @Override
    public List<XhyCompany> getListByIds(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andIn("id", companyIds);
        return companyMapper.selectByExample(example);
    }

    @Override
    public XhyCompany getExistByCompanyName(Integer shId, String companyName) {
        if (shId == null || companyName == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("companyName", companyName)
                .andEqualTo("deleted", 0);
        return companyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyCompany getExistByCompanyNameWithId(Integer shId, String companyName, Long excludeCompanyId) {
        if (shId == null || companyName == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("companyName", companyName)
                .andEqualTo("deleted", 0);
        if (excludeCompanyId != null) {
            criteria.andNotEqualTo("id", excludeCompanyId);
        }
        return companyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyCompany> getByCompanyName(Integer shId, String companyName) {
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andLike("companyName", "%" + companyName + "%")
                .andEqualTo("deleted", 0);
        return companyMapper.selectByExample(example);
    }

    @Override
    public List<XhyCompany> getByCompanyNameAndLimit(Integer shId, String companyName, int limit) {
        ZPExample example = new ZPExample(XhyCompany.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (CommonUtil.isNotBlank(companyName)) {
            criteria.andLike("companyName", "%" + companyName + "%");
        }
        example.setOrderByClause(" id desc limit " + limit);
        example.selectProperties("id", "companyName", "workPlace");
        List<XhyCompany> list = companyMapper.selectByExample(example);
        setCompanyBrief(list);
        return list;
    }

    @Override
    public XhyCompany getExistCompanyByBranchId(Integer shId, String companyName, Integer branchId) {
        return companyMapper.getExistCompanyByBranchId(shId, companyName, branchId);
    }

    @Override
    public XhyCompany getExistCompanyMemberByCompanyName(Integer shId, String companyName) {
        return companyMapper.getExistCompanyMemberByCompanyName(shId, companyName);
    }

    @Override
    public List<XhyCompany> getExistCompanyMemberByCompanyNames(Integer shId, List<String> companyNames) {
        return companyMapper.getExistCompanyMemberByCompanyNames(shId, companyNames);
    }

    @Override
    public Map<String, XhyCompany> getExistCompanyMapWithMember(Integer shId, Integer branchId, List<String> companyName) {
        if (companyName == null || companyName.isEmpty()) {
            return new HashMap<>(0);
        }
        List<XhyCompany> companyList = companyMapper.getExistCompanyMapWithMember(shId, companyName, branchId);
        return companyList.stream().collect(Collectors.toMap(XhyCompany::getCompanyName, e -> e, (a, b) -> a));
    }

    @Override
    public XhyCompany getByAdminId(Integer shId, Long adminUserId) {
        if (shId == null || adminUserId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("adminId", adminUserId).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        return companyMapper.selectOneByExample(example);
    }

    @Override
    public XhyCompany getAdminExist(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("adminId", userId)
                .andEqualTo("deleted", 0);
        return companyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNames) {
        if (companyNames == null || companyNames.isEmpty()) {
            return new HashMap<>(0);
        }
        List<String> distinctNames = companyNames.stream().filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, Long> idMap = new HashMap<>(distinctNames.size());
        // 单位名称数量随导入文件行数增长，按批查询避免超长 IN；单位名称重复时保持原口径取第一个
        for (int from = 0; from < distinctNames.size(); from += CallerStackUtil.DEFAULT_BATCH_SIZE) {
            int to = Math.min(from + CallerStackUtil.DEFAULT_BATCH_SIZE, distinctNames.size());
            ZPExample example = new ZPExample(XhyCompany.class);
            example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                    .andIn("companyName", new ArrayList<>(distinctNames.subList(from, to)));
            companyMapper.selectByExample(example)
                    .forEach(company -> idMap.putIfAbsent(company.getCompanyName(), company.getId()));
        }
        return idMap;
    }

    @Override
    public List<String> getRegionCodes(Integer shId, Boolean needPerson) {
        return companyMapper.getRegionCodes(shId, needPerson);
    }

    @Override
    public Map<Long, ZpCompanyContent> getContentByIds(List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpCompanyContent.class);
        example.or().andIn("id", companyIds);
        return companyContentMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(ZpCompanyContent::getId, e -> e));
    }

    @Override
    public List<SearchResultVO> searchCompany(Integer shId, String keyword) {
        return companyMapper.getCompanyMembers(shId, keyword, null, false).stream().map(e -> {
            SearchResultVO resultVO = new SearchResultVO();
            resultVO.setId(e.getId());
            resultVO.setTitle(e.getCompanyName());
            resultVO.setResultType(3);
            resultVO.setMemberId(e.getMemberId());
            return resultVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId) {
        return getCompanyMembers(shId, company, orgId, false);
    }

    @Override
    public List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId, Boolean includeNonMember) {
        PageHelper.startPage(1, 10);
        return companyMapper.getCompanyMembers(shId, company, orgId, includeNonMember);
    }

    @Override
    public List<XhyCompany> findByAdminId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyCompany.class);
        example.and().andEqualTo("shId", shId).andEqualTo("adminId", userId).andEqualTo("deleted", 0);
        return companyMapper.selectByExample(example);
    }

    @Override
    public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
        List<Long> companyIds = new ArrayList<>();
        if (memberId != null && memberId > 0) {
            XhyMember member = memberQueryService.getMemberById(memberId);
            if (member == null) {
                throw new ValidateException("参数错误！");
            }
            if (member.getMemberType() == 2) {
                companyIds.add(member.getCompanyId());
            }
        }
        if (companyIds.isEmpty()) {
            List<XhyCompany> companies = findByAdminId(shId, userId);
            if (companies != null && !companies.isEmpty()) {
                companyIds.addAll(companies.stream().map(XhyCompany::getId).collect(Collectors.toList()));
            }
        }
        return companyIds;
    }

    @Override
    public List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds) {
        if (adminUserIds == null || adminUserIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId)
                .andIn("adminId", adminUserIds)
                .andEqualTo("deleted", 0);
        return companyMapper.selectByExample(example).stream()
                .map(XhyCompany::getId).collect(Collectors.toList());
    }

    @Override
    public List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName) {
        if (StringUtils.isNotBlank(companyName)) {
            companyName = "%" + companyName + "%";
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andLike("companyName", companyName);
        return companyMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getCompanyListByIndustryId(Integer shId, Integer industryId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<XhyCompany> list = companyMapper.getCompanyListWithIndustry(shId, industryId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public List<CompanyBo> nearestCompany(Integer shId, Double lng, Double lat, Integer industryId) {
        Double diff = nearestKilometers / 110.0;
        Double startLng = lng - diff;
        Double endLng = lng + diff;
        Double startLat = lat - diff;
        Double endLat = lat + diff;
        List<XhyCompany> list = companyMapper.nearestCompany(shId, startLng, endLng, startLat, endLat, industryId);
        List<CompanyBo> companyBos = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(list)) {
            for (XhyCompany company : list) {
                CompanyBo item = new CompanyBo();
                BeanUtils.copyProperties(company, item);
                item.setDistance(NumberUtil.round(Math.max(Math.abs(lng - Double.parseDouble(company.getLng())),
                        Math.abs(lat - Double.parseDouble(company.getLat()))) * 110, 2));
                companyBos.add(item);
            }
            companyBos = companyBos.stream().sorted(Comparator.comparing(CompanyBo::getDistance)).collect(Collectors.toList());
        }
        return companyBos;
    }

    @Override
    public List<IndustryMemberCompanyVo> getMemberCompany(Integer shId, Integer pageSize, String filterField) {
        return companyMapper.getMemberCompany(shId, pageSize, filterField);
    }

    @Override
    public Map<String, Object> getMemberCompanyByIndustry(Integer shId, Integer industryId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SimpleCompanyInfoVo> companyVos = companyMapper.getMemberCompanyByIndustry(shId, industryId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", companyVos);
        map.put("total", (int) PageInfo.of(companyVos).getTotal());
        return map;
    }

    @Override
    public List<IndustryMemberCompanyVo> getMemberIndustry(Integer shId) {
        return companyMapper.getMemberIndustry(shId);
    }

    @Override
    public List<IndustryMemberCompanyVo> getIndustryCompany(Integer shId, Integer pageSize, String filterField, boolean isMember) {
        return companyMapper.getIndustryCompany(shId, pageSize, filterField, isMember);
    }

    @Override
    public List<Map<String, Object>> statCompanyDataList(Integer shId, String startDate, String endDate) {
        return companyMapper.statCompanyDataList(shId, startDate, endDate);
    }

    @Override
    public Integer statCompanyData(Integer shId, String startDate, String endDate) {
        return companyMapper.statCompanyData(shId, startDate, endDate);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getCompanyFields(Integer shId, Long companyId, boolean onlyShow) {
        return companyPoolFormSupport.getCompanyFields(shId, companyId, onlyShow);
    }

    @Override
    public CompanyFormDto getCompanyWithFormAnswer(Long companyId) {
        XhyCompany company = findById(companyId, true);
        return companyPoolFormSupport.getCompanyWithFormAnswer(company);
    }

    @Override
    public Map<String, Object> getCompanyList(Integer shId, String companyName, Integer tagId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<CompanyInfoVo> list = companyMapper.getCompanyList(shId, companyName, tagId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public List<XhyClassification> getUsedTags(Integer mappingShId) {
        return companyMapper.getUsedTags(mappingShId);
    }

    @Override
    public List<CompanyPartyVo> statPartyNum(Integer shId) {
        return companyMapper.statPartyNum(shId);
    }

    @Override
    public List<IndustryMemberCompanyVo> getJobCompany(Integer shId, Integer pageSize, String filterField) {
        return companyMapper.getJobCompany(shId, pageSize, filterField);
    }

    @Override
    public List<IndustryMemberCompanyVo> getRoleCompany(Integer shId, Integer pageSize, String filterField) {
        return companyMapper.getRoleCompany(shId, pageSize, filterField);
    }

    @Override
    public Map<String, Object> getCompanyByJob(Integer shId, Integer jobId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SimpleCompanyInfoVo> companyVos = companyMapper.getCompanyByJob(shId, jobId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", companyVos);
        map.put("total", (int) PageInfo.of(companyVos).getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getCompanyByRole(Integer shId, Integer roleCode, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SimpleCompanyInfoVo> companyVos = companyMapper.getCompanyByRole(shId, roleCode);
        Map<String, Object> map = new HashMap<>();
        map.put("list", companyVos);
        map.put("total", (int) PageInfo.of(companyVos).getTotal());
        return map;
    }

    @Override
    public List<Long> getAdminIds(Integer shId, Long companyId) {
        List<Long> userIds = memberUserMapper.getUsersByCompanyId(shId, companyId);
        XhyCompany company = companyMapper.selectByPrimaryKey(companyId);
        if (company.getAdminId() != null && company.getAdminId() > 0 && !userIds.contains(company.getAdminId())) {
            userIds.add(company.getAdminId());
        }
        return userIds;
    }

    @Override
    public Map<Long, Object> bringFieldAnswersByCompanyNameOnly(Integer shId, String companyName, Long formId) {
        XhyCompany company = getExistByCompanyName(shId, companyName);
        return companyPoolFormSupport.buildAnswersFromCompanyPoolOnly(shId, formId, company);
    }

    @Override
    public XhyCompany getCompanyByMemberId(Long memberId) {
        List<XhyMember> members = memberQueryService.getByIds(Collections.singletonList(memberId));
        if (CollUtil.isEmpty(members) || members.get(0).getCompanyId() == null) {
            return null;
        }
        return findById(members.get(0).getCompanyId(), false);
    }

    private void setCompanyBrief(List<XhyCompany> companyList) {
        if (companyList == null || companyList.isEmpty()) {
            return;
        }
        List<Long> companyIds = companyList.stream().map(XhyCompany::getId).collect(Collectors.toList());
        Map<Long, ZpCompanyContent> companyIdMapContent = getContentByIds(companyIds);
        for (XhyCompany eachCompany : companyList) {
            ZpCompanyContent companyContent = companyIdMapContent.getOrDefault(eachCompany.getId(), null);
            if (companyContent == null) {
                continue;
            }
            eachCompany.setCompanyBrief(companyContent.getCompanyBrief());
        }
    }
}
