package org.example.appointmentservice.clients;

import org.example.appointmentservice.exceptions.ResourceNotFoundException;
import org.example.appointmentservice.exceptions.ServiceUnavailableException;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatientClient {
    private static final String PATIENT_SERVICE_URL = "http://patient-service/api/v1/patients/";

    private final RestTemplate restTemplate;

    @Retry(name = "patientRetry", fallbackMethod = "getPatientFallback")
    public void checkPatientExists(Long patientId) {
        log.info("[{}] Gọi patient-service kiểm tra bệnh nhân id={}", LocalTime.now(), patientId);
        restTemplate.getForObject(PATIENT_SERVICE_URL + patientId, Object.class);
    }

    public void getPatientFallback(Long patientId, Exception e) {
        if (e instanceof HttpClientErrorException.NotFound) {
            throw new ResourceNotFoundException("Bệnh nhân với ID " + patientId + " không tồn tại trên hệ thống!");
        }
        log.error("Đã thử lại 3 lần nhưng patient-service vẫn lỗi, patientId={}: {}", patientId, e.getMessage());
        throw new ServiceUnavailableException("Hiện tại không thể kiểm tra thông tin bệnh nhân, vui lòng thử lại sau vài giây");
    }
}
