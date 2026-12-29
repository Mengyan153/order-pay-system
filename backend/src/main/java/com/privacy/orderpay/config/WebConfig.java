package com.privacy.orderpay.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final PortalGuard guard;

    public WebConfig(PortalGuard guard) { this.guard = guard; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(guard);
    }

    @Value("${app.allowed-origins}")
    private String[] origins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins(origins)
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Content-Type", "X-Client-Key", "X-Portal")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        if (new ClassPathResource("static/index.html").exists()) {
            for (String path : new String[]{"/order", "/orders", "/checkout", "/login", "/register",
                    "/promo", "/notify", "/audit", "/admin", "/admin/login", "/admin/orders",
                    "/admin/detail", "/admin/promo", "/admin/notify", "/admin/audit"}) {
                registry.addViewController(path).setViewName("forward:/index.html");
            }
        }
    }

    @Bean
    MybatisPlusInterceptor pagination() {
        var interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}
