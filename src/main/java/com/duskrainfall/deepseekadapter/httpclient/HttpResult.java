package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.exception.RestfulException;
import okhttp3.Headers;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * 解析响应流后的结果
 */
public class HttpResult {

    private static final JsonMapper JSON_MAPPER = InternalJackson.getMapper();

    private final int code;
    private final String message;
    private final Headers headers;
    private final String rawBody;
    private final String method;
    private final String url;

    public HttpResult(int code, String message, Headers headers, String rawBody, String method, String url) {
        this.code = code;
        this.message = message;
        this.headers = headers;
        this.rawBody = rawBody;
        this.method = method;
        this.url = url;
    }

    /**
     * 获取body
     * @param clazz 要求类型
     * @return 对应类
     */
    public <T> T getBodyAs(Class<T> clazz) {
        if (rawBody == null || rawBody.isBlank()) {
            throw new RestfulException("响应体为空值/空白",
                    RestfulException.PARSE_FAILED, method, url, null, null);
        }

        try {
            return JSON_MAPPER.readValue(rawBody, clazz);
        } catch (JacksonException e) {
            throw new RestfulException("映射JSON为 " + clazz + " 失败",
                    RestfulException.PARSE_FAILED, method, url, rawBody, e);
        }
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Headers getHeaders() {
        return headers;
    }

    public String getRawBody() {
        return rawBody;
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }
}
