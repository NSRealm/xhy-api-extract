package com.shy.server;

import com.shy.common.dto.CertAutoGenerateImgDto;
import com.shy.common.dto.MemberCertImgDto;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CertDetail;
import com.shy.db.entity.XhyCertAutoGenRecord;
import com.shy.db.entity.ZpCertPage;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.CertAutoGenTaskSourceEnum;
import com.shy.db.service.CertService;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 证书调用接口
 * @createTime 2024年08月30日 15:01:00
 */
@RestController
@RequestMapping("/server/cert")
public class CertServer {

    @Autowired
    private CertService certService;
    @Autowired
    private RedisUtil redisUtil;

    @PostMapping("saveImg")
    public Object saveImg(@RequestBody @Validated MemberCertImgDto dto) {
        certService.saveAutoCertImg(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("certImgTaskComplete")
    public Object certImgTaskComplete(@RequestParam Integer certId,@RequestParam Integer recordId) {
        certService.certImgTaskComplete(certId, recordId);
        return ResponseUtil.ok();
    }

    /**
     * 证书截图页读取会员证书详情。
     *
     * <p>截图页由内网无头浏览器打开，没有用户登录态；租户由调度任务显式传入 shId，
     * 服务层按 id + sh_id 查询，避免只凭 memberCertId 读取其它协会的数据。</p>
     */
    @GetMapping("certDetail")
    public Object certDetail(@RequestParam Long memberCertId, @RequestParam Integer shId) {
        CertDetail certDetail = certService.getCertDetail(memberCertId, shId, -1L, false);
        return ResponseUtil.ok(certDetail);
    }

    /**
     * 证书截图页生成会员证书二维码；租户校验同上。
     */
    @GetMapping("genCertQrCode")
    public Object genCertQrCode(@RequestParam Long memberCertId, @RequestParam Integer shId) {
        return ResponseUtil.ok(certService.genCertQrCode(memberCertId, shId));
    }

    /**
     * 证书截图页按证书等级取模板页；租户校验同上。
     */
    @GetMapping("getCertLevelPages")
    public Object getCertLevelPages(@RequestParam Integer certId, @RequestParam Integer shId, String levelName) {
        List<ZpCertPage> certLevelPage = certService.getCertLevelPage(shId, certId, levelName);
        return ResponseUtil.ok(certLevelPage);
    }

    /**
     * Node 拉取生图任务。
     *
     * @param taskSource 0人工/即时（默认） 1会员证同步；锁与查询按来源隔离
     */
    @GetMapping("pullCertImgTask")
    public Object pullCertImgTask(@RequestParam(required = false, defaultValue = "0") Integer taskSource) {
        int source = CertAutoGenTaskSourceEnum.normalize(taskSource);
        RLock lock = redisUtil.getLock("PULL_CERT_IMG_TASK:" + source);
        try {
            lock.lock();
            XhyCertAutoGenRecord certGenRecord = certService.getCertGenTodoRecord(source);
            if (certGenRecord == null) {
                return ResponseUtil.ok();
            }
            //过滤已有证书图片的数据
            List<ZpMemberCert> memberCertList = certService.getMemberCertByIds(certGenRecord.getMcIds(), certGenRecord.getShId());
            List<String> mcIds = memberCertList.stream().filter(e -> StringUtils.isBlank(e.getCertImg())).map(e -> e.getId().toString())
                    .collect(Collectors.toList());

            //修改状态为进行中
            certGenRecord.setProceedStatus(1);
            certService.updateCertGenRecord(certGenRecord);

            //返回数据给node服务器
            CertAutoGenerateImgDto generateImgDto = CertAutoGenerateImgDto.builder()
                    .shId(certGenRecord.getShId())
                    .certId(certGenRecord.getCertId())
                    .memberCertIds(mcIds)
                    .recordId(certGenRecord.getId())
                    .taskSource(source)
                    .build();
            return ResponseUtil.ok(generateImgDto);
        }finally {
            lock.unlock();
        }
    }
}
