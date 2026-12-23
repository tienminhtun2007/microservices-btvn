package org.example.pharmacyservice.models.services;

import org.example.pharmacyservice.models.dto.requests.CheckoutRequestDTO;
import org.example.pharmacyservice.models.dto.responses.CheckoutResponseDTO;

public interface CheckoutService {

    CheckoutResponseDTO checkout(CheckoutRequestDTO request);

}
