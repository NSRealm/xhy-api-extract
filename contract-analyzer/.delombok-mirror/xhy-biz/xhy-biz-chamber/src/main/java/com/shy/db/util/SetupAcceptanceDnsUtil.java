package com.shy.db.util;

import org.apache.commons.lang3.StringUtils;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;

public final class SetupAcceptanceDnsUtil {

    private SetupAcceptanceDnsUtil() {
    }

    public static List<String> lookupNsRecords(String domain) {
        if (StringUtils.isBlank(domain)) {
            return Collections.emptyList();
        }
        String host = domain.trim().toLowerCase(Locale.ROOT)
                .replaceFirst("^https?://", "")
                .replaceAll("/.*$", "")
                .replaceAll(":.*$", "");
        if (host.startsWith("www.")) {
            host = host.substring(4);
        }
        try {
            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
            DirContext dirContext = new InitialDirContext(env);
            Attributes attrs = dirContext.getAttributes(host, new String[]{"NS"});
            Attribute nsAttr = attrs.get("NS");
            if (nsAttr == null) {
                return Collections.emptyList();
            }
            List<String> nsList = new ArrayList<>();
            for (int i = 0; i < nsAttr.size(); i++) {
                Object val = nsAttr.get(i);
                if (val != null) {
                    nsList.add(val.toString().toLowerCase(Locale.ROOT));
                }
            }
            return nsList;
        } catch (NamingException e) {
            return Collections.emptyList();
        }
    }

    public static String inferDnsPlatform(List<String> nsRecords) {
        if (nsRecords == null || nsRecords.isEmpty()) {
            return null;
        }
        String joined = String.join(",", nsRecords).toLowerCase(Locale.ROOT);
        if (joined.contains("hichina") || joined.contains("alidns") || joined.contains("alibabacloud")) {
            return "阿里云";
        }
        if (joined.contains("dnspod") || joined.contains("tencent") || joined.contains("qq.com")) {
            return "腾讯云";
        }
        if (joined.contains("cloudflare")) {
            return "Cloudflare";
        }
        if (joined.contains("west.cn") || joined.contains("west263")) {
            return "西部数码";
        }
        if (joined.contains("godaddy")) {
            return "GoDaddy";
        }
        return "其他(" + nsRecords.get(0) + ")";
    }

    public static boolean platformMatches(String domainSource, String dnsPlatform) {
        if (StringUtils.isBlank(domainSource) || StringUtils.isBlank(dnsPlatform)) {
            return false;
        }
        String source = domainSource.toLowerCase(Locale.ROOT);
        String platform = dnsPlatform.toLowerCase(Locale.ROOT);
        if (source.contains("阿里") && platform.contains("阿里")) {
            return true;
        }
        if (source.contains("腾讯") && platform.contains("腾讯")) {
            return true;
        }
        if (source.contains("cloudflare") && platform.contains("cloudflare")) {
            return true;
        }
        return source.equals(platform) || platform.startsWith(source) || source.startsWith(platform);
    }
}
