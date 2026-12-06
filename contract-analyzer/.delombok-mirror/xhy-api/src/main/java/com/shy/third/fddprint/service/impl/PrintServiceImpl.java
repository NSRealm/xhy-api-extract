package com.shy.third.fddprint.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.json.JSONUtil;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.db.entity.XhyFddPrinter;
import com.shy.db.service.XhyFddPrinterService;
import com.shy.third.fddprint.dto.*;
import com.shy.third.fddprint.enums.FddRequestEnum;
import com.shy.third.fddprint.service.PrintService;
import com.shy.third.fddprint.service.RequestService;
import com.shy.third.fddprint.util.GZipUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PrintServiceImpl implements PrintService {

    @Resource
    private RequestService requestService;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private XhyFddPrinterService fddPrinterService;

    /**
     * printerId及对应的shareCode
     */
    private static final Map<Integer, String> PRINTER_ID_CACHE = new HashMap<>();

    private static final String FDD_SHARE_CODE = "FDD_SHARE_CODE:";

    @Override
    public void print(Integer shId, String data) {
        String printerId = getPrinterId(shId);
        Object code = redisUtil.get(FDD_SHARE_CODE + shId);
        String shareCode = code == null ? "" : code.toString();
        PrintReq req = new PrintReq(printerId, shareCode);
        List<PrintDataDto> printDataDtos = new ArrayList<>();
        PrintDataDto dataDto = new PrintDataDto();
        dataDto.setWaybillPrinterData(data);
        dataDto.setTemplateId("231");
        printDataDtos.add(dataDto);
        req.setPrintData(printDataDtos);
        String bizData = JSONUtil.toJsonStr(req);
        requestService.sendHttpRequest(shId, FddRequestEnum.PRINT.getApi(), bizData);
    }

    @Override
    public void printImage(Integer shId, String imgPath) throws IOException {
        String printerId = getPrinterId(shId);
        Object code = redisUtil.get(FDD_SHARE_CODE + shId);
        String shareCode = code == null ? "" : code.toString();
        PrintReq req = new PrintReq(printerId, shareCode);
        List<PrintDataDto> printDataDtos = new ArrayList<>();
        PrintDataDto dataDto = new PrintDataDto();
        String image = getImage(imgPath);
        dataDto.setWaybillPrinterData(image);
        dataDto.setPrintType(PrintType.IMAGE);
        printDataDtos.add(dataDto);
        req.setPrintData(printDataDtos);
        String bizData = JSONUtil.toJsonStr(req);
        requestService.sendHttpRequest(shId, FddRequestEnum.PRINT.getApi(), bizData);
    }

    @Override
    public String bindPrinter(Integer shId, String captcha) {
        String printerId = getPrinterId(shId);
        BindReq bindReq = new BindReq(printerId, captcha);
        String bizData = JSONUtil.toJsonStr(bindReq);
        String shareCode = requestService.sendHttpRequest(shId, FddRequestEnum.BIND.getApi(), bizData);
        redisUtil.set(FDD_SHARE_CODE + shId, shareCode);
        return shareCode;
    }

    @Override
    public String getCaptcha(Integer shId) {
        String printerId = getPrinterId(shId);
        CaptchaReq captchaReq = new CaptchaReq(printerId);
        String bizData = JSONUtil.toJsonStr(captchaReq);
        return requestService.sendHttpRequest(shId, FddRequestEnum.CAPTCHA.getApi(), bizData);
    }

    private String getPrinterId(Integer shId) {
        String printerId = PRINTER_ID_CACHE.get(shId);
        if (StringUtils.isBlank(printerId)) {
            XhyFddPrinter fddPrinter = fddPrinterService.getByShId(shId, true);
            if (fddPrinter == null) {
                throw new ValidateException("抱歉，您还未开通打印服务，请联系协会易进行开通");
            }
            printerId = fddPrinter.getPrinterId();
            PRINTER_ID_CACHE.put(shId, printerId);
        }
        return printerId;
    }

    @Override
    public Boolean hasBind(Integer shId) {
        String shareCode = redisUtil.get(FDD_SHARE_CODE + shId).toString();
        return StringUtils.isNotBlank(shareCode);
    }

    public String getImage(String imgPath) throws IOException {
        byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(imgPath);
        ByteArrayInputStream is = new ByteArrayInputStream(fileBytes);
        BufferedImage bi = ImageIO.read(is);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(bi, "jpg", os);
        byte[] bytes = os.toByteArray();
        IoUtil.close(is);
        IoUtil.close(os);
        return GZipUtil.gZip(bytes);
    }
}
