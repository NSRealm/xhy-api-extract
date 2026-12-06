package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhySignRequestFeeMapper;
import com.shy.db.dao.XhySignUpCodeMapper;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dto.RequestFeeTotalDto;
import com.shy.db.entity.XhySignRequestFee;
import com.shy.db.entity.XhySignUpCode;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报名申请（{@code XhySignUpRequest}）与其企业码/分销码的只读查询支撑（signup 域）。
 * <p>
 * 由 {@code SignUpRequestServiceImpl} 的 {@code getRequestWithCode / checkIsCompanyCode / getCodeById}
 * 原样下沉而来（逻辑逐行一致），只依赖两个 Mapper + 公共工具。
 * 目的：{@code SignUpCertServiceImpl} 原先直接注入 {@code SignUpRequestService} 取"带码的报名申请"，
 * 与 SignUpRequestServiceImpl 互注形成循环依赖；改走本支撑类后依赖方向回到无环
 * （xhy Bean 循环依赖治理 #4049 环2）。
 * <p>
 * 本类是该逻辑的唯一实现，{@code SignUpRequestServiceImpl} 的三个方法改为委托调用（对外签名不变）。
 * 约束：只允许注入 Mapper / 公共工具，不得注入任何业务 Service。
 */
@Component
public class SignUpRequestQuerySupport {

    @Autowired
    private XhySignUpRequestMapper requestMapper;
    @Autowired
    private XhySignUpCodeMapper codeMapper;
    @Autowired
    private XhySignRequestFeeMapper requestFeeMapper;

    /**
     * 按 id 取报名申请（搬自 SignUpRequestServiceImpl#getRequestById）
     */
    public XhySignUpRequest getRequestById(Long requestId) {
        return requestMapper.selectByPrimaryKey(requestId);
    }

    /**
     * 按报名申请 id 取费用行（未删除，搬自 SignUpRequestServiceImpl#getRequestFeeByRequestId）
     */
    public List<XhySignRequestFee> getRequestFeeByRequestId(Long requestId) {
        ZPExample example = new ZPExample(XhySignRequestFee.class);
        example.or().andEqualTo("requestId", requestId).andEqualTo("deleted", 0);
        return requestFeeMapper.selectByExample(example);
    }

    /**
     * 按报名单 id 集合取报名申请（未删除），按 suId 分组
     * （搬自 SignUpRequestServiceImpl#getRequestBySuIds）
     */
    public Map<Long, List<XhySignUpRequest>> getRequestBySuIds(Integer shId, List<Long> suIds) {
        if (suIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("suId", suIds);
        return requestMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhySignUpRequest::getSuId));
    }

    /**
     * 按报名申请 id 集合汇总费用（requestId → 总费用）
     * （搬自 SignUpRequestServiceImpl#getTotalFeeByRequestId）
     */
    public Map<Long, BigDecimal> getTotalFeeByRequestId(List<Long> requestIds) {
        if (requestIds.isEmpty()) {
            return new HashMap<>(0);
        }
        List<RequestFeeTotalDto> list = requestFeeMapper.getTotalFeeByRequestId(requestIds);
        return list.stream().collect(Collectors.toMap(RequestFeeTotalDto::getRequestId, RequestFeeTotalDto::getTotalFee, (o1, o2) -> o1));
    }

    /**
     * 按 id 取报名申请；若该申请用的是企业码（非分销码），顺带把码对象挂上（与原实现等价）
     */
    public XhySignUpRequest getRequestWithCode(Long requestId) {
        XhySignUpRequest request = requestMapper.selectByPrimaryKey(requestId);
        // 查询码的类型 企业码 分销码
        boolean isCompanyCode = checkIsCompanyCode(request.getCodeId());
        // 非分销码的处理
        if (request.getCodeId() > 0 && isCompanyCode) {
            XhySignUpCode signUpCode = getCodeById(request.getCodeId());
            request.setCode(signUpCode);
        }
        return request;
    }

    /**
     * 是否企业码（无分销单位即企业码）；码不存在时抛校验异常（与原实现等价）
     */
    public boolean checkIsCompanyCode(Long codeId) {
        // 没带二维码id
        if (codeId == null || codeId == 0) {
            return false;
        }
        XhySignUpCode code = getCodeById(codeId);
        if (code == null) {
            throw new ValidateException("二维码不合法!");
        }

        // 没有分销单位是企业码 有分销单位 则是分销码
        return CommonUtil.isBlank(code.getDisCompanyName());
    }

    /**
     * 按 id 取二维码（与原实现等价）
     */
    public XhySignUpCode getCodeById(long codeId) {
        return codeMapper.selectByPrimaryKey(codeId);
    }
}
