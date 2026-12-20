package org.example.pharmacyservice.models.repositories;

import org.example.pharmacyservice.models.entities.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    Optional<Medicine> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

}
