package com.hrms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;

/**
 * Web 配置：跨域、登录拦截、前端静态资源映射
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    @Value("${app.frontend-dist}")
    private String frontendDist;

    /** 需要放行的接口路径 */
    private static final String[] EXCLUDE_PATHS = {
            "/api/auth/login",
            "/api/auth/logout",
            "/error"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(EXCLUDE_PATHS);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /** 根路径转发到 index.html */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    /**
     * 前端构建产物映射：npm run build 后，后端直接托管 dist 目录，
     * 实现「前后端一体化」部署（访问 http://localhost:8080 即可打开系统）。
     * 通过 SPA 回退解析器支持 Vue Router history 模式（刷新页面不 404）。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        File dist = new File(frontendDist);
        if (dist.exists() && dist.isDirectory()) {
            String location = "file:/" + dist.getAbsolutePath().replace("\\", "/") + "/";
            registry.addResourceHandler("/**")
                    .addResourceLocations("classpath:/static/", location)
                    .resourceChain(true)
                    .addResolver(new PathResourceResolver() {
                        @Override
                        protected org.springframework.core.io.Resource getResource(
                                String resourcePath, org.springframework.core.io.Resource location) throws IOException {
                            org.springframework.core.io.Resource requested = location.createRelative(resourcePath);
                            if (requested.exists() && requested.isReadable()) {
                                return requested;
                            }
                            // SPA 路由回退：该位置存在 index.html 时，未知路径统一返回 index.html
                            org.springframework.core.io.Resource index = location.createRelative("index.html");
                            if (index.exists() && index.isReadable()) {
                                return index;
                            }
                            return null;
                        }
                    });
        }
    }
}
