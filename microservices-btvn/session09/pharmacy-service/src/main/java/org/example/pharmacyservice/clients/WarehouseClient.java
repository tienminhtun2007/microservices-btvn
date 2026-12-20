package org.example.pharmacyservice.clients;

import org.example.pharmacyservice.models.dto.responses.StockCheckResponseDTO;
import org.example.pharmacyservice.models.entities.Medicine;
import org.example.pharmacyservice.models.repositories.MedicineRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class WarehouseClient {
    private final RestTemplate restTemplate;
    private final MedicineRepository medicineRepository;
    private final String warehouseUrl;

    public WarehouseClient(RestTemplate restTemplate,
                           MedicineRepository medicineRepository,
                           @Value("${warehouse-service.url}") String warehouseUrl) {
        this.restTemplate = restTemplate;
        this.medicineRepository = medicineRepository;
        this.warehouseUrl = warehouseUrl;
    }

    @CircuitBreaker(name = "warehouseCB", fallbackMethod = "checkWarehouseFallback")
    public StockCheckResponseDTO checkWarehouse(String medicineCode) {
        log.info("Gọi kho tổng kiểm tra tồn kho: {}", medicineCode);
        StockCheckResponseDTO stock = restTemplate.getForObject(
                warehouseUrl + "/api/v1/warehouse/stock/" + medicineCode, StockCheckResponseDTO.class);
        return new StockCheckResponseDTO(stock.medicineCode(), stock.quantity(), "WAREHOUSE", "Dữ liệu tồn kho lấy từ kho tổng");
    }

    public StockCheckResponseDTO checkWarehouseFallback(String medicineCode, Exception e) {
        log.warn("Fallback warehouseCB cho {}: {} - {}", medicineCode, e.getClass().getSimpleName(), e.getMessage());
        Integer localStock = medicineRepository.findByCodeIgnoreCase(medicineCode)
                .map(Medicine::getLocalStock)
                .orElse(0);
        return new StockCheckResponseDTO(
                medicineCode.toUpperCase(),
                localStock,
                "LOCAL",
                "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch"
        );
    }
}
