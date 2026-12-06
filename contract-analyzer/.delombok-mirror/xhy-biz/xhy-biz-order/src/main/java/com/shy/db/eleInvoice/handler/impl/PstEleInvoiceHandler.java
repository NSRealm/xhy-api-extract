package com.shy.db.eleInvoice.handler.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ZxingUtil;
import com.shy.db.eleInvoice.annotation.EleInvoiceType;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.FavouredPolicyItem;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.eleInvoice.dto.ItemNoTree;
import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.dto.pst.DeviceData;
import com.shy.db.eleInvoice.dto.pst.InvoiceListDto;
import com.shy.db.eleInvoice.dto.pst.RedPunchResult;
import com.shy.db.eleInvoice.dto.pst.TaxDiscCodeEnum;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.eleInvoice.util.PstEleInvoiceUtil;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.EleInvoiceService;
import com.shy.db.spi.user.UserPoolSpi;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lxl
 * @description 票税通自动开票处理器
 * @createTime 2024年09月09日 11:11:00
 */
@Component
@EleInvoiceType(EleInvoiceType.EleInvoiceTypeEnum.PST)
public class PstEleInvoiceHandler implements EleInvoiceHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PstEleInvoiceHandler.class);
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private UserPoolSpi userPoolSpi;

    @Override
    public String getRedirectUrl(Integer shId) {
        XhyEleInvoiceInfo eleInvoice = getEffectiveToken(shId);
        StringJoiner sj = new StringJoiner("&");
        sj.add("token=" + eleInvoice.getAccessToken());
        sj.add("refreshToken=" + eleInvoice.getRefreshToken());
        sj.add("tenantId=" + eleInvoice.getTenantId());
        sj.add("taxNo=" + eleInvoice.getTaxNo());
        sj.add("taxName=" + eleInvoice.getTaxName());
        return PstEleInvoiceUtil.REDIRECT_URL.concat(sj.toString());
    }

    /**
     * 开票刷新 token 用的 Redisson 单飞锁 key 前缀（按 sh_id 隔离）。
     */
    private static final String INVOICE_TOKEN_REFRESH_LOCK = "invoice:token:refresh:";
    /**
     * 票税通开票状态：0 未开（文档《3.发票开具》：0 未开 / 1 已开 / 2 开具失败 / 3 开具中 / 4 开具异常 / 5 填开失败）
     */
    private static final Integer INVOICE_MAKE_STATUS_NOT_ISSUED = 0;
    /**
     * 票税通开票状态：3 开具中（已提交、第三方仍在处理，不要重复提交开具）
     */
    private static final Integer INVOICE_MAKE_STATUS_ISSUING = 3;

    private XhyEleInvoiceInfo getEffectiveToken(Integer shId) {
        XhyEleInvoiceInfo eleInvoice = getInvoiceData(shId);
        Date expireIn = eleInvoice.getExpireIn();
        // token 仍有效：最常见路径，直接返回，不碰锁
        if (expireIn != null && expireIn.after(new Date())) {
            return eleInvoice;
        }
        // token 已过期：用 Redisson 单飞锁，同一 sh_id 只允许一个线程真正刷新，其余等待后复用最新 token
        RLock lock = redisUtil.getLock(INVOICE_TOKEN_REFRESH_LOCK + shId);
        boolean locked = false;
        try {
            // 等锁最多 5 秒；拿不到说明他人正在刷新
            locked = lock.tryLock(5, TimeUnit.SECONDS);
            // 无论是否持锁，都重读一次最新配置（他人可能已刷新成功写库）
            eleInvoice = getInvoiceData(shId);
            expireIn = eleInvoice.getExpireIn();
            if (expireIn != null && expireIn.after(new Date())) {
                return eleInvoice;
            }
            // token 仍过期：刷新（持锁者刷新；未持锁者作为兜底，避免用过期 token 导致开票失败）
            PstEleInvoiceUtil.getTokenInfo(eleInvoice);
            //如果token有效期变动，需要更新数据库
            if (expireIn == null || !expireIn.equals(eleInvoice.getExpireIn())) {
                eleInvoiceService.updateById(eleInvoice);
            }
        } catch (Exception e) {
            // 刷新/锁异常不阻断下游开票，记录日志后按当前配置返回
            log.warn("刷新发票 token 单飞异常，shId={}", shId, e);
        } finally {
            if (locked) {
                lock.unlock();
            }
        }
        return eleInvoice;
    }

    @Override
    public List<AppIdVo> getAppIdList(Integer shId, Boolean refresh, Long userId) {
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        //如果不刷新开票设备，直接返回数据库数据
        if (!refresh && CollUtil.isNotEmpty(invoiceData.getClerk())) {
            return resortAppId(invoiceData.getClerk(), userId);
        }
        //如果刷新开票设备，请求票税通数据
        List<AppIdVo> list = new ArrayList<>();
        //拼接请求参数
        List<DeviceData> deviceDataList = PstEleInvoiceUtil.getDeviceData(invoiceData, null);
        if (deviceDataList != null && !deviceDataList.isEmpty()) {
            for (DeviceData deviceData : deviceDataList) {
                AppIdVo appIdVo = new AppIdVo();
                String appid = deviceData.getAppid();
                String alias = deviceData.getAlias();
                String plx = deviceData.getPlx();
                String description = TaxDiscCodeEnum.getDescriptionByType(plx);
                alias = description == null ? alias : alias.concat("(").concat(description).concat(")");
                appIdVo.setJAppId(appid);
                appIdVo.setJAlias(alias);
                appIdVo.setPlx(plx);
                // 设备携带办税人姓名（开票人），供开票组装时按所选设备推导 maker
                appIdVo.setBsryxm(deviceData.getBsryxm());
                list.add(appIdVo);
            }
        }
        invoiceData.setClerk(list);
        eleInvoiceService.updateById(invoiceData);
        return resortAppId(list, userId);
    }

    private List<AppIdVo> resortAppId(List<AppIdVo> clerk, Long userId) {
        // 用户信息经 UserPoolSpi 获取（actor 域实现），避免开票核心反向依赖 actor 服务
        UserBo user = userPoolSpi.getById(userId);
        if (user == null) {
            return clerk;
        }
        LinkedList<AppIdVo> result = new LinkedList<>();
        for (AppIdVo appIdVo : clerk) {
            if (appIdVo.getJAlias().startsWith(user.getUsername())) {
                result.addFirst(appIdVo);
            } else {
                result.add(appIdVo);
            }
        }
        return result;
    }

    @Override
    public Object getProductCodeTree(Integer shId) {
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        if (redisUtil.hasKey(Constants.INVOICE_PRODUCT_TREE)) {
            return redisUtil.get(Constants.INVOICE_PRODUCT_TREE);
        }
        List<ItemNoTree> productCodeTree = PstEleInvoiceUtil.getProductCodeTree(invoiceData);
        redisUtil.set(Constants.INVOICE_PRODUCT_TREE, productCodeTree, -1);
        return productCodeTree;
    }

    @Override
    public String preview(Integer shId, String billNumber) {
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        // 待开记录按订单号精确匹配（模糊查询可能命中"包含关系"的其他单，原来会预览到别的订单）
        InvoiceListDto invoicePreList = PstEleInvoiceUtil.getInvoicePreOne(invoiceData, billNumber);
        if (invoicePreList == null || StringUtils.isBlank(invoicePreList.getSerialNo())) {
            // 第三方还没落待开：轮询期间的正常状态，返回空由上层下一轮再试（原来抛异常会被任务判成"开票失败"）
            log.info("票税通暂无待开记录，暂无法预览 billNumber={}", billNumber);
            return null;
        }
        byte[] image = PstEleInvoiceUtil.getInvoicePreImage(invoiceData, invoicePreList.getSerialNo());
        if (image == null) {
            log.info("票税通预览图暂不可用 billNumber={} serialNo={}", billNumber, invoicePreList.getSerialNo());
            return null;
        }
        return cosClientUtils.uploadFile(image, shId, CosFilePathEnum.INVOICE, FileSuffixEnum.PNG);
    }

    @Override
    public void commitData(Integer shId, ArInvoicePreReceiveDto arInvoice) {
        // 票面单行文本里的换行会被税局接口整张驳回且页面上看不出来，提交前统一清洗；备注保留换行
        arInvoice.stripLineBreaks();
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        arInvoice.getArInvoiceDetails().forEach(e -> {
            if (BigDecimal.ONE.compareTo(e.getTaxRate()) < 1) {
                //1 <= 输入的税率 此时，将税率除以100
                e.setTaxRate(e.getTaxRate().divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN));
            }
        });
        try {
            //如果之前有提交过，需要删除待开数据，否则会报错
            PstEleInvoiceUtil.deleteInvoicePreData(invoiceData, arInvoice.getBillNumber());
        } catch (Exception e) {
            // 删除失败不阻断提交（第三方禁止删除"开具中"的待开），但必须留痕：
            // 原来 catch 里什么都不做，重复待开的问题只能在提交阶段以一句接口报错暴露出来
            log.warn("票税通待开数据删除失败，继续提交 billNumber={}", arInvoice.getBillNumber(), e);
        }
        arInvoice.getArInvoiceDetails().forEach(e -> {
            e.setPreferPolicySign(invoiceData.getSpecialInfo().getPreferPolicySign());
            e.setPreferPolicyName(invoiceData.getSpecialInfo().getPreferPolicyName());
        });
        //提交待开
        PstEleInvoiceUtil.commitPreviewData(invoiceData, arInvoice);
    }

    @Override
    public void callBack(Integer shId, String code, String taxNum) {
        throw new ValidateException("暂不支持！");
    }

    /**
     * 确认开票（提交开具）。
     *
     * 步骤口径（2026-10-12「红冲后重新开票」修正）：
     * ① 已有**有效票**（未红冲未作废）→ 绝不重复开具，直接按票况返回；重开成功后也在这里收敛成「已开票」。
     * ② 没有有效票 → 看该订单的**待开记录**：有就提交开具（**首次开票与红冲后重开共用这条路径**）；
     *    没有（本次没提交开票信息、或第三方还没落待开）则返回 null 等下一轮。
     * 原来只判"该订单有没有发票记录"，而红冲单的旧票（红票/被红冲的蓝票）也算记录 → 重开时直接返回「已红冲」，
     * 第 ② 步根本走不到，导致"红冲后重开"永远开不出票。
     *
     * @return null 表示"第三方还在开票中"（已提交但尚未出票，属正常延迟），上层保持「开票中」继续轮询；
     * 返回结果的 invoiceStatus 才是真正的票况（已开票/已红冲/作废/开票失败），调用方不要硬编码成"已完成"。
     */
    @Override
    public InvoiceConfirmResult invoiceConfirm(Integer shId, String billNumber) {
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        List<InvoiceListDto> invoices = PstEleInvoiceUtil.listInvoice(invoiceData, billNumber);
        // 1) 已有有效票（未红冲未作废）：按票况返回，避免对同一订单重复开具。
        //    返回 null 且开票状态为"开具中(3)"时说明上一次提交还在处理，同样直接等下一轮（不重复提交）。
        //    这一步是"防重复开票"的唯一闸门：只要有有效票在，就绝不会走下面的开具。
        InvoiceListDto existing = PstEleInvoiceUtil.pickValidInvoice(invoices);
        if (existing != null) {
            InvoiceConfirmResult decided = getInvoiceConfirmResult(existing);
            if (decided != null || Objects.equals(INVOICE_MAKE_STATUS_ISSUING, existing.getInvoiceMakeStatus())) {
                return decided;
            }
        }
        // 2) 待开记录：有则提交开具（首次开票、红冲后重开都走这里）
        InvoiceListDto invoicePreList = PstEleInvoiceUtil.getInvoicePreOne(invoiceData, billNumber);
        if (invoicePreList == null || StringUtils.isBlank(invoicePreList.getSerialNo())) {
            // 没有待开记录：本次没有提交开票信息，或第三方还没落待开 → 一律按"还在出票中"返回 null 等下一轮。
            // 不能抛异常（轮询任务会判成"开票失败"），也不能拿历史票况当结果——重开时票税通侧的旧红票还在，
            // 拿它判就会把"刚提交的重开"误判成「已红冲」；红冲状态的同步走「同步发票状态」与红冲回查链路。
            log.info("票税通暂无待开记录，等待下一轮 billNumber={}", billNumber);
            return null;
        }
        if (Objects.equals(INVOICE_MAKE_STATUS_ISSUING, invoicePreList.getInvoiceMakeStatus())) {
            log.info("票税通待开记录处于开具中，等待下一轮 billNumber={} serialNo={}", billNumber, invoicePreList.getSerialNo());
            return null;
        }
        // 3) 按待开记录上的设备（appid）取值并校验登录态，票税通要求开具时 appid/plx/sbbh 配套
        DeviceData deviceData = PstEleInvoiceUtil.getDeviceDataByAppId(invoicePreList.getAppid(), invoiceData);
        if (deviceData == null) {
            throw new ValidateException("未找到设备信息！");
        }
        // 4) 提交开具
        PstEleInvoiceUtil.commitInvoice(invoiceData, invoicePreList.getSerialNo(), deviceData);
        // 5) 回查：出票需要几秒~几十秒，**只认有效票**——刚提交完开具时票税通还没落新票，
        //    此时历史红票/作废票仍在，用它们判定会把刚提交的重开误判成「已红冲」「已作废」，
        //    所以查不到有效票就返回 null 交给下一轮，由轮询/再次确认收敛
        InvoiceListDto issued = PstEleInvoiceUtil.pickValidInvoice(PstEleInvoiceUtil.listInvoice(invoiceData, billNumber));
        if (issued == null) {
            log.info("票税通刚提交开具，暂未见有效票，等待下一轮 billNumber={}", billNumber);
            return null;
        }
        return getInvoiceConfirmResult(issued);
    }

    @Override
    public RedPunchResult redPunch(Integer shId, String billNumber, String invoiceHeader, String appId) {
        XhyEleInvoiceInfo eleInvoiceInfo = getEffectiveToken(shId);
        // 红冲需指定开票设备（办税人）：优先使用前端传入的设备，未传时回退默认设备
        String finalAppId = StringUtils.isNotBlank(appId) ? appId : eleInvoiceInfo.appId();
        return PstEleInvoiceUtil.redPunch(eleInvoiceInfo, billNumber, finalAppId);
    }

    @Override
    public XhyEleInvoiceInfo getInvoiceData(Integer shId) {
        XhyEleInvoiceInfo eleInvoice = eleInvoiceService.getByShId(shId);
        if (eleInvoice == null || eleInvoice.getOpenOn() == null || eleInvoice.getOpenOn() == 0) {
            throw new ValidateException("抱歉，您还没有开启自动开票功能，请联系协会易进行开通");
        }
        if (StringUtils.isBlank(eleInvoice.getTenantId()) || StringUtils.isBlank(eleInvoice.getEiUsername()) || StringUtils.isBlank(eleInvoice.getEiPassword()) || StringUtils.isBlank(eleInvoice.getTaxNo())) {
            throw new ValidateException("请先完善自动开票信息！");
        }
        return eleInvoice;
    }

    @Override
    public List<FavouredPolicyItem> getFavouredPolicy(Integer shId) {
        return FavouredPolicyItem.getPstPolicies();
    }

    /**
     * 从第三方平台同步开票状态及信息。
     */
    @Override
    public InvoiceConfirmResult syncInvoiceData(Integer shId, String billNumber) {
        XhyEleInvoiceInfo invoiceData = getEffectiveToken(shId);
        // 同一订单可能有多条（蓝票+红票/作废重开），取权威记录再判票况；查不到返回 null，由调用方保持原状态
        return getInvoiceConfirmResult(PstEleInvoiceUtil.pickAuthoritative(PstEleInvoiceUtil.listInvoice(invoiceData, billNumber)));
    }

    /**
     * 票税通票况 → 本地状态的映射（返回 null 表示"还没出票或无法判定"，调用方不得据此覆盖本地状态）。
     *
     * 判定口径（设计说明书 v1 审核通过）：
     * ① 已红冲：红票(invoiceMakeType=1) 或 红冲标志(invoiceRed=1) 或 被红冲(invoiceStatus=2)。
     *    票税通返回的常常是"带被红冲标记的蓝票"，只看票种会漏判——这正是"票税通后台已冲红、我们同步不到"的根因；
     * ② 作废(invoiceStatus=1)：本地不新增"已作废"状态，仍按已开票落状态，但把原因写清楚（作废票不能再红冲）；
     * ③ 未开(0)/开具中(3)/字段为空：返回 null，由上层保持「开票中」继续轮询（原来会显示成"已开票"）；
     * ④ 开具失败/异常/填开失败(2/4/5)：置「开票失败」并带上平台状态。
     */
    private InvoiceConfirmResult getInvoiceConfirmResult(InvoiceListDto invoiceList) {
        if (invoiceList == null) {
            return null;
        }
        // ① 已红冲（红票 or 被红冲的蓝票）
        if (PstEleInvoiceUtil.isRedPunched(invoiceList)) {
            String redInvoiceNum = StringUtils.trimToNull(invoiceList.getInvoiceNum());
            return new InvoiceConfirmResult(null, redInvoiceNum, InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), null, null);
        }
        // ② 作废票
        if (PstEleInvoiceUtil.isVoided(invoiceList)) {
            return new InvoiceConfirmResult(null, StringUtils.trimToNull(invoiceList.getInvoiceNum()), InvoiceStatusEnum.FINISHED.getInvoiceStatus(), "该发票已被税局作废，无法红冲，请核实后重新开具", null);
        }
        Integer makeStatus = invoiceList.getInvoiceMakeStatus();
        // ③ 尚未出票：未开(0)/开具中(3)/字段缺失都按"进行中"处理，不覆盖本地状态
        if (!PstEleInvoiceUtil.isIssued(invoiceList)) {
            if (makeStatus == null || Objects.equals(INVOICE_MAKE_STATUS_NOT_ISSUED, makeStatus) || Objects.equals(INVOICE_MAKE_STATUS_ISSUING, makeStatus)) {
                log.info("票税通发票尚未开具，保持原状态 billNumber={} invoiceMakeStatus={}", invoiceList.getBillNumber(), makeStatus);
                return null;
            }
            // ④ 开具失败/开具异常/填开失败：平台票况已明确是税局侧失败，属临时问题，
            //    直接给出失败类型，上层登记重试任务时不再去解析"平台开票状态"这段文案
            log.warn("票税通开票失败 billNumber={} invoiceMakeStatus={}", invoiceList.getBillNumber(), makeStatus);
            return new InvoiceConfirmResult(null, null, InvoiceStatusEnum.FAIL.getInvoiceStatus(), "票税通开票失败（平台开票状态：" + makeStatus + "）", InvoiceRetryFailTypeEnum.TRANSIENT);
        }
        // ⑤ 正常已开票：生成收票二维码
        byte[] bytes = ZxingUtil.encode(invoiceList.getEwmUrl(), 260, 300, "收票二维码\n请使用手机浏览器、微信、支付宝扫码查看下载");
        String invoiceImage = cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
        return new InvoiceConfirmResult(invoiceImage, StringUtils.trimToNull(invoiceList.getInvoiceNum()), InvoiceStatusEnum.FINISHED.getInvoiceStatus(), null, null);
    }

    @Override
    public void checkLoginStatus(XhyEleInvoiceInfo eleInvoiceInfo, String appId) {
        PstEleInvoiceUtil.getDeviceDataByAppId(appId, eleInvoiceInfo);
    }

    /**
     * 查询开票账号授权态（供自动开票失败分类取证）。
     * 票税通按办税人设备返回登录态；探不到（接口异常/无设备）返回 UNKNOWN，由调用方走慢速兜底。
     */
    @Override
    public LoginAuthState checkLoginAuthState(Integer shId) {
        return PstEleInvoiceUtil.getLoginAuthState(getEffectiveToken(shId));
    }
}
