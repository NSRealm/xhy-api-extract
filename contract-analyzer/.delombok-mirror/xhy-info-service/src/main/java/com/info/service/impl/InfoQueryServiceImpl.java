package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.bo.InfoSetVo;
import com.info.entity.po.XhyInfoSet;
import com.shy.common.client.EsClient;
import com.info.dao.XhyInfoQueryDao;
import com.info.dao.XhyInfoSetDao;
import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.bo.XhyInfoSetBo;
import com.info.entity.common.XhyPage;
import com.info.listener.InfoQueryImportListener;
import com.info.service.InfoQueryService;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.FormClient;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.Constants;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.vo.EsInfoSetResultVo;
import com.shy.common.vo.FieldSearchVo;
import com.shy.common.vo.SearchFieldVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月28日 09:57:00
 */
@Service
public class InfoQueryServiceImpl implements InfoQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InfoQueryServiceImpl.class);
    @Autowired
    private XhyInfoQueryDao infoQueryDao;
    @Autowired
    private FormClient formClient;
    @Resource
    private EsClient esClient;
    @Autowired
    private XhyInfoSetDao infoSetDao;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public XhyPage<XhyInfoQueryBo> getList(Integer shId, Integer page, Integer size) {
        return infoQueryDao.getListByShId(shId, page, size);
    }

    @Override
    public void update(Integer shId, XhyInfoQueryBo infoQuery) {
        // 只允许修改本协会的信息查询
        XhyInfoQueryBo existing = infoQueryDao.findById(infoQuery.getId());
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), shId), "信息查询不存在或无操作权限");
        if (StringUtils.isNotBlank(infoQuery.getTitle())) {
            checkTitle(infoQuery);
        }
        infoQuery.setUpdateTime(new Date());
        infoQueryDao.updateById(infoQuery);
    }

    private void checkTitle(XhyInfoQueryBo infoQuery) {
        if (StringUtils.isNotBlank(infoQuery.getTitle())) {
            XhyInfoQueryBo existTitle = infoQueryDao.getExistTitle(infoQuery.getShId(), infoQuery.getTitle(), infoQuery.getId());
            if (existTitle != null) {
                throw new ValidateException("标题已存在！");
            }
        }
    }

    @Override
    public void create(XhyInfoQueryBo infoQuery) {
        checkTitle(infoQuery);
        infoQuery.setCreateTime(new Date());
        infoQuery.setUpdateTime(new Date());
        infoQuery.setFormId(formClient.createForm(infoQuery.getShId(), 1, infoQuery.getTitle()));
        infoQueryDao.save(infoQuery);
    }

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Integer subjectId) {
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(subjectId);
        // 搜索字段来自信息查询关联的表单，必须先校验该查询属于当前登录协会
        AssertUtils.error(infoQuery == null || !Objects.equals(infoQuery.getShId(), shId), "信息查询不存在或无操作权限");
        List<FormFieldBo> fieldList = formClient.getFields(infoQuery.getShId(), infoQuery.getFormId(), false);
        return fieldList.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType())).map(e -> {
            SearchFieldVo fieldVo = new SearchFieldVo();
            fieldVo.fromField(e);
            return fieldVo;
        }).collect(Collectors.toList());
    }

    @Override
    public void updateInfoSet(Integer shId, XhyInfoSetBo infoSet) {
        // 结果集归属其信息查询通道，先校验通道属于当前协会
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(infoSet.getInfoId());
        AssertUtils.error(infoQuery == null || !Objects.equals(infoQuery.getShId(), shId), "信息查询不存在或无操作权限");
        infoSet.setSyncEs(false);
        infoSet.setUpdateTime(new Date());
        infoSet.setShId(null);
        infoSetDao.updateById(infoSet);
    }

    public List<XhyInfoSetBo> buildResult(Integer infoId, boolean showAllField, List<XhyInfoSetBo> resultList) {
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(infoId);
        AssertUtils.error(infoQuery == null, "未找到对应的信息查询！");
        List<FormFieldBo> fieldList = formClient.getFields(infoQuery.getShId(), infoQuery.getFormId(), false);
        Map<String, FormFieldBo> fieldMap = fieldList.stream().collect(Collectors.toMap(e -> e.getId().toString(), e -> e));
        List<Long> hideFields = fieldList.stream().filter(e -> e.getOnShow() == 0).map(FormFieldBo::getId).collect(Collectors.toList());
        resultList.forEach(e -> {
            List<InfoSetVo> result = e.getInfoResult().entrySet().stream().filter(r -> showAllField || !hideFields.contains(Long.parseLong(r.getKey()))).map(r -> {
                InfoSetVo item = new InfoSetVo();
                String fieldId = r.getKey();
                FormFieldBo field = fieldMap.get(fieldId);
                if (field == null) {
                    log.error("======信息查询fieldId错误：{},{}", fieldId, e.getId());
                    return null;
                }
                BeanUtils.copyProperties(field, item);
                item.setFiledName(field.getFieldName());
                item.setFiledType(FormFieldTypeEnum.getCertFieldType(field.getParamType()));
                item.setAnswer(r.getValue());
                item.setFieldId(Long.valueOf(fieldId));
                if (!CollUtil.isEmpty(field.getOption())) {
                    Map<String, String> opMap = field.getOption().stream().collect(Collectors.toMap(o -> o.getId().toString(), FormOption::getT));
                    item.setAnswer(opMap.get(r.getValue()));
                }
                return item;
            }).filter(Objects::nonNull).sorted(Comparator.comparingInt(InfoSetVo::getSortOrder)).collect(Collectors.toList());
            e.setResult(result);
        });
        return resultList;
    }

    @Override
    public List<XhyInfoSetBo> getByConditions(Integer shId, Integer infoId, boolean showAllField, List<Long> ids) {
        List<XhyInfoSetBo> resultList = infoSetDao.findByIdsAndShId(ids, shId);
        // 按照传入的ids顺序排序
        Map<Long, Integer> idIndexMap = new HashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            idIndexMap.put(ids.get(i), i);
        }
        resultList.sort((a, b) -> {
            Integer indexA = idIndexMap.get(a.getId());
            Integer indexB = idIndexMap.get(b.getId());
            if (indexA == null && indexB == null) return 0;
            if (indexA == null) return 1;
            if (indexB == null) return -1;
            return indexA.compareTo(indexB);
        });
        return buildResult(infoId, showAllField, resultList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importInfoSet(Integer infoId, MultipartFile file, List<FieldSearchConditionBo> conditions) throws IOException {
        log.error("=============开始导入信息查询数据：{}", file.hashCode());
        long start = System.currentTimeMillis();
        try {
            EasyExcel.read(file.getInputStream(), new InfoQueryImportListener(infoQueryDao, infoSetDao, infoId, formClient, conditions)).headRowNumber(1).doReadAll();
        } finally {
            log.error("======信息查询数据导入完毕：{},耗时：{}ms", file.hashCode(), System.currentTimeMillis() - start);
            redisUtil.del(Constants.FILE_IMPORT_LOCK + infoId);
        }
    }

    @Override
    public void delete(Integer shId, Integer id) {
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(id);
        AssertUtils.error(infoQuery == null || !Objects.equals(infoQuery.getShId(), shId), "信息查询不存在或无操作权限");
        infoQueryDao.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInfoSet(Integer shId, Long id) {
        // 先标记待同步，ES 同步任务看到 deleted=true 会删除对应 ES 文档；
        // 否则软删除后 ES 仍保留该文档，列表 total 会把已删记录算进去，出现“总数 16、本页只有 4 行”
        LambdaUpdateWrapper<XhyInfoSet> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhyInfoSet::getId, id).eq(XhyInfoSet::getShId, shId).set(XhyInfoSet::getSyncEs, false);
        infoSetDao.update(new XhyInfoSet(), updateWrapper);
        infoSetDao.removeByIdAndShId(id, shId);
    }

    @Override
    public XhyPage<XhyInfoSetBo> searchInfoQueryByCondition(Integer shId, List<SearchFieldVo> conditions, Integer infoId, Integer page, Integer size, boolean showAllField) {
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(infoId);
        if (infoQuery == null || infoQuery.getDeleted() || !Objects.equals(infoQuery.getShId(), shId)) {
            throw new BizException("查询通道已关闭！");
        }
        if (CollUtil.isEmpty(conditions)) {
            //从数据库查询
            XhyPage<XhyInfoSetBo> rsPage = infoSetDao.findPageByInfoId(shId, infoId, page, size, infoQuery.getSortFieldId());
            List<XhyInfoSetBo> list = buildResult(infoId, showAllField, rsPage.getRecords());
            rsPage.setRecords(list);
            return rsPage;
        }
        conditions = formClient.checkKeyWord(shId, conditions, infoId.longValue(), SubjectEnum.INFO_QUERY.getSubjectType());
        //es的分页是从0开始，所以这里page - 1
        List<FieldSearchVo> esConditions = conditions.stream().filter(e -> CommonUtil.isNotBlank(e.getOptionId()) || CommonUtil.isNotBlank(e.getKeyword())).map(e -> {
            FieldSearchVo searchVo = new FieldSearchVo();
            searchVo.setCanVague(e.isCanVague());
            searchVo.setFieldKey(e.getFieldId().toString());
            searchVo.setFieldValue(CommonUtil.isNotBlank(e.getOptionId()) ? e.getOptionId() : e.getKeyword());
            return searchVo;
        }).collect(Collectors.toList());
        XhyPage<XhyInfoSetBo> result = new XhyPage<>();
        result.setCurrent(page);
        result.setSize(size);
        if (CollUtil.isEmpty(esConditions)) {
            return result;
        }
        EsInfoSetResultVo resultVo = esClient.searchInfoSetByEs(shId, esConditions, infoId, page - 1, size, infoQuery.getSortFieldId());
        if (resultVo == null) {
            return result;
        }
        result.setTotal(resultVo.getTotalCount());
        if (CollUtil.isEmpty(resultVo.getIds())) {
            return result;
        }
        List<XhyInfoSetBo> list = getByConditions(shId, infoId, showAllField, resultVo.getIds());
        result.setRecords(list);
        return result;
    }

    @Override
    public XhyInfoQueryBo getById(Integer infoId) {
        return infoQueryDao.findById(infoId);
    }

    @Override
    public List<SearchFieldVo> getSortFields(Integer shId, Integer subjectId) {
        XhyInfoQueryBo infoQuery = infoQueryDao.findById(subjectId);
        // 排序字段同样来自该查询关联的表单，先校验查询归属
        AssertUtils.error(infoQuery == null || !Objects.equals(infoQuery.getShId(), shId), "信息查询不存在或无操作权限");
        List<FormFieldBo> fieldList = formClient.getFields(infoQuery.getShId(), infoQuery.getFormId(), false);
        return fieldList.stream().filter(e -> FormFieldTypeEnum.canSort(e.getParamType())).map(e -> {
            SearchFieldVo fieldVo = new SearchFieldVo();
            fieldVo.fromField(e);
            return fieldVo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyInfoSetBo> findInfoSetNeedSyncEs(Integer shId, Integer size) {
        LambdaQueryWrapper<XhyInfoSet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyInfoSet::getSyncEs, false);
        wrapper.eq(XhyInfoSet::getShId, shId);
        wrapper.last(" limit " + size);
        return infoSetDao.selectList(wrapper);
    }

    @Override
    public Boolean updateEsSyncStatus(Integer shId, List<Long> ids) {
        LambdaQueryWrapper<XhyInfoSet> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyInfoSet::getId, ids);
        wrapper.eq(XhyInfoSet::getShId, shId);
        XhyInfoSetBo updateItem = new XhyInfoSetBo();
        updateItem.setSyncEs(true);
        return infoSetDao.update(updateItem, wrapper);
    }
}
