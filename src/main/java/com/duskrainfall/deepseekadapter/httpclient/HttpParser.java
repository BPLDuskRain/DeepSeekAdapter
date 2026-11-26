package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.exception.RestfulException;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.Response;

import java.io.IOException;

/**
 * 解析返回值：调用方负责关闭Response流
 */
final class HttpParser {

    private HttpParser() {}

    static HttpResult parse(Response response) {
        int code = response.code();
        String message = response.message();
        Headers headers = response.headers();
        String rawBody;
        String method = response.request().method();
        String url = response.request().url().toString();

        MediaType contentType = response.body().contentType();
        try {
            rawBody = response.body().string();
        } catch (IOException e) {
            throw new RestfulException("读取响应体失败",
                    RestfulException.PARSE_FAILED, method, url, null, e);
        }

        if (!response.isSuccessful()) {
            throw new RestfulException(message, code, method, url, rawBody, null);
        }

        if (contentType == null || !contentType.subtype().equals("json")) {
            throw new RestfulException("Content Type不是json",
                    RestfulException.PARSE_FAILED, method, url, rawBody, null);
        }

        return new HttpResult(code, message, headers, rawBody, method, url);
    }
}
