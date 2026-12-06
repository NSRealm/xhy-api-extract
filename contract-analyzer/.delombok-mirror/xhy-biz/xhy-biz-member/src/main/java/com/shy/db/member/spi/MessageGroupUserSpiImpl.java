package com.shy.db.member.spi;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.member.listener.GuestDataImportListener;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.spi.member.MessageGroupUserRowBo;
import com.shy.db.spi.member.MessageGroupUserSpi;
import com.shy.db.vo.ReceiptSendUserVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageGroupUserSpiImpl implements MessageGroupUserSpi {

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private CompanyQueryService companyQueryService;

    @Autowired
    private FormService formService;

    @Override
    public Map<String, Object> buildGroupUsersView(Integer shId, List<MessageGroupUserRowBo> groupUsers) {
        if (groupUsers == null || groupUsers.isEmpty()) {
            return null;
        }
        List<ReceiptSendUserVO> memberVoList = trans2ReceiptSendUsers(shId, groupUsers);
        MemberUserService.checkListCover(shId, memberVoList);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", memberVoList);
        map.put("total", groupUsers.size());
        return map;
    }

    @Override
    public List<?> importUsersFromExcel(InputStream excelStream, Integer shId) throws IOException {
        List<UserFormDto> list = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        readExcel(shId, excelStream, list, headers);

        list.removeIf(e -> StringUtils.isBlank(e.getMobile()));
        if (list.isEmpty()) {
            throw new ValidateException("excel未解析到数据!");
        }
        Set<String> existMobile = new HashSet<>();
        for (UserFormDto data : list) {
            if (!existMobile.add(data.getMobile())) {
                throw new ValidateException("手机号码:" + data.getMobile() + "重复");
            }
        }
        List<XhyUser> users = MemberUserService.getListByMobiles(shId, new ArrayList<>(existMobile), true);
        Map<String, XhyUser> userMap = users.stream().collect(Collectors.toMap(XhyUser::getMobile, e -> e));
        List<UserFormDto> newUser = list.stream().filter(e -> !userMap.containsKey(e.getMobile()))
                .peek(BizFormDtoToFieldAnswer::fillPropertyValues)
                .collect(Collectors.toList());
        if (!newUser.isEmpty()) {
            userService.batchInsert(shId, newUser);
        }
        List<UserFormDto> updatedUser = list.stream().filter(e -> userMap.containsKey(e.getMobile())).peek(e -> {
            e.setUserId(userMap.get(e.getMobile()).getId());
            e.fillPropertyValues();
        }).collect(Collectors.toList());
        userService.batchUpdate(shId, updatedUser);

        Map<String, UserFormDto> newUserMap = newUser.stream().collect(Collectors.toMap(UserFormDto::getMobile, e -> e));

        List<ReceiptSendUserVO> groupUsers = list.stream().map(e -> {
            XhyUser user = userMap.get(e.getMobile());
            ReceiptSendUserVO userVO = new ReceiptSendUserVO();

            if (user == null) {
                UserFormDto userFormDto = newUserMap.get(e.getMobile());
                user = new XhyUser();
                BeanUtils.copyProperties(userFormDto, user);
                user.setId(userFormDto.getUserId());
                user.setMemberId(0L);
            }
            userVO.setCompanyName(user.getCompanyName());
            userVO.setMemberId(user.getMemberId());
            userVO.setMemberType(user.getMemberType());
            userVO.setJobName(user.getJobName());
            userVO.setUserId(user.getId());
            userVO.setMemberUsers(Collections.singletonList(user.toBo()));
            return userVO;
        }).collect(Collectors.toList());
        return memberGroup(groupUsers);
    }

    private List<ReceiptSendUserVO> trans2ReceiptSendUsers(Integer shId, List<MessageGroupUserRowBo> groupUsers) {
        List<Long> userIds = groupUsers.stream().map(MessageGroupUserRowBo::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIdsWithMemberInfo(userIds);
        List<Long> memberIds = groupUsers.stream().map(MessageGroupUserRowBo::getMemberId)
                .filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyMember> memberMap = memberQueryService.getByIds(memberIds).stream()
                .filter(member -> Objects.equals(member.getShId(), shId))
                .collect(Collectors.toMap(XhyMember::getId, member -> member));
        List<Long> companyIds = memberMap.values().stream().map(XhyMember::getCompanyId)
                .filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyQueryService.getByIds(companyIds);

        List<ReceiptSendUserVO> list = groupUsers.stream().map(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            XhyMember member = memberMap.get(e.getMemberId());
            UserBo groupUser = user.toBo();
            // 默认会员身份可能属于另一条会籍，回显必须以分组保存的会籍为准。
            groupUser.setMemberId(e.getMemberId());
            groupUser.setGuId(e.getId());
            groupUser.setMemberType(member == null ? null : member.getMemberType());
            groupUser.setMemberNo(member == null ? null : member.getMemberNo());
            groupUser.setJobName(member == null ? null : member.getJobName());
            groupUser.setUserType(null);
            if (member != null) {
                if (Objects.equals(member.getUserId(), user.getId())) {
                    groupUser.setUserType(Objects.equals(member.getMemberType(), 1) ? 2 : 1);
                } else {
                    user.getMemberInfos().stream()
                            .filter(info -> Objects.equals(info.getId(), member.getId()))
                            .findFirst().ifPresent(info -> groupUser.setUserType(info.getUserType()));
                    if (groupUser.getUserType() == null && Objects.equals(member.getMemberType(), 2)
                            && member.getCompanyId() != null && member.getCompanyId() > 0
                            && Objects.equals(member.getCompanyId(), user.getCompanyId())
                            && Boolean.TRUE.equals(user.getAuthStatus())) {
                        groupUser.setUserType(UserTypeEnum.STAFF.getUserType());
                    }
                }
            } else if (Objects.equals(e.getMemberId(), 0L)) {
                groupUser.setJobName(UserTypeEnum.GUEST_OTHER.getDesc());
                groupUser.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
            }
            ReceiptSendUserVO userVO = new ReceiptSendUserVO();
            userVO.setCompanyName(user.getCompanyName());
            if (member != null && member.getCompanyId() != null && member.getCompanyId() > 0) {
                XhyCompany company = companyMap.get(member.getCompanyId());
                userVO.setCompanyName(company != null && Objects.equals(company.getShId(), shId)
                        && !Boolean.TRUE.equals(company.getDeleted()) ? company.getCompanyName() : null);
            }
            userVO.setMemberId(e.getMemberId());
            userVO.setMemberType(groupUser.getMemberType());
            userVO.setJobName(groupUser.getJobName());
            userVO.setUserId(e.getUserId());
            userVO.setMemberUsers(Collections.singletonList(groupUser));
            return userVO;
        }).collect(Collectors.toList());

        return memberGroup(list);
    }

    private List<ReceiptSendUserVO> memberGroup(List<ReceiptSendUserVO> list) {
        Map<Long, List<ReceiptSendUserVO>> memberMap = list.stream().filter(e -> e.getMemberId() > 0)
                .collect(Collectors.groupingBy(ReceiptSendUserVO::getMemberId));
        List<ReceiptSendUserVO> members = memberMap.values().stream().map(e -> {
            ReceiptSendUserVO userVO = new ReceiptSendUserVO();
            BeanUtils.copyProperties(e.get(0), userVO);
            // 保留每条记录已匹配的身份和 guId，不能再次按 userId 还原默认身份。
            List<UserBo> userList = e.stream().flatMap(u -> u.getMemberUsers().stream()).collect(Collectors.toList());
            userVO.setMemberUsers(userList);
            return userVO;
        }).collect(Collectors.toList());
        List<ReceiptSendUserVO> guests = list.stream().filter(e -> e.getMemberId() == 0).collect(Collectors.toList());
        members.addAll(guests);
        return members;
    }

    private void readExcel(Integer shId, InputStream excelStream, List<UserFormDto> list, List<String> headers) throws IOException {
        List<XhyFormField> userFields = formService.getUserFields(shId);
        ExcelReaderBuilder read = EasyExcel.read(excelStream, new GuestDataImportListener(list, headers, userFields));

        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }
}
