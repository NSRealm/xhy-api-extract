package com.shy.db.eleInvoice.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.exception.BizException;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.eleInvoice.dto.InvoiceTypeDto;
import com.shy.db.eleInvoice.dto.InvoiceTypeEnum;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.FavouredPolicyItem;
import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.dto.pst.RedPunchResult;
import com.shy.db.eleInvoice.dto.pst.TaxDiscCodeEnum;
import com.shy.db.eleInvoice.util.InvoiceTextUtils;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.service.InvoiceService;
import org.springframework.scheduling.annotation.Async;

import java.util.List;

/**
 * @author lxl
 * @date 2024/9/9
 * @desc
 */
public interface EleInvoiceHandler {

    XhyEleInvoiceInfo getInvoiceData(Integer shId);
    /**
     * 获取登录/授权地址
     */
    String getRedirectUrl(Integer shId);

    /**
     * 授权回调
     * @param shId shId
     * @param code 用于换取token
     */
    void callBack(Integer shId, String code, String taxNum);

    /**
     * 获取开票设备列表
     */
    List<AppIdVo> getAppIdList(Integer shId, Boolean refresh, Long adminId);

    /**
     * 获取优惠策略列表
     */
    List<FavouredPolicyItem> getFavouredPolicy(Integer shId);

    /**
     * 获取开票类型 大体上分为数电票和其他票
     *
     * @param plx QD和其他类型
     */
    default List<InvoiceTypeDto> getInvoiceType(String plx){
        List<String> allType = TaxDiscCodeEnum.getAllType();
        if (!allType.contains(plx)) {
            throw new ValidateException("系统暂不支持您当前的税盘类型");
        }
        if ("QD".equals(plx)) {
            return InvoiceTypeEnum.getInvoiceByType(2);
        } else {
            return InvoiceTypeEnum.getInvoiceByType(1);
        }
    }

    /**
     * 获取商品编号的树形结构数据
     */
    Object getProductCodeTree(Integer shId);

    /**
     * 预览图片
     * @param shId   shId
     * @param  billNumber 订单号
     * @return 发票预览图片路径
     */
    String preview(Integer shId, String billNumber);

    /**
     * 提交开票数据 -- 生成待开记录
     * @param shId                      shId
     * @param arInvoice 开票申请信息
     */
    void commitData(Integer shId, ArInvoicePreReceiveDto arInvoice);

    /**
     * 确认开票
     *
     * @param shId       shId
     * @param billNumber 订单号 订单表id
     * @return 二维码图片地址与发票号码（上层写入 zp_invoice_record）；
     * **返回 null 表示"第三方还在开票中"**（提交成功但尚未出票，属正常延迟），
     * 上层应保持「开票中」并在下一轮继续轮询，不能当成失败。
     */
    InvoiceConfirmResult invoiceConfirm(Integer shId, String billNumber);

    /**
     * 红冲（全额）
     *
     * @return 三态结果：成功 / 已受理（转红字确认单，非失败）/ 失败
     */
    RedPunchResult redPunch(Integer shId, String billNumber, String invoiceHeader, String appId);

