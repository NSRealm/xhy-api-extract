package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.event.ExhibitionRegistrationRegistrationEvent;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.service.MemberCompanyService;

import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.listener.ExhibitionUserImportListener;
import com.shy.db.dao.ZpExhibitionCompanyShowMapper;
import com.shy.db.dao.ZpExhibitionContentMapper;
import com.shy.db.dao.ZpExhibitionMapper;
import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.dao.ZpExhibitionProductMapper;
import com.shy.db.dto.ExhibitionActivityDto;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExhibitionActivityVo;
import com.shy.db.vo.ExhibitionStatVo;
import com.shy.db.vo.ExhibitionUserVo;
import com.shy.db.vo.StatSignUpUser;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
@Service
public class ExhibitionServiceImpl implements ExhibitionService {

    @Resource
    private ZpExhibitionMapper exhibitionMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private ExhibitionSignUserService exhibitionSignUserService;
    @Resource
    private FormService formService;
    @Resource
    private XhySignUpInfoMapper signUpInfoMapper;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Resource
    private QuestionnaireService questionnaireService;
    @Resource
    private ActivityService activityService;
    @Resource
    private SignUpRequestService signUpRequestService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private UserService userService;
    @Resource
    private ZpExhibitionProductMapper exhibitionProductMapper;
    @Resource
    private CompanyService companyService;
    @Resource
    private MemberCompanyService MemberCompanyService;
    @Resource
    private ProductService productService;
    @Resource
    private ZpExhibitionContentMapper exhibitionContentMapper;
    @Resource
    private ZpExhibitionCompanyShowMapper exhibitionCompanyShowMapper;
    @Resource
    private CompanyShowService companyShowService;

    @EventListener(ExhibitionRegistrationRegistrationEvent.class)
    public void validExhibitionRegistration(ExhibitionRegistrationRegistrationEvent event) {
        // 通过 ID 列表加载实体
        List<XhySignUpUser> signUpUsers = signUpUserService.getByIds(event.getSignUserId());
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(event.getSuId());

        validExhibitionRegistration(signUpInfo.getShId(), signUpUsers, event.getUserId(), event.getMemberId(), signUpInfo);
    }

