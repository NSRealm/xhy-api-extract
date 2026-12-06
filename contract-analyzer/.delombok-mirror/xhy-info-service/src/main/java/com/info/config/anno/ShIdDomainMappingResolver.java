package com.info.config.anno;

import cn.hutool.core.exceptions.ValidateException;
import com.info.dao.XhyWebDomainSiteDao;
import com.info.entity.bo.XhyWebDomainSiteBo;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.annotation.RequestParamMethodArgumentResolver;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/2
 */
public class ShIdDomainMappingResolver extends RequestParamMethodArgumentResolver {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final RedisUtil redisUtil;
    private final XhyWebDomainSiteDao domainSiteDao;
    private final List<String> whiteDomain = new ArrayList<>();

    public ShIdDomainMappingResolver(boolean useDefaultResolution, RedisUtil redisUtil, XhyWebDomainSiteDao domainSiteDao) {
        super(useDefaultResolution);
        this.redisUtil = redisUtil;
        this.domainSiteDao = domainSiteDao;
        whiteDomain.add("pcweb.zhipingtech.net");
        whiteDomain.add("pcweb.xiehuiyi.com");
        whiteDomain.add("xhyweb.zhipingtech.net");
        whiteDomain.add("tencent.xiehuiyi.com");
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(DomainMapping.class) && (parameter.getParameterType().equals(Integer.class)
                || parameter.getParameterType().equals(XhyWebDomainSiteBo.class));
    }

    @Override
    protected Object resolveName(String name, MethodParameter parameter, NativeWebRequest webRequest) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new BizException("非法访问！");
        }
        boolean needShId = parameter.getParameterType().equals(Integer.class);

        String siteIdStr = request.getParameter("siteId");

//        logger.info("请求uri:{},shId:{}", request.getRequestURI(), shId);
        //dev开发跳过域名映射
        if (!Constants.isProd()) {
            return getPreviewResult(request, needShId, siteIdStr);
        }
        //本地调试域名
        String origin = request.getHeader("Z-LOCAL-DOMAIN");
        if (StringUtils.isBlank(origin)) {
            //获取请求来源
            origin = request.getHeader("Origin");
            if (StringUtils.isBlank(origin)) {
                origin = request.getHeader("Referer");
            }
        }

        if (StringUtils.isBlank(origin)) {
            throw new BizException("请求异常！");
        }
        //判断是否是官网预览请求
        String finalOrigin = origin;
        String ac = whiteDomain.stream().filter(finalOrigin::contains).findFirst().orElse(null);

        //预览请求可直接使用shId
        if (ac != null) {
            return getPreviewResult(request, needShId, siteIdStr);
        }

        String domain = origin.startsWith("http") ? origin.split("//")[1] : origin;
        if (domain.contains("/")) {
            domain = domain.substring(0, domain.indexOf("/"));
        }

        //获取映射shId
        String keyPrefix = needShId ? Constants.WEB_DOMAIN_MAPPING : Constants.WEB_DOMAIN_MAPPING_SETTING;
        // 读取缓存用原始域名；下面去前缀兜底会改写 domain，写入时必须保留原域名，否则 www. 请求永远命中不到缓存
        String originDomain = domain;
        Object shIdObj = redisUtil.get(keyPrefix + originDomain);
        if (shIdObj == null) {
            XhyWebDomainSiteBo setting = domainSiteDao.getByDomain(originDomain);
            //如果通过站点没找到，去除3级域名再查一次
            if (setting == null) {
                domain = originDomain.substring(originDomain.indexOf(".") + 1);
                setting = domainSiteDao.getByDomain(domain);
            }
            Integer shId = setting == null ? null : setting.getShId();
            if (shId == null) {
                throw new BizException("未找到协会信息！");
            }
            // 原始域名与归一化域名都写缓存，两种访问方式都能命中，避免重复查询
            Object cacheValue = needShId ? setting.getShId() : setting;
            redisUtil.set(keyPrefix + originDomain, cacheValue, 60 * 30);
            redisUtil.set(keyPrefix + domain, cacheValue, 60 * 30);

            return cacheValue;
        }
        return shIdObj;
    }

    /**
     * 当前请求为预览请求时，直接使用路径上的shId或者site获取站点信息
     * @return 站点信息
     */
    private Object getPreviewResult(HttpServletRequest request, boolean needShId, String siteIdStr) {
        if (StringUtils.isBlank(siteIdStr)) {
            String shIdStr = request.getParameter("xhId");
            if (StringUtils.isBlank(shIdStr)) {
                throw new BizException("参数错误！");
            }
            XhyWebDomainSiteBo domainSite = domainSiteDao.getMainSiteByShId(Integer.parseInt(shIdStr));
            AssertUtils.error(domainSite == null, "未找到站点信息");
            if (!needShId) {
                return domainSite;
            }
            return domainSite.getShId();
        }
        Integer siteId = Integer.valueOf(siteIdStr);
        XhyWebDomainSiteBo domainSite = domainSiteDao.findById(siteId);
        AssertUtils.error(domainSite == null, "未找到站点信息");

        if (!needShId) {
            return domainSite;
        }
        return domainSite.getShId();
    }

}
