package org.example.productservice.models.services.impl;

import org.example.productservice.exceptions.ResourceNotFoundException;
import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.PurchaseResultDTO;
import org.example.productservice.models.entities.Product;
import org.example.productservice.models.repositories.ProductRepository;
import org.example.productservice.models.services.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final RedissonClient redissonClient;

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    public Product findById(Long id) {
        log.info(">>> Cache miss: đọc sản phẩm id={} từ database", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public Product create(ProductRequestDTO request) {
        return productRepository.save(Product.builder()
                .name(request.name())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .price(request.price())
                .stock(request.stock())
                .build());
    }

    @Override
    @CacheEvict(value = "products", key = "#id")
    public Product updateProduct(Long id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm với ID " + id + " không tồn tại trên hệ thống!"));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setImageUrl(request.imageUrl());
        product.setPrice(request.price());
        product.setStock(request.stock());
        log.info(">>> Admin cập nhật sản phẩm id={} -> xóa cache products::{}", id, id);
        return productRepository.save(product);
    }

    @Override
    @CacheEvict(value = "products", key = "#id")
    public PurchaseResultDTO purchase(Long id, String customer) {
        RLock lock = redissonClient.getLock("lock:product:" + id);
        try {
            if (!lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                return new PurchaseResultDTO(customer, false, "Hệ thống đang bận, vui lòng thử lại");
            }
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm với ID " + id + " không tồn tại trên hệ thống!"));
            if (product.getStock() <= 0) {
                return new PurchaseResultDTO(customer, false, "Sản phẩm đã hết hàng");
            }
            product.setStock(product.getStock() - 1);
            productRepository.save(product);
            log.info("{} mua thành công {}, tồn kho còn {}", customer, product.getName(), product.getStock());
            return new PurchaseResultDTO(customer, true, "Đặt mua thành công " + product.getName());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new PurchaseResultDTO(customer, false, "Giao dịch bị gián đoạn");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