    @Override
    public List<ZpExhibition> getList(Integer shId, Boolean publishStatus) {
        ZPExample example = new ZPExample(ZpExhibition.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        example.setOrderByClause(" publish_time desc , create_time desc ");
        List<ZpExhibition> list = exhibitionMapper.selectByExample(example);

        if (list != null && !list.isEmpty()) {
            //信息收集
            List<Long> questionIds = list.stream().map(ZpExhibition::getInfoQuestionId).collect(Collectors.toList());
            if (!questionIds.isEmpty()) {
                //统计参观人员数量
                List<StatSignUpUser> visitorUsers = questionnaireService.countByQuestionIds(shId, questionIds);
                if (visitorUsers != null && !visitorUsers.isEmpty()) {
                    Map<Long, Integer> statMap = visitorUsers.stream().collect(Collectors.toMap(StatSignUpUser::getSubjectId, StatSignUpUser::getUserCount));
                    list.forEach(e -> {
                        e.setVisitCount(statMap.getOrDefault(e.getInfoQuestionId(), 0));
                    });
                }
            }
            List<Long> exhibitionIds = list.stream().map(ZpExhibition::getId).collect(Collectors.toList());
            //统计参展人员数量
            List<StatSignUpUser> statSignUpUsers = exhibitionSignUserService.countBySubjectIdsAndType(shId, exhibitionIds, SignUpTypeEnum.EXHIBITION.getType());
            if (statSignUpUsers != null && !statSignUpUsers.isEmpty()) {
                Map<Long, Integer> signUpUserMap = statSignUpUsers.stream().collect(Collectors.toMap(StatSignUpUser::getSubjectId, StatSignUpUser::getUserCount));
                list.forEach(e -> {
                    e.setVenderCount(signUpUserMap.getOrDefault(e.getId(), 0));
                });
            }
            //统计产品数量
            List<ExhibitionStatVo> voList = exhibitionProductMapper.countByExhibitionId(shId, exhibitionIds);
            if (voList != null && !voList.isEmpty()) {
                Map<Long, Integer> map = voList.stream().collect(Collectors.toMap(ExhibitionStatVo::getExhibitionId, ExhibitionStatVo::getCount));
                list.forEach(e -> {
                    e.setProductCount(map.getOrDefault(e.getId(), 0));
                });
            }
            //统计企业展示数量
            List<ExhibitionStatVo> companyShowList = exhibitionCompanyShowMapper.countByExhibitionId(shId, exhibitionIds);
            if (companyShowList != null && !companyShowList.isEmpty()) {
                Map<Long, Integer> map = companyShowList.stream().collect(Collectors.toMap(ExhibitionStatVo::getExhibitionId, ExhibitionStatVo::getCount));
                list.forEach(e -> {
                    e.setCompanyShowCount(map.getOrDefault(e.getId(), 0));
                });
            }
        }
        return list;
    }

    @Override
    @Transactional
    public void insert(ZpExhibition exhibition) {

        //校验信息收集是否已经被使用
        if (exhibition.getInfoQuestionId() != null) {
            int count = checkQuestionId(exhibition.getInfoQuestionId(), null);
            if (count > 0) {
                throw new ValidateException("信息收集已被别的展会使用！");
            }
        }

        //插入会展信息
        Long id = SequenceUtils.getLongSequence();
        exhibition.setId(id);

        //处理会展和活动的关联信息
        if (exhibition.getActivityDtos() != null) {
            exhibition.setActivityConfig(JsonUtils.objectToJson(exhibition.getActivityDtos()));
        }

        exhibition.setCreateTime(new Date());
        exhibition.setUpdateTime(new Date());
        exhibitionMapper.insertSelective(exhibition);

        if (CommonUtil.isNotBlank(exhibition.getDescription()) || CommonUtil.isNotBlank(exhibition.getChatPage())
                || CommonUtil.isNotBlank(exhibition.getLivePage())) {
            ZpExhibitionContent content = new ZpExhibitionContent();
            content.setShId(exhibition.getShId());
            content.setExhibitionId(exhibition.getId());
            content.setDescription(exhibition.getDescription());
            content.setChatPage(exhibition.getChatPage());
            content.setLivePage(exhibition.getLivePage());
            content.setCreateTime(new Date());
            content.setUpdateTime(new Date());
            exhibitionContentMapper.insertSelective(content);
        }

        //报名信息
        if (exhibition.getSignUpInfo() != null) {
            addSignUpInfo(exhibition);
        }

    }

    /**
     * 展会保存时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 exhibition 实体）。
     */
    public void addSignUpInfo(ZpExhibition exhibition) {
        XhySignUpInfo signUpInfo = SignUpInfoAssembler.assemble(exhibition.getSignUpInfo(), exhibition.getShId(),
                exhibition.getId(), exhibition.getTitle(), null);
        signUpInfo.setType(SignUpTypeEnum.EXHIBITION.getType());
        Long formId = formService.initForm(exhibition.getShId(), SubjectEnum.EXHIBITION, 1);
        signUpInfo.setFormId(formId);
        signUpInfoMapper.insertSelective(signUpInfo);

        List<XhySignUpFee> feeList = exhibition.getFeeList();
        signUpFeeService.addFeeList(feeList, signUpInfo);
    }

    public int checkQuestionId(Long questionId, Long exhibitionId) {
        ZPExample example = new ZPExample(ZpExhibition.class);
        Example.Criteria criteria = example.and().andEqualTo("infoQuestionId", questionId).andEqualTo("deleted", "0");
        if (exhibitionId != null) {
            criteria.andNotEqualTo("id", exhibitionId);
        }
        return exhibitionMapper.selectCountByExample(example);
    }

    @Override
    @Transactional
    public void update(ZpExhibition exhibition) {

        //校验信息收集是否已经被使用
        if (exhibition.getInfoQuestionId() != null) {
            int count = checkQuestionId(exhibition.getInfoQuestionId(), exhibition.getId());
            if (count > 0) {
                throw new ValidateException("信息收集已被别的展会使用！");
            }
        }

        //新增关联信息
        if (exhibition.getActivityDtos() != null) {
            exhibition.setActivityConfig(JsonUtils.objectToJson(exhibition.getActivityDtos()));
        } else {
            exhibition.setActivityConfig(null);
        }

        exhibitionMapper.updateByPrimaryKeySelective(exhibition);

        //更新富文本框的内容
        if (CommonUtil.isNotBlank(exhibition.getDescription()) || CommonUtil.isNotBlank(exhibition.getChatPage())
                || CommonUtil.isNotBlank(exhibition.getLivePage())) {
            ZpExhibitionContent content = findByExhibitionId(exhibition.getShId(), exhibition.getId());
            if (content == null) {
                content = new ZpExhibitionContent();
                content.setCreateTime(new Date());
            }
            content.setShId(exhibition.getShId());
            content.setExhibitionId(exhibition.getId());
            content.setDescription(exhibition.getDescription());
            content.setChatPage(exhibition.getChatPage());
            content.setLivePage(exhibition.getLivePage());
            content.setUpdateTime(new Date());
            if (content.getId() == null) {
                exhibitionContentMapper.insertSelective(content);
            } else {
                exhibitionContentMapper.updateByPrimaryKeySelective(content);
            }
        }

        //清空活动
        if (exhibition.getActivityConfig() == null) {
            exhibitionMapper.clearActivityConfig(exhibition.getId());
        }

        //清空信息收集
        if (exhibition.getInfoQuestionId() == null) {
            exhibitionMapper.clearInfoQuestionId(exhibition.getId());
        }

        //更新报名配置
        if (exhibition.getSignUpInfo() != null) {
            XhySignUpInfo signUpInfo = exhibition.getSignUpInfo();
            signUpInfo.setTitle(exhibition.getTitle());
            signUpInfoService.updateById(signUpInfo);
        }
    }

    public ZpExhibitionContent findByExhibitionId(Integer shId, Long exhibitionId) {
        ZPExample example = new ZPExample(ZpExhibitionContent.class);
        example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId).andEqualTo("deleted", false);
        return exhibitionContentMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpExhibition getDetail(Long id, ZpLogin login) {

        ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKey(id);
        if (exhibition != null) {
            if (CommonUtil.isNotBlank(exhibition.getActivityConfig())) {
                exhibition.setActivityDtos(JsonUtils.jsonToList(exhibition.getActivityConfig(), ExhibitionActivityDto.class));
            }
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(id, SignUpTypeEnum.EXHIBITION.getType());
            exhibition.setSuId(signUpInfo.getId());
            if (login != null) {
                int registerCount = signUpRequestService.getSignUpRegisterCount(login.getUserId(), signUpInfo.getId());
                exhibition.setRegisterCount(registerCount);
            }
            ZpExhibitionContent content = findByExhibitionId(exhibition.getShId(), exhibition.getId());
            if (content != null) {
                exhibition.setDescription(content.getDescription());
                exhibition.setChatPage(content.getChatPage());
                exhibition.setLivePage(content.getLivePage());
            }
        }

        return exhibition;
    }

    @Override
    public ZpExhibition getDetail(Long id, Integer shId) {
        // 管理端详情按 id + 租户校验，避免跨租户读取
        assertExhibitionTenant(id, shId);
        return getDetail(id, (ZpLogin) null);
    }

    @Override
    public void assertExhibitionTenant(Long id, Integer shId) {
        ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exhibition == null) {
            throw new ValidateException("展会不存在！");
        }
    }

