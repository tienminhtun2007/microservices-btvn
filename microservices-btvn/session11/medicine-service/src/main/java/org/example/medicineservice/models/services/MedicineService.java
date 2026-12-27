package org.example.medicineservice.models.services;

import org.example.medicineservice.models.dto.requests.ImportRequestDTO;
import org.example.medicineservice.models.dto.requests.MedicineRequestDTO;
import org.example.medicineservice.models.dto.responses.SaleResultDTO;
import org.example.medicineservice.models.entities.Medicine;

import java.util.List;

public interface MedicineService {

    List<Medicine> findAll();

    Medicine findById(Long id);

    Medicine create(MedicineRequestDTO request);

    Medicine updateMedicine(Medicine medicine);

    Medicine importStock(ImportRequestDTO request);

    SaleResultDTO sellMedicine(Long id, String staff);

}
