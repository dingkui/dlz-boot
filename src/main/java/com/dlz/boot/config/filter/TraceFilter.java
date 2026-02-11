package com.dlz.boot.config.filter;

import com.dlz.boot.app.sys.ga.Ga;
import com.dlz.comm.util.JacksonUtil;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.encry.TraceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
        HttpServletResponse res = (HttpServletResponse) response;
        String queryString = req.getQueryString();
        String requestURI = req.getRequestURI();
        try {
            String traceId = req.getHeader("trace_id");
            if (StringUtils.isEmpty(traceId)) {
                TraceUtil.setTraceId();
            } else {
                TraceUtil.setTraceId(traceId);
            }
            if (requestURI.startsWith("/file/")) {
                boolean re = Ga.ga==null?true : Ga.ga.fileCheck(req, res);
                if (!re) {
                    return;
                }
                chain.doFilter(request, response);
                return;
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
