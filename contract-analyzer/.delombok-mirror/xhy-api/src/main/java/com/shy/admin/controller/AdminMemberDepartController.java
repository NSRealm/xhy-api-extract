package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.service.MemberDepartRefundService;
import com.shy.db.service.UserDepartService;
import com.shy.db.vo.MemberDepartRefundOrderVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/departUser")
@Tag(name = "会员退会api")
public class AdminMemberDepartController {
    @Resource
    private UserDepartService userDepartService;
    @Resource
    private MemberDepartRefundService memberDepartRefundService;

    @GetMapping("/list")
    @Operation(summary = "会员退会列表")
    public Object getList(@RequestShId Integer shId, String keyword, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) Integer branchId) {
        Map<String, Object> map = userDepartService.getList(shId, keyword, page, limit, branchId);
        fillRefundInfo(shId, map);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/detailByMemberId")
    @Operation(summary = "根据会员id获取退会详情")
    public Object detailByMemberId(@RequestShId Integer shId, @RequestParam Long memberId) {
        if (memberId == null) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(userDepartService.getDetailByMemberId(shId, memberId));
    }

    @SuppressWarnings("unchecked")
    private void fillRefundInfo(Integer shId, Map<String, Object> map) {
        List<TkUserDepart> list = (List<TkUserDepart>) map.get("list");
        if (list == null || list.isEmpty()) {
            return;
        }
        for (TkUserDepart depart : list) {
            List<MemberDepartRefundOrderVo> orders = memberDepartRefundService.getOrderList(shId, depart.getId());
            Optional<MemberDepartRefundOrderVo> successOrder = orders.stream()
                    .filter(e -> e.getRefundStatus() != null
                            && e.getRefundStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getStatus()))
                    .findFirst();
            MemberDepartRefundOrderVo order = successOrder.orElseGet(() -> orders.stream().findFirst().orElse(null));
            if (order == null) {
                depart.setCanRefund(false);
                depart.setDisabledReason("暂无可退入会申请缴费记录");
                continue;
            }
            depart.setPayId(order.getPayId());
            depart.setPayTime(order.getPayTime());
            depart.setPayStatus(order.getPayStatus());
            depart.setRefundStatus(order.getRefundStatus());
            depart.setRefundFee(order.getRefundFee());
            depart.setPayResult(order.getPayResult());
            depart.setCanRefund(order.getCanRefund());
            depart.setDisabledReason(order.getDisabledReason());
        }
    }

    /**
     * @param shId
     * @return
     * @desc 删除
     */
    @PostMapping("/delete")
    @Operation(summary = "删除会员退会")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        int num = userDepartService.delete(shId, id);
        return ResponseUtil.ok("删除成功条数", num);
    }


    /**
     * @return
     * @desc 编辑
     */
    @PostMapping("/update")
    @Operation(summary = "编辑会员退会")
    public Object update(TkUserDepart departUser, @RequestShId Integer shId) {
        if (departUser.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 租户只认登录令牌，忽略表单里传入的 shId
        departUser.setShId(shId);

        int num = userDepartService.update(departUser, shId);
        return ResponseUtil.ok("更新成功条数", num);
    }


}
