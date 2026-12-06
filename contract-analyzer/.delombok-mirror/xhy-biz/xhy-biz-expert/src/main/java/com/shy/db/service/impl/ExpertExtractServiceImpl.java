package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.MobileCoverUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.db.bo.ExpertExtractBo;
import com.shy.db.dao.XhyExpertExtractMapper;
import com.shy.db.dao.XhyExpertExtractResultMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ExpertExtractService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.ReceiptMessageService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExpertExtractResultVo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FixedSheetData;
import com.shy.common.util.COSClientUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2024/4/3
 */
@Service
public class ExpertExtractServiceImpl implements ExpertExtractService {

    @Resource
    private XhyExpertExtractMapper expertExtractMapper;
    @Resource
    private XhyExpertExtractResultMapper expertExtractResultMapper;
    @Resource
    private ExpertService expertService;
    @Resource
    private ReceiptMessageService receiptMessageService;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private ChamberConfigService chamberConfigService;


    @Override
    public Map<String, Object> list(Integer shId, Integer page, Integer size){
        PageHelper.startPage(page, size);
        List<XhyExpertExtract> list = findByShId(shId);

        if(CommonUtil.collectionIsNotNull(list)){
            //处理同意数量
            List<Integer> extractIdList = list.stream().map(XhyExpertExtract::getId).collect(Collectors.toList());
            List<XhyExpertExtract> statPassNum = expertExtractResultMapper.statPassNum(shId, extractIdList);
            if(CommonUtil.collectionIsNotNull(statPassNum)){
                Map<Integer, Integer> passNumMap = statPassNum.stream().collect(Collectors.toMap(XhyExpertExtract::getId, XhyExpertExtract::getPassNum));
                list.forEach(e -> {
                    e.setPassNum(passNumMap.getOrDefault(e.getId(), 0));
                });
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    /**
     * 抽签
     */
    private void extract(ExpertExtractBo extractBo, Long userId){
        String key = "EXPERT_EXTRACT:" + extractBo.getShId() + "_" + extractBo.getExtractId();
        AssertUtils.error(!redisUtil.tryLock(key, 5000), "请不要重复操作！");

        //查询需要抽的总人数
        XhyExpertExtract expertExtract = expertExtractMapper.selectByPrimaryKey(extractBo.getExtractId());

        //查询已经抽取并状态为同意和待通过的人数
        int extractedNum = searchExtractedNum(expertExtract.getShId(), expertExtract.getId());

        //等待抽取的人数
        int waitExtractNum = expertExtract.getSelectNum() - extractedNum;
        AssertUtils.error(waitExtractNum <= 0, "抽取名额已满");

        extractBo.setNeedPage(false);
        List<ExpertSimpleInfo> expertInfos;
        String tagIds = extractBo.getTagIdsStr();
        if (CommonUtil.isNotBlank(tagIds)) {
            Set<Long> idSet = new HashSet<>();
            expertInfos = new ArrayList<>();
            for (String tid : tagIds.split(",")) {
                List<Long> ids = expertService.getExpertIdsByTagId(extractBo.getShId(), Integer.valueOf(tid.trim()));
                if (CommonUtil.collectionIsNotNull(ids)) {
                    for (Long eid : ids) {
                        if (idSet.add(eid)) {
                            ExpertSimpleInfo info = new ExpertSimpleInfo();
                            info.setId(eid);
                            expertInfos.add(info);
                        }
                    }
                }
            }
        } else {
            expertInfos = expertService.getExpertsByCondition(extractBo, userId);
        }
        AssertUtils.error(CommonUtil.collectionIsNull(expertInfos), "当前无可抽取的专家！");

        //查询所有已抽取过的专家
        List<Long> existIds = getExpertIds(expertExtract.getShId(), expertExtract.getId());

        //可抽取的专家
        expertInfos.removeIf(e -> existIds.contains(e.getId()));
        AssertUtils.error(expertInfos.size() < waitExtractNum, "可抽取的专家数量不足");

        //将专家随机分布
        Collections.shuffle(expertInfos);

        //被抽取的专家ID
        List<ExpertSimpleInfo> extracts = expertInfos.subList(0, waitExtractNum);

        //保存记录
        List<XhyExpertExtractResult> resultList = new ArrayList<>();
        for(ExpertSimpleInfo expertSimpleInfo : extracts){
            XhyExpertExtractResult expertExtractResult = new XhyExpertExtractResult();
            expertExtractResult.setExpertId(expertSimpleInfo.getId());
            expertExtractResult.setExtractId(extractBo.getExtractId());
            expertExtractResult.setShId(extractBo.getShId());
            expertExtractResult.setStatus(0);
            expertExtractResult.setId(SequenceUtils.getLongSequence());
            resultList.add(expertExtractResult);
        }
        expertExtractResultMapper.batchInsertSelectiveWithoutGeneratedKeys(resultList);

        redisUtil.del(key);
    }

    @Override
    public void pushMessage(Integer extractId) {
        XhyExpertExtract expertExtract = expertExtractMapper.selectByPrimaryKey(extractId);
        List<Long> expertIds = getTodoExpertIds(expertExtract.getShId(), expertExtract.getId());
        if (expertIds.isEmpty()) {
            throw new ValidateException("暂无可通知的专家！");
        }
        //给专家发送通知
        ZpReceiptMessage message = new ZpReceiptMessage();
        message.setSendType(ReceiptSendTypeEnum.ALL.getId());
        message.setTitle("专家邀请");
        message.setShId(expertExtract.getShId());
        message.setLinkId(expertExtract.getId().longValue());
        message.setType(SystemMessageTypeEnum.EXPERT_EXTRACT.getType());

        List<ZpExpertInfo> expertInfos = expertService.getExpertByIds(expertExtract.getShId(), expertIds);
        List<Long> userIds = expertInfos.stream().map(ZpExpertInfo::getUserId).collect(Collectors.toList());
        receiptMessageService.send(message, userIds, ReceiptSendTypeEnum.ALL.getId());
    }

    @Override
    public void pushMessage(Integer extractId, Integer shId) {
        requireExtract(extractId, shId);
        pushMessage(extractId);
    }

    /**
     * 查询已经抽取过的专家ID
     */
    private List<Long> getExpertIds(Integer shId, Integer extractId){
        ZPExample example = new ZPExample(XhyExpertExtractResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("extractId", extractId)
                .andEqualTo("deleted", false);
        List<XhyExpertExtractResult> results = expertExtractResultMapper.selectByExample(example);
        return results.stream().map(XhyExpertExtractResult::getExpertId).collect(Collectors.toList());
    }

    /**
     * 查询已经抽取过的专家ID
     */
    private List<Long> getTodoExpertIds(Integer shId, Integer extractId){
        ZPExample example = new ZPExample(XhyExpertExtractResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("extractId", extractId)
                .andEqualTo("deleted", false).andEqualTo("status", 0);
        List<XhyExpertExtractResult> results = expertExtractResultMapper.selectByExample(example);
        return results.stream().map(XhyExpertExtractResult::getExpertId).collect(Collectors.toList());
    }

    /**
     * 查询已经抽取并状态为同意和待通过的人数
     */
    @Override
    public int searchExtractedNum(Integer shId, Integer extractId){
        ZPExample example = new ZPExample(XhyExpertExtractResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("extractId", extractId)
                .andEqualTo("deleted", false)
        .andIn("status", Lists.newArrayList(0, 1));
        return expertExtractResultMapper.selectCountByExample(example);
    }

    /**
     * 管理端按登录租户取抽签事项，防止仅凭 id 操作他租户数据。
     */
    private XhyExpertExtract requireExtract(Integer extractId, Integer shId) {
        XhyExpertExtract extract = expertExtractMapper.selectByPrimaryKeyWithTenant(extractId, shId);
        AssertUtils.error(extract == null || Boolean.TRUE.equals(extract.getDeleted()), "抽签事项不存在");
        return extract;
    }

    /**
     * 管理端按登录租户取抽签结果，结果表带 sh_id，可直接租户过滤。
     */
    private XhyExpertExtractResult requireResult(Long resultId, Integer shId) {
        XhyExpertExtractResult result = expertExtractResultMapper.selectByPrimaryKeyWithTenant(resultId, shId);
        AssertUtils.error(result == null, "记录不存在");
        return result;
    }

    @Override
    public List<XhyExpertExtract> findByShId(Integer shId){
        ZPExample example = new ZPExample(XhyExpertExtract.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" create_time desc ");
        return expertExtractMapper.selectByExample(example);
    }

    @Override
    public void saveExpertExtract(XhyExpertExtract expertExtract){
        if(expertExtract.getId() == null){
            expertExtractMapper.insertSelective(expertExtract);
        }else{
            expertExtractMapper.updateByPrimaryKeySelective(expertExtract);
        }
    }

    @Override
    public void saveExpertExtract(XhyExpertExtract expertExtract, Integer shId) {
        expertExtract.setShId(shId);
        if (expertExtract.getId() != null) {
            requireExtract(expertExtract.getId(), shId);
        }
        saveExpertExtract(expertExtract);
    }

    @Override
    public void deleteExpertExtract(Integer shId, Integer extractId) {
        XhyExpertExtract extract = requireExtract(extractId, shId);

        extract.setDeleted(true);
        extract.setUpdateTime(new Date());
        expertExtractMapper.updateByPrimaryKeySelective(extract);

        redisUtil.del("EXPERT_EXTRACT:" + shId + "_" + extractId);
    }

    @Override
    public void updateStatus(Integer extractId, Long userId, Integer status) {
        ZpExpertInfo expertInfo = expertService.getByUserId(userId);
        AssertUtils.error(expertInfo == null, "您还不是专家身份");

        XhyExpertExtractResult result = findByExpertId(expertInfo.getShId(), extractId, expertInfo.getId());
        AssertUtils.error(result == null, "没有找到邀请信息");

        result.setStatus(status);
        expertExtractResultMapper.updateByPrimaryKeySelective(result);
    }

    @Override
    public void updateStatusById(Long id, Integer status) {
        XhyExpertExtractResult result = expertExtractResultMapper.selectByPrimaryKey(id);
        AssertUtils.error(result == null, "没有找到邀请信息");

        if(status == 1) {
            //判断已通过人数是否已满
            int passedNum = countByStatus(result.getShId(), 1, result.getExtractId());
            XhyExpertExtract expertExtract = expertExtractMapper.selectByPrimaryKey(result.getExtractId());

            AssertUtils.error(expertExtract.getSelectNum() <= passedNum, "同意名额已满！");
        }

        result.setStatus(status);
        expertExtractResultMapper.updateByPrimaryKeySelective(result);
    }

    @Override
    public void updateStatusById(Long id, Integer status, Integer shId) {
        requireResult(id, shId);
        updateStatusById(id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAndExtract(ExpertExtractBo expertExtract, Long userId) {
        //没选中已有的抽签事项，先创建抽签事项
        if (expertExtract.getExtractId() == null) {
            XhyExpertExtract extract = new XhyExpertExtract();
            extract.setShId(expertExtract.getShId());
            extract.setSelectNum(expertExtract.getSelectNum());
            extract.setTitle(expertExtract.getTitle());
            saveExpertExtract(extract);
            expertExtract.setExtractId(extract.getId());
        }
        extract(expertExtract, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAndExtract(ExpertExtractBo expertExtract, Long userId, Integer shId) {
        expertExtract.setShId(shId);
        if (expertExtract.getExtractId() != null) {
            requireExtract(expertExtract.getExtractId(), shId);
        }
        saveAndExtract(expertExtract, userId);
    }

    @Override
    public Map<String, Object> resultList(Integer shId, Integer status, Integer extractId, Integer page, Integer size, String keyword) {
        PageHelper.startPage(page, size);
        List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, status, extractId, keyword);
        // 校验列表是否添加手机号掩码
        checkListCoverMobile(shId, list);
        int passExpertNum = countByStatus(shId, 1, extractId);
        int todoNum = countByStatus(shId, 0, extractId);
        int rejectNum = countByStatus(shId, -1, extractId);
        int avoidedNum = countByStatus(shId, -2, extractId);
        // 结果列表按登录租户查回事项，避免仅凭 extractId 读出他租户的抽签配置
        XhyExpertExtract expertExtract = requireExtract(extractId, shId);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        map.put("passExpertNum", passExpertNum);
        map.put("todoNum", todoNum);
        map.put("rejectNum", rejectNum);
        map.put("avoidedNum", avoidedNum);
        map.put("toDraw", expertExtract.getSelectNum() - passExpertNum - todoNum);
        map.put("expertExtract", expertExtract);
        return map;
    }

    /**
     * 校验列表是否添加手机号掩码，根据 chamber 的列表手机掩码配置决定
     */
    private void checkListCoverMobile(Integer shId, List<ExpertExtractResultVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        if (!chamberConfigService.checkListCoverMobile(shId, true)) {
            return;
        }
        for (ExpertExtractResultVo record : list) {
            if (record != null && record.getMobile() != null) {
                record.setMobile(MobileCoverUtil.coverMobile(record.getMobile()));
            }
        }
    }

    @Override
    public XhyExpertExtractResult findById(Integer extractId, Long userId) {
        ZpExpertInfo expertInfo = expertService.getByUserId(userId);
        AssertUtils.error(expertInfo == null, "您还不是专家身份");

        return findByExpertId(expertInfo.getShId(), extractId, expertInfo.getId());
    }

    public int countByStatus(Integer shId, Integer status, Integer extractId){
        ZPExample example = new ZPExample(XhyExpertExtractResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("status", status)
                .andEqualTo("extractId", extractId).andEqualTo("deleted", false);
        return expertExtractResultMapper.selectCountByExample(example);
    }

    public XhyExpertExtractResult findByExpertId(Integer shId, Integer extractId, Long expertId){
        ZPExample example = new ZPExample(XhyExpertExtractResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("extractId", extractId)
                .andEqualTo("expertId", expertId).andEqualTo("deleted", false);
        return expertExtractResultMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPoolExtract(ExpertExtractBo extractBo, Long userId) {
        XhyExpertExtract extract = new XhyExpertExtract();
        extract.setShId(extractBo.getShId());
        extract.setSelectNum(extractBo.getSelectNum() != null ? extractBo.getSelectNum() : 0);
        extract.setTitle(extractBo.getTitle());
        saveExpertExtract(extract);
        extractBo.setExtractId(extract.getId());

        extractBo.setNeedPage(false);
        List<ExpertSimpleInfo> allExperts = new ArrayList<>();
        Set<Long> addedIds = new HashSet<>();

        String tagIds = extractBo.getTagIdsStr();
        if (CommonUtil.isNotBlank(tagIds)) {
            for (String tid : tagIds.split(",")) {
                Integer tagId = Integer.valueOf(tid.trim());
                List<Long> expertIds = expertService.getExpertIdsByTagId(extractBo.getShId(), tagId);
                if (CommonUtil.collectionIsNotNull(expertIds)) {
                    for (Long eid : expertIds) {
                        if (addedIds.add(eid)) {
                            ExpertSimpleInfo info = new ExpertSimpleInfo();
                            info.setId(eid);
                            allExperts.add(info);
                        }
                    }
                }
            }
        } else {
            List<ExpertSimpleInfo> expertInfos = expertService.getExpertsByCondition(extractBo, userId);
            if (CommonUtil.collectionIsNotNull(expertInfos)) {
                for (ExpertSimpleInfo info : expertInfos) {
                    if (addedIds.add(info.getId())) {
                        allExperts.add(info);
                    }
                }
            }
        }
        AssertUtils.error(allExperts.isEmpty(), "当前无可入池的专家！");

        List<XhyExpertExtractResult> resultList = new ArrayList<>();
        for (ExpertSimpleInfo expertInfo : allExperts) {
            XhyExpertExtractResult result = new XhyExpertExtractResult();
            result.setExpertId(expertInfo.getId());
            result.setExtractId(extract.getId());
            result.setShId(extractBo.getShId());
            result.setStatus(0);
            result.setId(SequenceUtils.getLongSequence());
            resultList.add(result);
        }
        expertExtractResultMapper.batchInsertSelectiveWithoutGeneratedKeys(resultList);
    }

    @Override
    public void createPoolExtract(ExpertExtractBo extractBo, Long userId, Integer shId) {
        extractBo.setShId(shId);
        createPoolExtract(extractBo, userId);
    }

    @Override
    public void markAvoided(Long resultId, boolean avoided, String avoidReason) {
        XhyExpertExtractResult result = expertExtractResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(result == null, "记录不存在");
        if (avoided) {
            result.setStatus(-2);
            result.setAvoidReason(avoidReason);
            // 如果该专家已被抽取到，从抽签结果里去掉
            if (result.getFormalType() != null || result.getDrawParty() != null) {
                result.setFormalType(null);
                result.setDrawParty(null);
            }
        } else {
            result.setStatus(0);
            result.setAvoidReason(null);
        }
        expertExtractResultMapper.updateByPrimaryKey(result);
    }

    @Override
    public void markAvoided(Long resultId, boolean avoided, String avoidReason, Integer shId) {
        requireResult(resultId, shId);
        markAvoided(resultId, avoided, avoidReason);
    }

    @Override
    public void batchMarkAvoided(List<Long> resultIds, String avoidReason) {
        if (resultIds == null || resultIds.isEmpty()) {
            return;
        }
        for (Long resultId : resultIds) {
            markAvoided(resultId, true, avoidReason);
        }
    }

    @Override
    public void batchMarkAvoided(List<Long> resultIds, String avoidReason, Integer shId) {
        if (resultIds == null || resultIds.isEmpty()) {
            return;
        }
        for (Long resultId : resultIds) {
            requireResult(resultId, shId);
            markAvoided(resultId, true, avoidReason);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateDrawCodes(Integer shId, Integer extractId) {
        List<ExpertExtractResultVo> voList = expertExtractResultMapper.resultList(shId, null, extractId, null);
        AssertUtils.error(CommonUtil.collectionIsNull(voList), "当前无可赋码的专家");

        int maxCode = voList.stream()
                .filter(v -> v.getDrawCode() != null)
                .mapToInt(ExpertExtractResultVo::getDrawCode)
                .max().orElse(0);

        int nextCode = maxCode + 1;
        for (ExpertExtractResultVo vo : voList) {
            if (vo.getStatus() != null && vo.getStatus() == -2) continue;
            if (vo.getDrawCode() != null) continue;
            XhyExpertExtractResult r = expertExtractResultMapper.selectByPrimaryKeyWithTenant(vo.getId(), shId);
            AssertUtils.error(r == null, "记录不存在");
            r.setDrawCode(nextCode++);
            expertExtractResultMapper.updateByPrimaryKeySelective(r);
        }
    }

    @Override
    public Map<String, Object> drawOneNumber(Integer shId, Integer extractId, Integer tagId) {
        List<XhyExpertExtractResult> available = expertExtractResultMapper.selectAvailableForDraw(shId, extractId, tagId);
        AssertUtils.error(CommonUtil.collectionIsNull(available), "没有可抽取的编号了");

        Collections.shuffle(available);
        XhyExpertExtractResult picked = available.get(0);
        Map<String, Object> result = new HashMap<>();
        result.put("resultId", picked.getId());
        result.put("drawCode", picked.getDrawCode());
        return result;
    }

    @Override
    public void saveDrawResult(Long resultId, Integer formalType, String drawParty) {
        XhyExpertExtractResult result = expertExtractResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(result == null, "记录不存在");
        result.setFormalType(formalType);
        result.setDrawParty(drawParty);
        expertExtractResultMapper.updateByPrimaryKeySelective(result);
    }

    @Override
    public void saveDrawResult(Long resultId, Integer formalType, String drawParty, Integer shId) {
        requireResult(resultId, shId);
        saveDrawResult(resultId, formalType, drawParty);
    }

    @Override
    public void removeDrawResult(Long resultId) {
        XhyExpertExtractResult result = expertExtractResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(result == null, "记录不存在");
        result.setFormalType(null);
        result.setDrawParty(null);
        expertExtractResultMapper.updateByPrimaryKey(result);
    }

    @Override
    public void removeDrawResult(Long resultId, Integer shId) {
        requireResult(resultId, shId);
        removeDrawResult(resultId);
    }

    @Override
    public void clearAllDrawResults(Integer shId, Integer extractId) {
        expertExtractResultMapper.clearAllDrawResults(shId, extractId);
    }

    @Override
    public Map<String, Object> getDrawResults(Integer shId, Integer extractId) {
        List<ExpertExtractResultVo> list = expertExtractResultMapper.drawResultList(shId, extractId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", list.size());
        return map;
    }

    @Override
    public String exportResult(Integer shId, Integer extractId, String type) {
        String title;
        List<List<String>> headers;
        List<List<String>> data;
        if ("avoid".equals(type)) {
            List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, -2, extractId, null);
            AssertUtils.error(CommonUtil.collectionIsNull(list), "暂无数据可导出");
            title = "回避专家名单";
            headers = Lists.newArrayList(
                    Lists.newArrayList("姓名"),
                    Lists.newArrayList("专家分类"),
                    Lists.newArrayList("单位名称"),
                    Lists.newArrayList("回避理由")
            );
            data = list.stream().map(row -> Lists.newArrayList(
                    str(row.getUsername()),
                    str(row.getTagName()),
                    str(row.getCompanyName()),
                    str(row.getAvoidReason())
            )).collect(Collectors.toList());
        } else if ("drawResults".equals(type)) {
            List<ExpertExtractResultVo> list = expertExtractResultMapper.drawResultList(shId, extractId);
            AssertUtils.error(CommonUtil.collectionIsNull(list), "暂无数据可导出");
            title = "中签编号名单";
            headers = Lists.newArrayList(
                    Lists.newArrayList("专家分类"),
                    Lists.newArrayList("专家编号"),
                    Lists.newArrayList("抽取方"),
                    Lists.newArrayList("正式/候补")
            );
            data = list.stream().map(row -> Lists.newArrayList(
                    str(row.getTagName()),
                    row.getDrawCode() != null ? String.valueOf(row.getDrawCode()) : "",
                    str(row.getDrawParty()),
                    row.getFormalType() != null && row.getFormalType() == 1 ? "正式" : row.getFormalType() != null && row.getFormalType() == 2 ? "候补" : ""
            )).collect(Collectors.toList());
        } else if ("bundle".equals(type)) {
            List<FixedSheetData> sheets = Lists.newArrayList(
                    buildBundleAvoidSheet(shId, extractId),
                    buildBundleCodesSheet(shId, extractId),
                    buildBundleDrawResultsSheet(shId, extractId)
            );
            byte[] bytes = ExcelUtils.writeExcel(sheets);
            AssertUtils.error(bytes == null || bytes.length == 0, "导出失败");
            return cosClientUtils.uploadFile(bytes, shId, "抽签资料打包", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        } else {
            List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, null, extractId, null);
            AssertUtils.error(CommonUtil.collectionIsNull(list), "暂无数据可导出");
            List<ExpertExtractResultVo> filtered = list.stream()
                    .filter(r -> r.getDrawCode() != null && (r.getStatus() == null || r.getStatus() != -2))
                    .sorted(Comparator.comparing(ExpertExtractResultVo::getDrawCode))
                    .collect(Collectors.toList());
            title = "抽签编号对照表";
            headers = Lists.newArrayList(
                    Lists.newArrayList("抽签编号"),
                    Lists.newArrayList("专家分类"),
                    Lists.newArrayList("姓名"),
                    Lists.newArrayList("单位名称")
            );
            data = filtered.stream().map(row -> Lists.newArrayList(
                    String.valueOf(row.getDrawCode()),
                    str(row.getTagName()),
                    str(row.getUsername()),
                    str(row.getCompanyName())
            )).collect(Collectors.toList());
        }
        byte[] bytes = ExcelUtils.writeExcel(data, title, headers, null);
        return cosClientUtils.uploadFile(bytes, shId, title, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /** 打包导出：回避名单、编号对照表、抽取编号结果，合并为单个多 sheet Excel */
    private FixedSheetData buildBundleAvoidSheet(Integer shId, Integer extractId) {
        FixedSheetData sd = new FixedSheetData();
        sd.setSheetName("回避名单");
        List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, -2, extractId, null);
        if (list == null) {
            list = Collections.emptyList();
        }
        sd.setHeaders(Lists.newArrayList(
                Lists.newArrayList("姓名"),
                Lists.newArrayList("专家分类"),
                Lists.newArrayList("单位名称"),
                Lists.newArrayList("回避理由")
        ));
        sd.setData(list.stream().map(row -> Lists.newArrayList(
                str(row.getUsername()),
                str(row.getTagName()),
                str(row.getCompanyName()),
                str(row.getAvoidReason())
        )).collect(Collectors.toList()));
        return sd;
    }

    private FixedSheetData buildBundleCodesSheet(Integer shId, Integer extractId) {
        FixedSheetData sd = new FixedSheetData();
        sd.setSheetName("编号对照表");
        List<ExpertExtractResultVo> list = expertExtractResultMapper.resultList(shId, null, extractId, null);
        if (list == null) {
            list = Collections.emptyList();
        }
        List<ExpertExtractResultVo> filtered = list.stream()
                .filter(r -> r.getDrawCode() != null && (r.getStatus() == null || r.getStatus() != -2))
                .sorted(Comparator.comparing(ExpertExtractResultVo::getDrawCode))
                .collect(Collectors.toList());
        sd.setHeaders(Lists.newArrayList(
                Lists.newArrayList("抽签编号"),
                Lists.newArrayList("专家分类"),
                Lists.newArrayList("姓名"),
                Lists.newArrayList("单位名称")
        ));
        sd.setData(filtered.stream().map(row -> Lists.newArrayList(
                String.valueOf(row.getDrawCode()),
                str(row.getTagName()),
                str(row.getUsername()),
                str(row.getCompanyName())
        )).collect(Collectors.toList()));
        return sd;
    }

    private FixedSheetData buildBundleDrawResultsSheet(Integer shId, Integer extractId) {
        FixedSheetData sd = new FixedSheetData();
        sd.setSheetName("抽取编号结果");
        List<ExpertExtractResultVo> list = expertExtractResultMapper.drawResultList(shId, extractId);
        if (list == null) {
            list = Collections.emptyList();
        }
        sd.setHeaders(Lists.newArrayList(
                Lists.newArrayList("专家分类"),
                Lists.newArrayList("专家编号"),
                Lists.newArrayList("抽取方"),
                Lists.newArrayList("正式/候补")
        ));
        sd.setData(list.stream().map(row -> Lists.newArrayList(
                str(row.getTagName()),
                row.getDrawCode() != null ? String.valueOf(row.getDrawCode()) : "",
                str(row.getDrawParty()),
                row.getFormalType() != null && row.getFormalType() == 1 ? "正式" : row.getFormalType() != null && row.getFormalType() == 2 ? "候补" : ""
        )).collect(Collectors.toList()));
        return sd;
    }

    private String str(Object val) {
        return val == null ? "" : String.valueOf(val);
    }

}
