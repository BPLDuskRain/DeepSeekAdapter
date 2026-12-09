package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.exception.RestfulException;
import okhttp3.Call;
import okhttp3.Headers;
import okhttp3.Response;
import okio.BufferedSource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 从流式返回中拿到的结果
 * 持有流对象，关闭权转移给本类
 */
public final class HttpStream implements Iterable<HttpResult>, AutoCloseable {
    // 推理中持续发送的空白帧
    private static final String KEEP_ALIVE_PREFIX = ":";
    // 数据帧
    private static final String DATA_PREFIX = "data: ";
    // 完成块标记
    private static final String DONE = "[DONE]";

    private final Call call;
    private final Response response;

    private final int code;
    private final String message;
    private final Headers headers;
    private final BufferedSource bodySource;
    private final String method;
    private final String url;

    // 用于暂存每帧结果
    private HttpResult cachedResult = null;
    // 标记是否结束
    private boolean ended = false;
    // 标记是否正常结束
    private boolean done = false;

    HttpStream(Call call, Response response) {
        this.call = call;
        this.response = response;
        this.code = response.code();
        this.message = response.message();
        this.headers = response.headers();
        this.bodySource = response.body().source();
        this.method = response.request().method();
        this.url = response.request().url().toString();
    }

    private HttpResult parseFrame() {
        StringBuilder data = new StringBuilder(); // 数据行
        try {
            String line;
            while ((line = bodySource.readUtf8Line()) != null) {
                // 空行：帧结束，正常返回
                if (line.isEmpty()) {
                    if (data.isEmpty()) continue;
                    String frame = data.toString();
                    // 读到DONE，正常结束
                    if (DONE.equals(frame)) {
                        done = true;
                        ended = true;
                        return null;
                    }
                    // 返回拼好的data
                    return new HttpResult(code, message, headers, frame, method, url);
                }

                if (line.startsWith(KEEP_ALIVE_PREFIX)) continue;
                if (!line.startsWith(DATA_PREFIX)) {
                    ended = true;
                    throw new RestfulException("流式响应错误事件",
                            RestfulException.PARSE_FAILED, method, url, line, null
                    );
                }

                // 第一行不加换行
                if (!data.isEmpty()) data.append("\n");
                // 数据行：去前缀
                data.append(line.substring(DATA_PREFIX.length()));
            }
        }
        catch (IOException e) {
            ended = true;
            throw new RestfulException("流式响应读取失败",
                    RestfulException.IO_FAILED, method, url, null, e
            );
        }

        // 未遇DONE才会读到流尾，视为异常结束
        ended = true;
        throw new RestfulException("流式响应意外结束：未收到终止记号" + DONE,
                RestfulException.PARSE_FAILED, method, url, null, null);
    }

    @NotNull
    @Override
    public Iterator<HttpResult> iterator() {
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                // 空缓存且未结束则解析下一帧
                if (cachedResult == null && !ended) cachedResult = parseFrame();
                return cachedResult != null;
            }

            @Override
            public HttpResult next() {
                if (!hasNext()) throw new NoSuchElementException();

                // 缓存引用替换，返回新引用
                HttpResult frame = cachedResult;
                cachedResult = null;
                return frame;
            }
        };
    }

    @Override
    public void close() {
        ended = true;
        // 打断请求：取消连接
        if (!done) call.cancel();
        response.close();
    }
}
