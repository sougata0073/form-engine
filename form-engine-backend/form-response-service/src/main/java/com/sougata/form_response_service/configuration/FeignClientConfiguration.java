package com.sougata.form_response_service.configuration;

import com.sougata.form_engine.constant.HttpHeaderConstant;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignClientConfiguration {

    @Bean
    public RequestInterceptor userIdFeignRequestInterceptor() {
        return requestTemplate -> {
            var requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (requestAttributes != null) {
                var request = requestAttributes.getRequest();

                var userId = request.getHeader(HttpHeaderConstant.X_USER_ID);

                if (userId != null) {
                    requestTemplate.header(HttpHeaderConstant.X_USER_ID, userId);
                }
            }
        };
    }

}
