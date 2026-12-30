package com.dlz.boot.app.sys.ga.config;

import com.dlz.boot.app.sys.ga.Ga;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @description: 仅拦截 /file/* 的文件访问过滤器，注册见 GaFilterConfiguration
 * @author: dk
 * @createDate: 2022/05/28
 * @version: 1.0
 */
@Slf4j
@lombok.RequiredArgsConstructor
public class GaFileFilter implements Filter {
    private final Ga ga;
    //参数唯一id，并且全局绑定，
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        if (!ga.fileCheck(req, res)) {
            return;
        }
        chain.doFilter(request, response);
    }
}
