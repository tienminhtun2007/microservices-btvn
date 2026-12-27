package org.example.medicineservice.models.services.impl;

import org.example.medicineservice.exceptions.ResourceNotFoundException;
import org.example.medicineservice.models.dto.events.PharmacyAlert;
import org.example.medicineservice.models.dto.requests.ImportRequestDTO;
import org.example.medicineservice.models.dto.requests.MedicineRequestDTO;
import org.example.medicineservice.models.dto.responses.SaleResultDTO;
import org.example.medicineservice.models.entities.Medicine;
import org.example.medicineservice.models.repositories.MedicineRepository;
import org.example.medicineservice.models.services.MedicineService;
import org.example.medicineservice.publishers.PharmacyAlertPublisher;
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
public class MedicineServiceImpl implements MedicineService {
    private final MedicineRepository medicineRepository;
    private final PharmacyAlertPublisher pharmacyAlertPublisher;
    private final RedissonClient redissonClient;

    @Override
    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    @Override
    @Cacheable(value = "medicines", key = "#id")
    public Medicine findById(Long id) {
        log.info(">>> Cache miss: đọc thuốc id={} từ database", id);
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thuốc với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public Medicine create(MedicineRequestDTO request) {
        return medicineRepository.save(Medicine.builder()
                .name(request.name())
                .manufacturer(request.manufacturer())
                .price(request.price())
                .stock(request.stock())
                .build());
    }

    @Override
    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        Medicine current = medicineRepository.findById(medicine.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Thuốc với ID " + medicine.getId() + " không tồn tại trên hệ thống!"));
        current.setName(medicine.getName());
        current.setManufacturer(medicine.getManufacturer());
        current.setPrice(medicine.getPrice());
        current.setStock(medicine.getStock());
        log.info(">>> Đã cập nhật thuốc id={} và xóa cache medicines::{}", current.getId(), current.getId());
        return medicineRepository.save(current);
    }

    @Override
    @CacheEvict(value = "medicines", key = "#request.medicineId()")
    public Medicine importStock(ImportRequestDTO request) {
        Medicine medicine = medicineRepository.findById(request.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Thuốc với ID " + request.medicineId() + " không tồn tại trên hệ thống!"));
        medicine.setStock(medicine.getStock() + request.quantity());
        Medicine saved = medicineRepository.save(medicine);
        pharmacyAlertPublisher.publish(new PharmacyAlert(
                "IMPORT",
                "Đã nhập " + request.quantity() + " hộp " + saved.getName()
        ));
        return saved;
    }

    @Override
    @CacheEvict(value = "medicines", key = "#id")
    public SaleResultDTO sellMedicine(Long id, String staff) {
        RLock lock = redissonClient.getLock("lock:medicine:" + id);
        try {
            if (!lock.tryLock(3, 5, TimeUnit.SECONDS)) {
                log.warn("{} không lấy được lock:medicine:{} sau 3 giây", staff, id);
                return new SaleResultDTO(staff, false, "Hệ thống đang bận, vui lòng thử lại", null);
            }
            log.info("{} đã lấy được lock:medicine:{}", staff, id);
            Medicine medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Thuốc với ID " + id + " không tồn tại trên hệ thống!"));
            if (medicine.getStock() <= 0) {
                log.warn("{}: thuốc {} đã hết hàng", staff, medicine.getName());
                return new SaleResultDTO(staff, false, "Thuốc " + medicine.getName() + " đã hết hàng", 0);
            }
            medicine.setStock(medicine.getStock() - 1);
            medicineRepository.save(medicine);
            log.info("{} bán thành công 1 hộp {}, còn lại {}", staff, medicine.getName(), medicine.getStock());
            return new SaleResultDTO(staff, true, "Thanh toán thành công 1 hộp " + medicine.getName(), medicine.getStock());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new SaleResultDTO(staff, false, "Giao dịch bị gián đoạn", null);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("{} đã nhả lock:medicine:{}", staff, id);
            }
        }
    }
}
