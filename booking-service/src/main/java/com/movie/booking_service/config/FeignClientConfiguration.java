package com.movie.booking_service.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
@Slf4j
public class FeignClientConfiguration {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // Get current request context
                ServletRequestAttributes attributes =
                        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

                if (attributes != null) {
                    // Forward Authorization header
                    String authHeader = attributes.getRequest().getHeader("Authorization");
                    if (authHeader != null) {
                        template.header("Authorization", authHeader);
                        log.debug("Forwarding Authorization header to downstream service");
                    }

                    // Forward X-User-Id and X-User-Role headers
                    String userId = attributes.getRequest().getHeader("X-User-Id");
                    String userRole = attributes.getRequest().getHeader("X-User-Role");

                    if (userId != null) {
                        template.header("X-User-Id", userId);
                    }
                    if (userRole != null) {
                        template.header("X-User-Role", userRole);
                    }
                }

                // ✅ Add custom header to identify internal service calls
                template.header("X-Internal-Request", "true");
                template.header("X-Service-Name", "auth-service");

                log.debug("Feign request: {} {} with headers", template.method(), template.url());
            }
        };
    }
}