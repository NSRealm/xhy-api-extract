package com.shy.qr.dto;

/**
 * 二维码票创建请求：把旧 console、旧 MMS、v2 的差异显式化，避免 create 里堆 boolean 参数。
 */
public class QrCreateRequest {

    public enum Channel {
        CONSOLE,
        MMS
    }

    public enum CodeType {
        MINA,
        NORMAL
    }

    private final Channel channel;
    private final CodeType codeType;
    private final Integer actionId;
    private final Integer shId;
    private final String anti;
    private final boolean withPollSecret;
    private final boolean rateLimit;
    private final boolean validateAction;
    private final boolean checkMinaVersion;
    private final boolean requireMinaVersion;

    private QrCreateRequest(Channel channel, CodeType codeType, Integer actionId, Integer shId, String anti,
                            boolean withPollSecret, boolean rateLimit, boolean validateAction,
                            boolean checkMinaVersion, boolean requireMinaVersion) {
        this.channel = channel;
        this.codeType = codeType;
        this.actionId = actionId;
        this.shId = shId;
        this.anti = anti;
        this.withPollSecret = withPollSecret;
        this.rateLimit = rateLimit;
        this.validateAction = validateAction;
        this.checkMinaVersion = checkMinaVersion;
        this.requireMinaVersion = requireMinaVersion;
    }

    /** 旧 console：普通二维码，旧 PC 不消费 pollSecret。 */
    public static QrCreateRequest legacyConsole(Integer actionId, String anti) {
        return new QrCreateRequest(Channel.CONSOLE, CodeType.NORMAL, actionId, null, anti,
                false, false, false, false, false);
    }

    /** 旧 MMS：actionId 固定 2，小程序码；<3.2.2 降级普通二维码。 */
    public static QrCreateRequest legacyMms(Integer shId, String anti) {
        return new QrCreateRequest(Channel.MMS, CodeType.MINA, 2, shId, anti,
                false, false, false, true, true);
    }

    /** 新 PC：pollSecret + 频控；MINA 时也按租户版本降级。 */
    public static QrCreateRequest v2(Integer actionId, Integer shId, String anti, String qrType) {
        CodeType codeType = "MINA".equalsIgnoreCase(qrType) ? CodeType.MINA : CodeType.NORMAL;
        return new QrCreateRequest(Channel.CONSOLE, codeType, actionId, shId, anti,
                true, true, true, codeType == CodeType.MINA, false);
    }

    public Channel getChannel() {
        return channel;
    }

    public CodeType getCodeType() {
        return codeType;
    }

    public Integer getActionId() {
        return actionId;
    }

    public Integer getShId() {
        return shId;
    }

    public String getAnti() {
        return anti;
    }

    public boolean isWithPollSecret() {
        return withPollSecret;
    }

    public boolean isRateLimit() {
        return rateLimit;
    }

    public boolean isValidateAction() {
        return validateAction;
    }

    public boolean isCheckMinaVersion() {
        return checkMinaVersion;
    }

    public boolean isRequireMinaVersion() {
        return requireMinaVersion;
    }
}
