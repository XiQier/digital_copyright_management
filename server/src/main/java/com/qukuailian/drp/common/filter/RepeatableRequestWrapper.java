package com.qukuailian.drp.common.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 可重复读取请求体的包装器。
 * 它会缓存原始请求体字节数组，供拦截器和控制器多次读取。
 */
public class RepeatableRequestWrapper extends HttpServletRequestWrapper {

    private final byte[] body;

    public RepeatableRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        this.body = sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 返回可重复读取的输入流。
     * 底层数据来自内存中缓存的请求体，而不是原始的一次性流。
     */
    @Override
    public ServletInputStream getInputStream() {
        final ByteArrayInputStream bais = new ByteArrayInputStream(body);
        return new ServletInputStream() {
            @Override
            public boolean isFinished() { return false; }
            @Override
            public boolean isReady() { return true; }
            @Override
            public void setReadListener(ReadListener readListener) {}
            @Override
            public int read() { return bais.read(); }
        };
    }

    /**
     * 返回基于缓存请求体的字符读取器。
     * 适合需要按文本方式多次读取请求内容的场景。
     */
    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(this.getInputStream(), StandardCharsets.UTF_8));
    }

    /**
     * 直接返回缓存的请求体字节数组。
     * 便于签名校验、摘要计算等场景直接使用原始内容。
     */
    public byte[] getBody() {
        return body;
    }
}
