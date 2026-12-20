package org.example.pharmacyservice.models.services;

import org.example.pharmacyservice.models.dto.requests.MedicineRequestDTO;
import org.example.pharmacyservice.models.dto.responses.MedicineResponseDTO;
import org.example.pharmacyservice.models.dto.responses.StockCheckResponseDTO;

import java.util.List;

public interface MedicineService {

    MedicineResponseDTO create(MedicineRequestDTO request);

    List<MedicineResponseDTO> findAll();

    StockCheckResponseDTO checkStock(String medicineCode);

}
