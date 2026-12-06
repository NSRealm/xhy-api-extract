package com.shy.db.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.db.asign.AiQianClient;
import com.shy.db.asign.AiQianException;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import com.shy.db.dao.XhyOfficialDocumentTemplateMapper;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.service.DocumentSealManageService;
import com.shy.db.service.support.AsignSealQuerySupport;
import com.shy.db.service.support.DocumentPermissionSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AsignSealListVo;
import com.shy.db.vo.AsignSealVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 印章管理实现。
 * <p>
 * 链路（二期 §4.1（二））：校验图片 → {@code /file/getUploadUrl} → PUT → {@code /file/info/{fileId}}
 * → {@code /company/seal/create}。
 * <p>
 * 建章时传的 {@code personId} 就是建章人，爱签会把他直接登记为该章用印员，**不需要再调
 * {@code /company/seal/editLender} 加用印员**（重复加会回 100501「印章使用员 xxx 已添加」）。
 */
@Service
public class DocumentSealManageServiceImpl implements DocumentSealManageService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentSealManageServiceImpl.class);
    private static final String PATH_FILE_UPLOAD_URL = "/file/getUploadUrl";
    private static final String PATH_FILE_INFO = "/file/info/";
    private static final String PATH_SEAL_CREATE = "/company/seal/create";
    private static final String PATH_SEAL_DELETE = "/company/seal/delete";
    /**
     * 印章图片规格：png / 200×200 / ≤1MB（爱签制章要求）
     */
    private static final String IMAGE_EXTENSION = "png";
    private static final int SEAL_IMAGE_SIZE = 200;
    private static final long MAX_IMAGE_BYTES = 1024L * 1024L;
    private static final int MAX_SEAL_NAME_LENGTH = 50;
    /**
     * PNG 文件头：后缀与内容对不上时直接拒，别把一张改名的 jpg 送去制章
     */
    private static final byte[] PNG_MAGIC = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
    @Resource
    private AiQianClient aiQianClient;
    @Resource
    private DocumentAsignAuthService documentAsignAuthService;
    @Resource
    private AsignSealQuerySupport asignSealQuerySupport;
    @Resource
    private DocumentPermissionSupport documentPermissionSupport;
    @Resource
    private XhyOfficialDocumentTemplateMapper templateMapper;

    @Override
    public AsignSealListVo getSealList(Integer shId, Long userId) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        AsignSealListVo vo = new AsignSealListVo();
        vo.setSyncError(false);
        // 未启用/未认证/爱签不可用都直接给可读文案，不展示可能过期的本地副本（R8）
        List<AsignSealVo> list = asignSealQuerySupport.getSealListOrThrow(shId);
        vo.setList(list);
        return vo;
    }

    @Override
    public String saveSealUpload(Integer shId, Long userId, String sealName, MultipartFile file) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        AssertUtils.error(file == null || file.isEmpty(), "请选择印章图片");
        String name = StringUtils.trimToEmpty(sealName);
        AssertUtils.error(StringUtils.isBlank(name), "印章名称不能为空");
        AssertUtils.error(name.length() > MAX_SEAL_NAME_LENGTH, "名称需 1~50 字");
        AssertUtils.error(file.getSize() > MAX_IMAGE_BYTES, "印章图片不能超过 1MB");
        byte[] imageBytes = readBytes(file);
        validatePng(imageBytes, name);
        String companyId = documentAsignAuthService.getAsignCompanyId(shId);
        String personId = documentAsignAuthService.getAsignPersonId(shId);
        AssertUtils.error(StringUtils.isBlank(companyId) || StringUtils.isBlank(personId), "尚未完成企业认证，请先认证");
        // ① 传文件（先取上传地址，再 PUT，最后确认 isUpload=1，缺一步都可能拿到半截文件）
        String sealFileId = uploadSealImage(shId, userId, imageBytes, name);
        // ② 建章：personId 即建章人，爱签会顺带把它登记为用印员，无需再调 editLender 授权
        String sealId = createSeal(companyId, personId, name, sealFileId);
        log.info("印章上传完成 shId={} sealId={} operator={}", shId, sealId, userId);
        return sealId;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void removeSeal(Integer shId, Long userId, String asignSealId) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        String sealId = StringUtils.trimToEmpty(asignSealId);
        AssertUtils.error(StringUtils.isBlank(sealId), "印章不存在");
        // 被模板引用时不许删：删掉就是"模板指向一枚不存在的章"，盖章全失败（R11 的入口侧预防）
        int usedCount = countTemplateUsing(shId, sealId);
        AssertUtils.error(usedCount > 0, "该印章已被 " + usedCount + " 个发文模板使用，请先在模板里更换印章");
        String companyId = documentAsignAuthService.getAsignCompanyId(shId);
        AssertUtils.error(StringUtils.isBlank(companyId), "尚未完成企业认证，请先认证");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("companyId", companyId);
        body.put("sealId", sealId);
        try {
            aiQianClient.post(PATH_SEAL_DELETE, body);
        } catch (AiQianException e) {
            throw new AiQianException(e.getCode(), "爱签侧删除失败：" + e.getMessage());
        }
    }

    // ──────────────── 内部：图片校验与上传 ────────────────
    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            log.error("读取印章图片失败", e);
            throw new AiQianException(null, "印章图片读取失败，请重试");
        }
    }

    /**
     * 格式 + 尺寸双重校验：只看后缀会让 100×100 的图过到爱签再失败，报错还看不懂
     */
    private void validatePng(byte[] imageBytes, String sealName) {
        AssertUtils.error(!hasPngMagic(imageBytes), "印章图片必须是 png 格式");
        BufferedImage image;
        try {
            image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        } catch (Exception e) {
            log.warn("印章图片解析失败 sealName={}", sealName, e);
            throw new AiQianException(null, "印章图片必须是 png 格式");
        }
        AssertUtils.error(image == null, "印章图片必须是 png 格式");
        // 断言放在 try 之外：否则「需为 200×200」的文案会被下面的兜底 catch 改成「必须是 png」
        AssertUtils.error(image.getWidth() != SEAL_IMAGE_SIZE || image.getHeight() != SEAL_IMAGE_SIZE, "印章图片需为 200×200 像素");
    }

    private boolean hasPngMagic(byte[] bytes) {
        if (bytes == null || bytes.length < PNG_MAGIC.length) {
            return false;
        }
        for (int i = 0; i < PNG_MAGIC.length; i++) {
            if (bytes[i] != PNG_MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 传文件三步：取地址 → PUT → 查 isUpload=1
     */
    private String uploadSealImage(Integer shId, Long userId, byte[] imageBytes, String sealName) {
        String fileName = sealName + "." + IMAGE_EXTENSION;
        Map<String, Object> body = new LinkedHashMap<>();
        // ⚠️ 同 /file/getUploadUrl 的硬口径：参数名是小写 filename，传 fileName 会回 100501「文件名为空」
        body.put("filename", fileName);
        body.put("extension", IMAGE_EXTENSION);
        body.put("filesize", imageBytes.length);
        // contentMd5 = Base64(MD5(bytes))：爱签用它做完整性校验，算错会直接拒
        body.put("contentMd5", base64Md5(imageBytes));
        JSONObject data = aiQianClient.post(PATH_FILE_UPLOAD_URL, body);
        String fileId = data.getString("fileId");
        String uploadUrl = data.getString("uploadUrl");
        AssertUtils.error(StringUtils.isBlank(fileId) || StringUtils.isBlank(uploadUrl), "印章图片上传失败，请重试");
        aiQianClient.putFile(uploadUrl, imageBytes);
        // 上传是异步确认的，必须查 fileInfo 的 isUpload=1，否则拿到的 fileId 建章会失败
        JSONObject info = aiQianClient.get(PATH_FILE_INFO + fileId, null);
        AssertUtils.error(info.getInteger("isUpload") == null || info.getInteger("isUpload") != 1, "印章图片上传失败，请重试");
        log.debug("印章图片上传完成 shId={} operator={} fileId={}", shId, userId, fileId);
        return fileId;
    }

    private String createSeal(String companyId, String personId, String sealName, String sealFileId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("companyId", companyId);
        // personId = 经办人：建章人与用印权授予对象都必须是这个真人
        body.put("personId", personId);
        body.put("sealName", sealName);
        body.put("sealFileId", sealFileId);
        body.put("sealType", "normal");
        JSONObject data = aiQianClient.post(PATH_SEAL_CREATE, body);
        String sealId = data.getString("sealId");
        AssertUtils.error(StringUtils.isBlank(sealId), "印章制作失败，请更换图片重试");
        return sealId;
    }

    /**
     * 数模板引用：每协会模板个位数，走 idx_sh_deleted 回表足够
     */
    private int countTemplateUsing(Integer shId, String sealId) {
        ZPExample example = new ZPExample(XhyOfficialDocumentTemplate.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("asignSealId", sealId);
        return templateMapper.selectCountByExample(example);
    }

    private String base64Md5(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            return Base64.getEncoder().encodeToString(digest.digest(bytes));
        } catch (Exception e) {
            log.error("计算图片 MD5 失败", e);
            throw new AiQianException(null, "印章图片处理失败，请重试");
        }
    }
}
