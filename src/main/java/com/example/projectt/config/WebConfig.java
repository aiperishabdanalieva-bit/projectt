package com.example.projectt.config;

import com.example.projectt.service.ImageStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final CustomerAuthInterceptor customerAuthInterceptor;
    private final ApiAuthInterceptor apiAuthInterceptor;
    private final ImageStorageService imageStorage;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor, CustomerAuthInterceptor customerAuthInterceptor,
                     ApiAuthInterceptor apiAuthInterceptor, ImageStorageService imageStorage) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.customerAuthInterceptor = customerAuthInterceptor;
        this.apiAuthInterceptor = apiAuthInterceptor;
        this.imageStorage = imageStorage;
    }

    /** Product photos uploaded in the admin panel are served from the upload folder at /uploads/**. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(imageStorage.getUploadRoot().toUri().toString());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin", "/admin/**");
        registry.addInterceptor(customerAuthInterceptor)
                .addPathPatterns("/checkout", "/checkout/**", "/account/**");
        registry.addInterceptor(apiAuthInterceptor)
                .addPathPatterns("/api/**");
    }
}
