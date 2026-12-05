package com.pivothub.business.ym.intercept;

import com.pivothub.business.ym.service.BusinessYmAuthService;
import com.pivothub.common.exception.AuthException;
import com.pivothub.commoncore.util.AuthHeaderUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class BusinessYmAuthInterceptor implements HandlerInterceptor {
    public static final String EMAIL_ATTRIBUTE = "ymAuthenticatedEmail";

    @Autowired
    private BusinessYmAuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = AuthHeaderUtil.extractBearerToken(request.getHeader(HttpHeaders.AUTHORIZATION));
        if (token == null) {
            throw new AuthException("请先完成 ym 身份鉴权");
        }
        request.setAttribute(EMAIL_ATTRIBUTE, authService.parseEmail(token));
        return true;
    }
}
