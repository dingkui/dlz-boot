package com.dlz.boot.base.config.filter;

import com.dlz.kit.util.JacksonUtil;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.id.TraceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLDecoder;

/**
 * @description:
 * @author: dk
 * @createDate: 2022/05/28
 * @version: 1.0
 */
@WebFilter(urlPatterns = "/*")
@Component
@Slf4j
public class TraceFilter implements Filter {
    //参数唯一id，并且全局绑定，
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        long l = System.currentTimeMillis();
        HttpServletRequest req = (HttpServletRequest) request;
        String queryString = req.getQueryString();
        String requestURI = req.getRequestURI();
        try {
            String traceId = req.getHeader("trace_id");
            if (StringUtils.isEmpty(traceId)) {
                TraceUtil.setTraceId();
            } else {
                TraceUtil.setTraceId(traceId);
            }
            chain.doFilter(request, response);
        } finally {
            if (requestURI.startsWith("/ga") ||
                    requestURI.startsWith("/file") ||
                    requestURI.startsWith("/webjars") ||
                    requestURI.startsWith("/s/") ||
                    requestURI.endsWith(".ico")) {
                TraceUtil.clearTraceId();
                return;
            }

            if (!request.getParameterMap().isEmpty()) {
                log.info("{}ms {} {}{} 参数：{}",
                        System.currentTimeMillis() - l,
                        req.getMethod(),
                        requestURI,
                        queryString == null ? "" : "?" + URLDecoder.decode(queryString, "UTF-8"),
                        JacksonUtil.getJson(request.getParameterMap()));
            } else {
                log.info("{}ms {} {}{}",
                        System.currentTimeMillis() - l,
                        req.getMethod(),
                        requestURI,
                        queryString == null ? "" : "?" + URLDecoder.decode(queryString, "UTF-8"));
            }
            TraceUtil.clearTraceId();
        }
    }
}
