package com.springboot.lotterysystem.Common.Interceptor;

import com.springboot.lotterysystem.Common.Utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 拦截器
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(LoginInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler){
        String token = request.getHeader("user_token");
        logger.info("获取token:{}",token);
        logger.info("获取路径:{}",request.getRequestURI());
        Claims claims = JWTUtil.parseJWT(token);
        if (claims == null) {
            logger.error("解析JWT令牌失败");
            response.setStatus(401);
            return false;
        }
        logger.info("解析JWT令牌成功");
        return true;
    }
}
