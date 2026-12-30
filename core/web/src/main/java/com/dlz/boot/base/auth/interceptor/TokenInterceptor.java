package com.dlz.boot.base.auth.interceptor;

import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.auth.aspect.AuthAspect;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import com.dlz.kit.json.jackson.JacksonUtil;
import lombok.RequiredArgsConstructor;
import com.dlz.boot.base.auth.config.DlzSecureProperties;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.util.UrlPathHelper;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.cors.CorsUtils;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@RequiredArgsConstructor
public class TokenInterceptor implements HandlerInterceptor {
    private final ITokenUserExtractor extractor;
    private final RoleProvider roles;
    private final PermissionChecker checker;
    private final DlzSecureProperties properties;
    private final AntPathMatcher paths = new AntPathMatcher();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if (!(handler instanceof HandlerMethod method) || request.getDispatcherType() == DispatcherType.ERROR
                || CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        PreAuth rule = AuthAspect.rule(method.getMethod(), method.getBeanType());
        boolean open = rule != null ? "permitAll()".equals(rule.value().trim())
                : properties.getSkipUrl().stream().anyMatch(pattern ->
                        paths.match(pattern, UrlPathHelper.defaultInstance.getPathWithinApplication(request)));
        if (AuthUtil.resolve(request, extractor, roles, checker) != null || open) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JacksonUtil.getJson(R.fail(ResultCode.UN_AUTHORIZED)));
        return false;
    }
}
