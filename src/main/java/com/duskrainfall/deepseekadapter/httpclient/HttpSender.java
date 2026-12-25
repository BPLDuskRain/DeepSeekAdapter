package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.exception.RestfulException;
import okhttp3.*;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;

/**
 * HTTP请求发送器
 * 创建时固定url和apiKey，有变动需要手动修改或重新创建
 */
public final class HttpSender {

    private static final MediaType JSON =
            MediaType.parse("application/json; charset=utf-8");

    private static final OkHttpClient CLIENT = HttpClientHolder.getInstance();

    private static final JsonMapper JSON_MAPPER = InternalJackson.getMapper();

    private volatile HttpUrl base;

    private volatile String apiKey;

    /**
     * 构造函数
     * @param baseUrl 基础URL，注意是完整端点，base是针对附加参数而言的
     * @param apiKeyName 使用ApiKeyHolder保存的键
     */
    public HttpSender(String baseUrl, String apiKeyName) {
        this.base = checkBaseUrl(baseUrl);
        this.apiKey = checkApiKey(apiKeyName);
    }

    private static HttpUrl checkBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) throw new IllegalArgumentException("baseUrl不能为空值或空白");
        try {
            return HttpUrl.get(baseUrl);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("传入的baseUrl无法解析为有效URL：" + baseUrl, e);
        }
    }
    private static String checkApiKey(String apiKeyName) {
        if (apiKeyName == null || apiKeyName.isBlank()) throw new IllegalArgumentException("apiKeyName不能为空值或空白");
        try {
            return ApiKeyHolder.getApiKey(apiKeyName);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无法获取 " + apiKeyName + " 对应的 apiKey", e);
        }
    }

    private static Request.Builder newRequestBuilder(HttpUrl url, String apiKey) {
        return newRequestBuilder(url, apiKey, false);
    }
    private static Request.Builder newRequestBuilder(HttpUrl url, String apiKey, boolean stream) {
        if (url == null) throw new IllegalArgumentException("URL不能为空");

        Request.Builder builder = new Request.Builder().url(url)
                .header("Authorization", "Bearer " + apiKey);

        if (stream) return builder.header("Accept", "text/event-stream");
        else return builder.header("Accept", "application/json");
    }

    // 只支持将Object转换为JSON String，传入JSON格式的String会被再次JSON化
    private static String serializeBody(Object body) {
        if (body == null) throw new IllegalArgumentException("请求体不能为空");
        try {
            return JSON_MAPPER.writeValueAsString(body);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("请求体序列化失败：" + body.getClass().getName(), e);
        }
    }

    /**
     * GET请求 无参调用baseUrl
     * @return HttpResult
     */
    public HttpResult get() {
        return get(buildUrl());
    }
    /**
     * GET请求
     * @param url 完整URL
     * @return HttpResult
     */
    public HttpResult get(HttpUrl url) {
        return execute(newRequestBuilder(url, apiKey)
                .get().build()
        );
    }

    /**
     * POST请求 省参调用baseUrl
     * @param body 请求体
     * @return HttpResult
     */
    public HttpResult post(Object body) {
        return post(buildUrl(), body);
    }
    /**
     * POST请求
     * @param url 完整URL
     * @param body 请求体
     * @return HttpResult
     */
    public HttpResult post(HttpUrl url, Object body) {
        return execute(newRequestBuilder(url, apiKey)
                .post(RequestBody.create(serializeBody(body), JSON)).build()
        );
    }

    /**
     * PUT请求 省参调用baseUrl
     * @param body 请求体
     * @return HttpResult
     */
    public HttpResult put(Object body) {
        return put(buildUrl(), body);
    }
    /**
     * PUT请求
     * @param url 完整URL
     * @param body 请求体
     * @return HttpResult
     */
    public HttpResult put(HttpUrl url, Object body) {
        return execute(newRequestBuilder(url, apiKey)
                .put(RequestBody.create(serializeBody(body), JSON)).build()
        );
    }

    /**
     * DELETE请求 无参调用baseUrl
     * @return HttpResult
     */
    public HttpResult delete() {
        return delete(buildUrl());
    }
    /**
     * DELETE请求
     * @return HttpResult
     */
    public HttpResult delete(HttpUrl url) {
        return execute(newRequestBuilder(url, apiKey)
                .delete().build()
        );
    }

    private HttpResult execute(Request request) {
        try(Response response = CLIENT.newCall(request).execute()) {
            return HttpParser.parseJson(response);
        } catch (IOException e) {
            throw new RestfulException("HTTP请求执行失败",
                    RestfulException.IO_FAILED, request.method(), request.url().toString(), null, e);
        }
    }

    /**
     * POST请求（流式） 省参调用baseUrl
     * @param body 请求体
     * @return HttpStream
     */
    public HttpStream streamPost(Object body) {
        return streamPost(buildUrl(), body);
    }
    /**
     * POST请求（流式）
     * @param url 完整URL
     * @param body 请求体
     * @return HttpStream
     */
    public HttpStream streamPost(HttpUrl url, Object body) {
        return streamExecute(newRequestBuilder(url, apiKey, true)
                .post(RequestBody.create(serializeBody(body), JSON)).build()
        );
    }

    private HttpStream streamExecute(Request request) {
        // 需要保留response，不然httpStream迭代器拿不出数据
        Response response = null;
        try {
            Call call = CLIENT.newCall(request);
            response = call.execute();
            HttpStream stream = HttpParser.parseStream(call, response);
            response = null; // 引用转移，正常执行不由finally关闭
            return stream;
        } catch (IOException e) {
            throw new RestfulException("HTTP请求执行失败",
                    RestfulException.IO_FAILED, request.method(), request.url().toString(), null, e);
        }
        finally {
            if (response != null) response.close();
        }
    }

    /**
     * 空参构造HttpUrl
     * @return HttpUrl形式的url
     */
    public HttpUrl buildUrl() {
        return buildUrl(null, null);
    }
    /**
     * 省参构造HttpUrl
     * @param path 路径，需要自己拼好路径参数
     * @param queryParams 查询参数，会附加在url后
     * @return HttpUrl形式的url
     */
    public HttpUrl buildUrl(String path, Map<String, String> queryParams) {
        return buildUrl(base, path, queryParams);
    }
    /**
     * 构造HttpUrl：吞掉path双斜杠和尾斜杠
     * @param base 基础url
     * @param path 路径，需要自己拼好路径参数
     * @param queryParams 查询参数，会附加在url后
     * @return HttpUrl形式的url
     */
    public static HttpUrl buildUrl(
            HttpUrl base,
            String path,
            Map<String, String> queryParams
    ) {
        if (base == null) throw new IllegalArgumentException("base不能为空");
        String resolved = path == null ? "" : path;
        if (resolved.indexOf('?') >= 0 || resolved.indexOf('#') >= 0) {
            throw new IllegalArgumentException("path 不能包含查询参数“?”和片段标识“#”: " + resolved);
        }
        if (resolved.indexOf('{') >= 0 || resolved.indexOf('}') >= 0) {
            throw new IllegalArgumentException("path 中存在未替换的路径参数: " + resolved);
        }
        // 路径拼入
        HttpUrl.Builder ub = base.newBuilder();
        for (String seg : resolved.split("/")) {
            if (!seg.isEmpty()) {
                ub.addPathSegment(seg);   // addPathSegment 会做 URL 编码
            }
        }

        // 参数拼入
        if (queryParams != null) {
            for (Map.Entry<String, String> e : queryParams.entrySet()) {
                if (e.getKey() == null) throw new IllegalArgumentException("查询参数键不能为空");
                if (e.getValue() == null) throw new IllegalArgumentException("查询参数值不能为空");
                ub.addQueryParameter(e.getKey(), e.getValue());
            }
        }

        return ub.build();
    }

    public String getBaseUrlString() {
        return base.toString();
    }

    synchronized public void setBase(String baseUrl) {
        this.base = checkBaseUrl(baseUrl);
    }

    synchronized public void setApiKeyByName(String apiKeyName) {
        this.apiKey = checkApiKey(apiKeyName);
    }
}
