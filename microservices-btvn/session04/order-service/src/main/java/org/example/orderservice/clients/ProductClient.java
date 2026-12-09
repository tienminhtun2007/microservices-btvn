package org.example.orderservice.clients;

import org.example.orderservice.exceptions.ResourceNotFoundException;
import org.example.orderservice.exceptions.ServiceUnavailableException;
import org.example.orderservice.models.dto.responses.ProductResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class ProductClient {
    private static final String UNAVAILABLE_MESSAGE = "Dịch vụ sản phẩm hiện không khả dụng, vui lòng thử lại sau";
    private static final String PRODUCT_SERVICE_URL = "http://product-service/api/v1/products/";

    private final RestTemplate restTemplate;
    private final boolean fallbackEnabled;
    private final double fallbackPrice;

    public ProductClient(
            @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
            @Value("${product-service.fallback.enabled}") boolean fallbackEnabled,
            @Value("${product-service.fallback.default-price}") double fallbackPrice
    ) {
        this.restTemplate = restTemplate;
        this.fallbackEnabled = fallbackEnabled;
        this.fallbackPrice = fallbackPrice;
    }

    public ProductResponseDTO getProductById(Long productId) {
        String url = PRODUCT_SERVICE_URL + productId;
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
            return fallback(productId);
        } catch (HttpServerErrorException ex) {
            log.error("Product Service lỗi {} khi lấy productId={}: {}", ex.getStatusCode(), productId, ex.getMessage());
            return fallback(productId);
        } catch (RestClientException | IllegalStateException ex) {
            log.error("Gọi Product Service thất bại khi lấy productId={}: {}", productId, ex.getMessage());
            return fallback(productId);
        }
    }

    public boolean isFallback(ProductResponseDTO product) {
        return product.stockQuantity() == null;
    }

    private ProductResponseDTO fallback(Long productId) {
        if (!fallbackEnabled) {
            throw new ServiceUnavailableException(UNAVAILABLE_MESSAGE);
        }
        log.warn("Sử dụng dữ liệu sản phẩm mặc định cho productId={} để luồng đặt hàng không bị ngắt", productId);
        return new ProductResponseDTO(productId, "Sản phẩm tạm thời (chờ xác nhận giá)", fallbackPrice, null, null);
    }
}
