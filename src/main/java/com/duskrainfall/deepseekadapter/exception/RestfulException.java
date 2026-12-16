package com.duskrainfall.deepseekadapter.exception;

/**
 * RESTful API 请求异常
 */
public class RestfulException extends RuntimeException {
    private static final int BODY_PREVIEW_LENGTH = 1024;
    /** -1 表示网络/IO 层失败；-2 表示解析层失败；其余为 HTTP 状态码 */
    public static final int IO_FAILED = -1;
    public static final int PARSE_FAILED = -2;
    private final int statusCode;
    private final String method;
    private final String url;
    private final String body;

    public RestfulException(
            String reason,
            int statusCode,
            String method,
            String url,
            String body,
            Throwable cause
    ) {
        super(buildMessage(reason, statusCode, method, url, body), cause);
        this.statusCode = statusCode;
        this.method = method;
        this.url = url;
        this.body = body;
    }

    private static String buildMessage(String reason, int statusCode, String method, String url, String body) {
        String reasonString = ((reason == null || reason.isBlank()) ? "" : reason + " ");
        String middle = statusCode + " " + method + " " + url;
        String codeMiddle = "Code: " + middle;
        String httpMiddle = "HTTP: " + middle;

        if (statusCode == IO_FAILED) return reasonString + codeMiddle;

        // 截取1024字符的body
        String preview = (body == null || body.isBlank()) ? ""
                : " " + (body.length() <= BODY_PREVIEW_LENGTH ? body
                         : body.substring(0, BODY_PREVIEW_LENGTH) + "...");

        if (statusCode == PARSE_FAILED) return reasonString + codeMiddle + preview;

        return reasonString + httpMiddle + preview;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getUrl() {
        return url;
    }

    public String getMethod() {
        return method;
    }

    public String getBody() {
        return body;
    }
}
