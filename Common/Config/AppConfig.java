package com.springboot.lotterysystem.Common.Config;

import com.springboot.lotterysystem.Common.Interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

/**
 * 配置拦截器拦截信息
 */
@Configuration
public class AppConfig implements WebMvcConfigurer {
    @Autowired
    private LoginInterceptor loginInterceptor;
    //不进行拦截的资源
    private final List<String> exclude = Arrays.asList(
            "/**/*.html",
            "/css/**",
            "/js/**",
            "/img/**",
            "/*.jpg",
            "/*.png",
            "/favicon.ico",
            "/login",
            "/register",
            "/verification-code/send",
            "/winning-records/show",
            "/getWinnerList"
    );

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(exclude);
    }
}