    @Override
    public void delete(Long id, Integer shId) {
        // 删除前按 id + 租户确认归属
        assertExhibitionTenant(id, shId);
        delete(id);
    }

    @Override
    public void online(Long id, Boolean publishStatus, Integer shId) {
        // 上下线前按 id + 租户确认归属
        assertExhibitionTenant(id, shId);
        online(id, publishStatus);
    }

    @Override
    public void delete(Long id) {
        exhibitionMapper.logicDeleteById(id);
    }

    @Override
    public void online(Long id, Boolean publishStatus) {
        ZpExhibition exhibition = new ZpExhibition();
        exhibition.setId(id);
        exhibition.setPublishStatus(publishStatus);
        exhibition.setUpdateTime(new Date());
        exhibitionMapper.updateByPrimaryKeySelective(exhibition);
    }

    @Override
    public List<ExhibitionActivityVo> getActivitys(Integer shId, Long id) {

        List<ExhibitionActivityVo> result = new ArrayList<>();

        ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKey(id);

        if (exhibition != null && CommonUtil.isNotBlank(exhibition.getActivityConfig())) {
            List<ExhibitionActivityDto> list = JsonUtils.jsonToList(exhibition.getActivityConfig(), ExhibitionActivityDto.class);
            for (ExhibitionActivityDto dto : list) {
                ExhibitionActivityVo vo = new ExhibitionActivityVo();
                if(dto.getActivityIds() != null && !dto.getActivityIds().isEmpty()){
                    List<XhyActivity> activities = activityService.getByIds(dto.getActivityIds());
                    //重新排序
                    List<XhyActivity> newActivities = sortByList(activities, dto.getActivityIds());
                    vo.setActivitys(newActivities);
                }
                vo.setTitle(dto.getTitle());
                vo.setThumbImg(dto.getThumbImg());
                result.add(vo);
            }
        }

        return result;
    }

