package org.example.pharmacyservice.models.services.impl;

import org.example.pharmacyservice.clients.WarehouseClient;
import org.example.pharmacyservice.exceptions.BadRequestException;
import org.example.pharmacyservice.models.dto.requests.MedicineRequestDTO;
import org.example.pharmacyservice.models.dto.responses.MedicineResponseDTO;
import org.example.pharmacyservice.models.dto.responses.StockCheckResponseDTO;
import org.example.pharmacyservice.models.entities.Medicine;
import org.example.pharmacyservice.models.repositories.MedicineRepository;
import org.example.pharmacyservice.models.services.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {
    private final MedicineRepository medicineRepository;
    private final WarehouseClient warehouseClient;

    @Override
    public MedicineResponseDTO create(MedicineRequestDTO request) {
        if (medicineRepository.existsByCodeIgnoreCase(request.code())) {
            throw new BadRequestException("Mã thuốc " + request.code() + " đã tồn tại");
        }
        Medicine medicine = Medicine.builder()
                .code(request.code().toUpperCase())
                .name(request.name())
                .price(request.price())
                .localStock(request.localStock())
                .build();
        return toResponse(medicineRepository.save(medicine));
    }

    @Override
    public List<MedicineResponseDTO> findAll() {
        return medicineRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public StockCheckResponseDTO checkStock(String medicineCode) {
        return warehouseClient.checkWarehouse(medicineCode);
    }

    private MedicineResponseDTO toResponse(Medicine medicine) {
        return new MedicineResponseDTO(
                medicine.getId(),
                medicine.getCode(),
                medicine.getName(),
                medicine.getPrice(),
                medicine.getLocalStock()
        );
    }
}
