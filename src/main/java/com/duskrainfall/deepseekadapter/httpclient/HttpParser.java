package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.exception.RestfulException;
import okhttp3.Call;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.Response;

import java.io.IOException;

/**
 * 解析返回值：调用方负责关闭Response流
 */
final class HttpParser {

    static final String NO_STREAM_SUBTYPE = "json";
    static final String STREAM_SUBTYPE = "event-stream";

    private HttpParser() {}

    static HttpResult parseJson(Response response) {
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

        if (contentType == null || !NO_STREAM_SUBTYPE.equals(contentType.subtype()))
            throw new RestfulException("Content Type不是" + NO_STREAM_SUBTYPE,
                    RestfulException.PARSE_FAILED, method, url, rawBody, null);

        return new HttpResult(code, message, headers, rawBody, method, url);
    }

    static HttpStream parseStream(Call call, Response response) {
        String method = response.request().method();
        String url = response.request().url().toString();

        // 非200走解析JSON错误体
        if (!response.isSuccessful()) {
            int code = response.code();
            String message = response.message();
            String rawBody = null;
            try {
                rawBody = response.body().string();
            } catch (IOException ignored) {
                // 尽力读取错误体，读不到算了
            }
            throw new RestfulException(message, code, method, url, rawBody, null);
        }

        MediaType contentType = response.body().contentType();
        if (contentType == null || !STREAM_SUBTYPE.equals(contentType.subtype()))
            throw new RestfulException("Content Type不是" + STREAM_SUBTYPE,
                    RestfulException.PARSE_FAILED, method, url, null, null);

        return new HttpStream(call, response);
    }
}
