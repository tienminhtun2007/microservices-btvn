package org.example.appointmentservice.clients;

import org.example.appointmentservice.exceptions.ResourceNotFoundException;
import org.example.appointmentservice.exceptions.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DoctorClient {
    private static final String DOCTOR_SERVICE_URL = "http://doctor-service/api/v1/doctors/";

    private final RestTemplate restTemplate;

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")
    public void checkDoctorExists(Long doctorId) {
        log.info("Gọi doctor-service kiểm tra bác sĩ id={}", doctorId);
        restTemplate.getForObject(DOCTOR_SERVICE_URL + doctorId, Object.class);
    }

    public void getDoctorFallback(Long doctorId, Exception e) {
        if (e instanceof HttpClientErrorException.NotFound) {
            throw new ResourceNotFoundException("Bác sĩ với ID " + doctorId + " không tồn tại trên hệ thống!");
        }
        log.error("Fallback doctorServiceCB cho doctorId={}: {} - {}", doctorId, e.getClass().getSimpleName(), e.getMessage());
        throw new ServiceUnavailableException("Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây");
    }
}
