package com.info.proofread;

/**
 * 审校厂商。页面和任务表只认 {@link ProofreadVendorResult}，不认厂商字段。
 */
public interface ArticleProofreader {

    boolean ready();

    ProofreadVendorResult submitSync(String html, String bid);

    String submitAsync(String html, String bid, String callbackUrl);

    ProofreadVendorResult fetchResult(String jobId);

    String callbackUrl();
}
