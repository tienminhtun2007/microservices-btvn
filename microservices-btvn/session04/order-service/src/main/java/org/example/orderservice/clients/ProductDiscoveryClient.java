package org.example.orderservice.clients;

import org.example.orderservice.exceptions.ResourceNotFoundException;
import org.example.orderservice.exceptions.ServiceUnavailableException;
import org.example.orderservice.models.dto.responses.ProductResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
public class ProductDiscoveryClient {
    private static final String SERVICE_ID = "product-service";
    private static final String UNAVAILABLE_MESSAGE = "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau";

    private final DiscoveryClient discoveryClient;
    private final RestTemplate restTemplate;

    public ProductDiscoveryClient(
            DiscoveryClient discoveryClient,
            @Qualifier("plainRestTemplate") RestTemplate restTemplate
    ) {
        this.discoveryClient = discoveryClient;
        this.restTemplate = restTemplate;
    }

    public ProductResponseDTO getProductById(Long productId) {
        ServiceInstance instance = chooseInstance();
        String url = instance.getUri() + "/api/v1/products/" + productId;
        log.info("Gọi Product Service qua DiscoveryClient tại {}", url);
        try {
            ProductResponseDTO product = restTemplate.getForObject(url, ProductResponseDTO.class);
            if (product == null) {
                throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
            }
            return product;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Product Service trả về 404 cho productId={}", productId);
            throw new ResourceNotFoundException("Product với ID " + productId + " không tồn tại trên hệ thống!");
        } catch (ResourceAccessException ex) {
            log.error("Kết nối tới Product Service thất bại (sập hoặc timeout) tại {}: {}", url, ex.getMessage());
            throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
        } catch (HttpServerErrorException ex) {
            log.error("Product Service lỗi {} khi lấy productId={}: {}", ex.getStatusCode(), productId, ex.getMessage());
            throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
        } catch (RestClientException ex) {
            log.error("Gọi Product Service thất bại khi lấy productId={}: {}", productId, ex.getMessage());
            throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
        }
    }

    private ServiceInstance chooseInstance() {
        List<ServiceInstance> instances = discoveryClient.getInstances(SERVICE_ID);
        if (instances == null || instances.isEmpty()) {
            log.error("Không tìm thấy instance nào của {} trên Eureka", SERVICE_ID);
            throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
        }
        return instances.get(ThreadLocalRandom.current().nextInt(instances.size()));
    }
}