    /**
     * 异步执行红冲并把结果回写。
     *
     * 这里**不捕获调用异常**：状态与回查队列已在发起时（InvoiceService.startRedPunch）落好——
     * 入队代表"我们要冲这张票"，与这次调用是否拿到响应无关。超时/网络中断/解析异常一律不猜
     * "到底发出去没有"，保持「红冲处理中」由 RedPunchConfirmTask 按票况收敛（实测票税通会在
     * 客户端读超时后仍然冲红成功，按失败回滚会让本地与税局侧不一致）；异常冒到 Spring 异步异常
     * 处理器记日志，请求上下文由 PstEleInvoiceUtil 落 ERROR。
     */
    @Async
    default void doRedPunch(Integer shId, String billNumber, String invoiceHeader, String appId, InvoiceService invoiceService, Long recordId, Integer notifyId, Long optUserId) {
        // 发票抬头要随红冲一起提交给第三方，抬头里残留换行会被整条驳回 —— 与开票走同一道清洗
        RedPunchResult result = redPunch(shId, billNumber, InvoiceTextUtils.stripLineBreak(invoiceHeader), appId);
        if (result == null) {
            return;
        }
        if (result.isAccepted()) {
            // 已受理（转红字确认单）：落确认单号，保持「红冲处理中」等回查收敛
            invoiceService.updateRedPunchAccepted(shId, recordId, notifyId, optUserId, result.getReqBillNo());
            return;
        }
        if (result.isSuccess()) {
            invoiceService.updateRedPunchStatus(shId, recordId, true, notifyId, optUserId, null, result.getRedInvoiceNum());
            return;
        }
        // 明确失败（第三方明确拒绝 / 本地前置校验未通过，确定没发起）：
        // 回滚成「已开票」+ 可读原因，秘书处可立即重试；状态离开「红冲处理中」后回查任务会自动出队
        invoiceService.updateRedPunchStatus(shId, recordId, false, notifyId, optUserId, result.getMessage(), null);
    }

    /**
     * 外部调用是否"结果未知"（读超时、建连失败、连接中断）：这类异常**不能**当成对方没执行。
     * 票税通一键红冲实测会在客户端读超时后仍然冲红成功；开票同理（判失败后重开会造成重复开票）。
     */
    static boolean isUnknownResult(Throwable e) {
        Throwable cause = e;
        // 沿因果链查找网络类异常（Hutool 会把 IOException 包一层，直接看最外层类型会漏判）
        while (cause != null) {
            if (cause instanceof java.net.ConnectException
                    || cause instanceof java.net.UnknownHostException
                    || cause instanceof java.net.NoRouteToHostException
                    || cause instanceof java.io.InterruptedIOException) {
                return true;
            }
            cause = cause.getCause();
        }
        // 兜底：少数封装只留下英文描述
        String msg = e == null ? null : e.getMessage();
        if (msg == null) {
            return false;
        }
        String lower = msg.toLowerCase();
        return lower.contains("timed out") || lower.contains("time out") || lower.contains("timeout")
                || lower.contains("connection reset") || lower.contains("connection refused");
    }

    /**
     * 用户可见的失败原因：我们自己的业务异常（BizException/ValidateException）文案已是中文可读，直接用；
     * 其它（网络、解析、第三方英文异常）统一给固定文案，避免"read time out"这类原文出现在前端。
     * 技术细节仍会打进日志，排查不受影响。
     */
    static String friendlyFailReason(Throwable e) {
        if (e instanceof ValidateException) {
            String message = e.getMessage();
            if (message != null && message.matches(".*[\\u4e00-\\u9fa5].*")) {
                return message;
            }
        }
        if (isUnknownResult(e)) {
            return "网络超时，请稍后重试或联系客服";
        }
        return "票税通处理异常，请稍后重试或联系客服";
    }

    /**
     * 从第三方平台同步开票状态及信息
     *
     * @return null 表示"第三方暂未返回可判定的票况"，上层保持原状态（不得据此置失败）
     */
    InvoiceConfirmResult syncInvoiceData(Integer shId, String billNumber);

    void checkLoginStatus(XhyEleInvoiceInfo eleInvoiceInfo, String appId);

    /**
     * 查询开票账号的授权（登录）态：自动开票失败登记重试任务时，用它取证"是不是账号未授权"，
     * 避免只靠第三方文案猜测失败类型。
     * <p>
     * **默认返回 UNKNOWN**（不实现探测的第三方按未知处理，由重试策略慢速兜底），
     * 实现方不得抛异常——探不到就是 UNKNOWN。
     *
     * @param shId 协会id
     * @return 授权态（已授权 / 需重新登录 / 需人脸 / 未知）
     */
    default LoginAuthState checkLoginAuthState(Integer shId) {
        return LoginAuthState.UNKNOWN;
    }
}
