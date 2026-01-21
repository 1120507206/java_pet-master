package com.gk.study.config;

import com.gk.study.interceptor.AccessInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MyConfig implements WebMvcConfigurer {
    
    @Autowired
    private AccessInterceptor accessInterceptor;
    
    @Value("${File.uploadPath}")
    private String uploadPath;
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")//项目中的所有接口都支持跨域
                .allowedOriginPatterns("*") //所有地址都可以访问，也可以配置具体地址
                .allowCredentials(true)
                .allowedMethods("*");//"GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS"
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 自定义拦截器 - 使用Spring注入的实例
        registry.addInterceptor(accessInterceptor);
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，将 /staticfiles/** 映射到实际的文件存储路径
        registry.addResourceHandler("/staticfiles/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}