    private List<XhyActivity> sortByList(List<XhyActivity> activities, List<Integer> activityIds){
        List<XhyActivity> result = new ArrayList<>();
        Map<Integer, XhyActivity> map = activities.stream().collect(Collectors.toMap(XhyActivity::getId, e -> e));
        for(Integer activityId : activityIds){
            if(map.containsKey(activityId)){
                result.add(map.get(activityId));
            }
        }
        return result;
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(ZpExhibition.class);
        example.or().andIn("id", ids);
        example.selectProperties("id", "title");
        return exhibitionMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(e -> e.getId().toString(), ZpExhibition::getTitle));
    }

    @Override
    public ZpExhibition getExhibitionById(Long id) {
        ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKey(id);
        if (exhibition == null) {
            throw new ValidateException("未找到展会信息！");
        }
        XhySignUpFee signUpFee = signUpInfoService.getSignUpFeeBySubjectIdAndType(id, SignUpTypeEnum.EXHIBITION.getType());
        if (signUpFee != null) {
            exhibition.setMemberFee(signUpFee.getMemberFee());
            exhibition.setNoMemberFee(signUpFee.getNoMemberFee());
        }
        return exhibition;
    }

    @Override
    public Map<String, Object> getExhibitionUsers(Long exhibitionId, String keyword, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, SignUpTypeEnum.EXHIBITION.getType());

        PageHelper.startPage(page, size);
        List<ExhibitionUserVo> users = exhibitionSignUserService.getExhibitionUsers(signUpInfo.getId(), keyword, exhibitionId);
        Map<String, Object> map = new HashMap<>();
        map.put("list", users);
        map.put("total", ((int) PageInfo.of(users).getTotal()));
        return map;
    }

    @Override
    public List<ExhibitionUserVo> getExhibitionUsers(Long exhibitionId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, SignUpTypeEnum.EXHIBITION.getType());
        return exhibitionSignUserService.getExhibitionUsers(signUpInfo.getId(), null, exhibitionId);
    }

    @Override
    public void batchInsertUser(List<XhySignUpUser> users) {
        signUpUserService.batchInsert(users);
    }

    @Override
    public String exportUsers(Long exhibitionId) {
        List<ExhibitionUserVo> exhibitionUsers = getExhibitionUsers(exhibitionId);
        if (exhibitionUsers.isEmpty()) {
            throw new ValidateException("暂无报名人员，无法导出！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, 4);
        ZpExhibition exhibition = exhibitionMapper.selectByPrimaryKey(exhibitionId);
        List<XhyFormField> questions = formService.getFields(exhibition.getShId(), signUpInfo.getFormId(), true);
        if (questions == null || questions.isEmpty()) {
            throw new ValidateException("没有题目，无法导出！");
        }
        List<List<String>> headers = questions.stream().map(e -> Collections.singletonList(e.getFieldName())).collect(Collectors.toList());

        List<XhyFormAnswer> answers = formService.getAnsByFormId(exhibition.getShId(), signUpInfo.getFormId());

        Map<Long, XhyFormAnswer> userAnswerMap = new HashMap<>();
        if (answers != null && !answers.isEmpty()) {
            userAnswerMap = answers.stream().collect(Collectors.toMap(XhyFormAnswer::getUserId, e -> e, (a, b) -> b));
        }

        List<List<String>> data = new ArrayList<>();
        for (ExhibitionUserVo vo : exhibitionUsers) {
            List<String> row = new ArrayList<>();

            XhyFormAnswer userAnswer = userAnswerMap.getOrDefault(vo.getUserId(), null);
            if (userAnswer != null) {
                Map<Long, String> answerMap = userAnswer.getAnswers().stream().collect(Collectors.
                        toMap(FormFieldBo::getId, FormFieldBo::getAnswer, (a, b) -> a));
                for (XhyFormField question : questions) {
                    row.add(answerMap.get(question.getId()));
                }
            } else {
                for (XhyFormField question : questions) {
                    if (CommonUtil.isNotBlank(question.getFieldProperty())) {
                        row.add(getFieldValue(question.getFieldProperty(), vo));
                    } else {
                        row.add("");
                    }
                }
            }

            row.add(DateUtil.format(vo.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            data.add(row);
        }

        byte[] bytes = ExcelUtils.writeExcel(data, exhibition.getTitle() + "-报名信息表", headers, null);
        return cosClientUtils.uploadFile(bytes, exhibition.getShId(), exhibition.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void importUser(Integer shId, Long exhibitionId, MultipartFile file) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, SignUpTypeEnum.EXHIBITION.getType());
        if (signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), shId)) {
            throw new ValidateException("未找到当前协会的展会报名配置！");
        }
        try {
            EasyExcel.read(file.getInputStream(), new ExhibitionUserImportListener(this, signUpInfo, userService, formService, signUpUserService))
                    .headRowNumber(1).doReadAll();
        } catch (Exception e) {
            throw new ValidateException(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
        }
    }

    @Override
    public void addProducts(Integer shId, Long exhibitionId, Long companyId, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new ValidateException("请选择需要发布的产品");
        }
        //1，只能上线已审核通过并且已上线的产品
        List<XhyProduct> products = productService.findByProductIds(shId, productIds);

        if (products == null || products.isEmpty()) {
            throw new ValidateException("当前选中产品都不能发布，请检查审核状态和上线状态");
        }

        productIds = products.stream().map(XhyProduct::getId).collect(Collectors.toList());

        //2, 获取数据库中当前展会当前公司下的所有已选择的产品
        List<Long> dbExhibitionProductIds = exhibitionProductMapper.getSelectedProductIds(shId, companyId, exhibitionId);

        //取交集
        List<Long> retainList = new ArrayList<>(productIds);
        retainList.retainAll(dbExhibitionProductIds);
        //新增的集合
        productIds.removeAll(retainList);
        //删除的集合
        dbExhibitionProductIds.removeAll(retainList);

        //3，新增新的关联关系
        List<ZpExhibitionProduct> exhibitionProducts = new ArrayList<>();
        for (Long productId : productIds) {
            ZpExhibitionProduct exhibitionProduct = new ZpExhibitionProduct();
            exhibitionProduct.setExhibitionId(exhibitionId);
            exhibitionProduct.setProductId(productId);
            exhibitionProduct.setShId(shId);
            exhibitionProduct.setCreateTime(new Date());
            exhibitionProduct.setUpdateTime(new Date());
            exhibitionProducts.add(exhibitionProduct);
        }
        if (!exhibitionProducts.isEmpty()) {
            exhibitionProductMapper.batchInsertSelective(exhibitionProducts);
        }

        //4，删除关联关系
        if (!dbExhibitionProductIds.isEmpty()) {
            deleteExhibitionProducts(shId, exhibitionId, dbExhibitionProductIds);
        }
    }

    public void deleteExhibitionProducts(Integer shId, Long exhibitionId, List<Long> productIds) {
        ZPExample example = new ZPExample(ZpExhibitionProduct.class);
        example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId).andIn("productId", productIds);
        exhibitionProductMapper.deleteByExample(example);
    }

    @Override
    public Map<String, Object> checkCanAddProducts(Integer shId, Long userId, Long memberId, Long exhibitionId) {
        //判断当前userId对当前展会是否有申请记录
        Map<String, Object> result = new HashMap<>();
        List<Long> companyIds = MemberCompanyService.findCompanyIdByUser(shId, userId, memberId);

        //如果companyId不存在则不能添加产品
        if (companyIds.isEmpty()) {
            result.put("canAddProducts", false);
            return result;
        }

        //判断companyId是否已经报名，并且审核通过，否则不能添加
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exhibitionId, SignUpTypeEnum.EXHIBITION.getType());
        if (signUpInfo != null) {
            List<XhySignUpUser> xhySignUpUsers = exhibitionSignUserService.findBySuIdAndCompanyIds(shId, signUpInfo.getId(), companyIds);
            if (xhySignUpUsers.isEmpty()) {
                result.put("canAddProducts", false);
                return result;
            }

            XhyCompany company = companyService.findById(xhySignUpUsers.get(0).getCompanyId(), false);
            result.put("canAddProducts", true);
            result.put("companyId", company.getId());
            result.put("companyName", company.getCompanyName());
        }

        return result;
    }

    public ZpExhibitionProduct findByExhibitionIdAndProductId(Integer shId, Long exhibitionId, Long productId) {
        ZPExample example = new ZPExample(ZpExhibitionProduct.class);
        example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId).andEqualTo("productId", productId);
        return exhibitionProductMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void removeProduct(Integer shId, Long exhibitionId, Long productId) {
        ZpExhibitionProduct exhibitionProduct = findByExhibitionIdAndProductId(shId, exhibitionId, productId);
        if (exhibitionProduct != null) {
            exhibitionProductMapper.deleteByPrimaryKey(exhibitionProduct.getId());
        }
    }

    /**
     * 如果报名单位已存在，则只有管理员，负责人，联系人能报名
     */
    @Override
    public void validExhibitionRegistration(Integer shId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, XhySignUpInfo signUpInfo) {
        if (signUpUsers.isEmpty()) {
            throw new ValidateException("报名信息不能为空");
        }
        if (signUpUsers.size() > 1) {
            throw new ValidateException("展会不支持多人报名");
        }
        XhySignUpUser signUpUser = signUpUsers.get(0);
        XhyFormAnswer formAnswers = signUpUser.getFormAnswers();
        formAnswers.setShId(shId);
        formAnswers.setFormId(signUpInfo.getFormId());
        Map<String, String> map = formService.getFieldPropertyAnswer(signUpUser.getFormAnswers().getAnswers());
        if (map != null) {
            String companyName = map.get("companyName");
            if (CommonUtil.isBlank(companyName)) {
                throw new ValidateException("单位名称不能为空");
            }
            //校验当前公司是否已经报过名
            XhyCompany company = companyService.getExistByCompanyName(signUpUser.getShId(), companyName);
            if (company != null) {
                //校验公司是否已报名
                List<XhySignUpUser> signUpUserList = exhibitionSignUserService.findBySuIdAndCompanyIds(shId, signUpInfo.getId(), Lists.newArrayList(company.getId()));
                if (signUpUserList != null && !signUpUserList.isEmpty()) {
                    throw new ValidateException("当前公司已报名！");
                }
            }
        }
    }


    @Override
    public void addCompanyShow(Integer shId, Long exhibitionId, List<Integer> companyShowIds) {

        //删除数据库
        removeCompanyShow(exhibitionId);

        if (companyShowIds != null && !companyShowIds.isEmpty()) {
            List<ZpExhibitionCompanyShow> companyShows = new ArrayList<>();
            for (Integer companyShowId : companyShowIds) {
                ZpExhibitionCompanyShow exhibitionCompanyShow = new ZpExhibitionCompanyShow();
                exhibitionCompanyShow.setCompanyShowId(companyShowId);
                exhibitionCompanyShow.setExhibitionId(exhibitionId);
                exhibitionCompanyShow.setShId(shId);
                companyShows.add(exhibitionCompanyShow);
            }
            exhibitionCompanyShowMapper.batchInsertSelective(companyShows);
        }
    }

    public void removeCompanyShow(Long exhibitionId) {
        ZPExample example = new ZPExample(ZpExhibitionCompanyShow.class);
        example.and().andEqualTo("exhibitionId", exhibitionId);
        exhibitionCompanyShowMapper.deleteByExample(example);
    }

    @Override
    public void removeCompanyShow(Integer shId, Long exhibitionId, Long companyShowId) {
        ZPExample example = new ZPExample(ZpExhibitionCompanyShow.class);
        example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId).andEqualTo("companyShowId", companyShowId);
        exhibitionCompanyShowMapper.deleteByExample(example);
    }

    public List<ZpExhibitionCompanyShow> findCompanyShowsByExhibitionId(Integer shId, Long exhibitionId) {
        ZPExample example = new ZPExample(ZpExhibitionCompanyShow.class);
        example.and().andEqualTo("shId", shId).andEqualTo("exhibitionId", exhibitionId);
        return exhibitionCompanyShowMapper.selectByExample(example);
    }

    @Override
    public List<ZpExhibitionCompanyShow> getCompanyShows(Integer shId, Long exhibitionId) {
        List<ZpExhibitionCompanyShow> companyShows = findCompanyShowsByExhibitionId(shId, exhibitionId);
        if (companyShows != null && !companyShows.isEmpty()) {
            List<Integer> companyShowIds = companyShows.stream().map(ZpExhibitionCompanyShow::getCompanyShowId).collect(Collectors.toList());
            Map<Integer, ZpCompanyShow> map = companyShowService.findByIds(companyShowIds);
            companyShows.forEach(e -> {
                ZpCompanyShow companyShow = map.getOrDefault(e.getCompanyShowId(), new ZpCompanyShow());
                e.setCompanyName(companyShow.getCompanyName());
                e.setThumbImg(companyShow.getThumbImg());
            });
        }
        return companyShows;
    }

    @Override
    public List<Long> getSelectedProductIds(Integer shId, Long companyId, Long exhibitionId) {
        return exhibitionProductMapper.getSelectedProductIds(shId, companyId, exhibitionId);
    }

    @Override
    public List<XhyProduct> getShowProducts(Integer shId, Long exhibitionId) {
        return exhibitionProductMapper.getShowProducts(shId, exhibitionId);
    }

    @Override
    public List<XhyProduct> exhibitionProducts(Integer shId, Long exhibitionId, String companyName, String productName) {
        return exhibitionProductMapper.exhibitionProducts(shId, exhibitionId, companyName, productName);
    }

    private String getFieldValue(String fieldName, ExhibitionUserVo exhibitionUserVo) {
        try {
            Field field = exhibitionUserVo.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (String) field.get(exhibitionUserVo);
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(OrderTypeEnum.EXHIBITION_FEE.getOrderType());
    }
}
