package org.example.orderservice.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean("loadBalancedRestTemplate")
    @LoadBalanced
    @Primary
    public RestTemplate loadBalancedRestTemplate(
            @Value("${product-service.connect-timeout-ms}") long connectTimeout,
            @Value("${product-service.read-timeout-ms}") long readTimeout
    ) {
        return new RestTemplate(requestFactory(connectTimeout, readTimeout));
    }

    @Bean("plainRestTemplate")
    public RestTemplate plainRestTemplate(
            @Value("${product-service.connect-timeout-ms}") long connectTimeout,
            @Value("${product-service.read-timeout-ms}") long readTimeout
    ) {
        return new RestTemplate(requestFactory(connectTimeout, readTimeout));
    }

    private SimpleClientHttpRequestFactory requestFactory(long connectTimeout, long readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
        factory.setReadTimeout(Duration.ofMillis(readTimeout));
        return factory;
    }

}
