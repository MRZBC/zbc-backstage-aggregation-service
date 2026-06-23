package com.zbc.service.backstage.aggregation.filter;

import cn.hutool.core.lang.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;


@Slf4j
public class RequestLogFilter extends HttpFilter {

    private static final String TRACE_ID = "traceId";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        long startTime = Instant.now().toEpochMilli();
        // Wrapper 封装 Request 和 Response
        ContentCachingRequestWrapper cachingRequest = new ContentCachingRequestWrapper(request, 8192);
        ContentCachingResponseWrapper cachingResponse = new ContentCachingResponseWrapper(response);

        // 继续执行请求链
        chain.doFilter(cachingRequest, cachingResponse);

        /**
         * 在请求完成后记录请求、响应日志
         */
        // 获取请求结束时间
        long endTime = Instant.now().toEpochMilli();

        // 计算响应时间
        long duration = endTime - startTime;

        // 请求方法
        String method = request.getMethod();
        // URI
        String uri = request.getRequestURI();
        String traceId = UUID.randomUUID().toString(true).toUpperCase();
        request.setAttribute(TRACE_ID, traceId);
        // 响应状态
        int status = response.getStatus();
        // 响应体
        byte[] responseContent = cachingResponse.getContentAsByteArray();

        // 请求体
        byte[] requestContent = cachingRequest.getContentAsByteArray();
        String body = new String(requestContent);

        StringBuilder logInfo = new StringBuilder();
        logInfo.append("traceId=").append(traceId)
                .append(", method=").append(method)
                .append(", path=").append(uri)
                .append(", body=").append(body);
        log.info("Request: {}", logInfo);

        String responseLogInfo = "traceId=" + traceId +
                ", duration=" + duration + "ms" +
                ", status=" + status;
        if (responseContent.length < 500) {
            responseLogInfo = responseLogInfo + ", content=" + new String(responseContent);
        } else {
            String responseLogInfoDebug = responseLogInfo + ", content=" + new String(responseContent);
            log.debug("Response: {}", responseLogInfoDebug);
            responseLogInfo = responseLogInfo + ", content=日志过长,INFO级别不支持查看";
        }

        log.info("Response: {}", responseLogInfo);

        /**
         * 把缓存的响应数据，响应给客户端
         */
        cachingResponse.copyBodyToResponse();
    }
}
