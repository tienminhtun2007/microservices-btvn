package org.example.patientservice.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@RefreshScope
@RestController
public class ConfigInfoController {
    private final Environment environment;

    @Value("${message:}")
    private String message;

    public ConfigInfoController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/config-info")
    public ResponseEntity<Map<String, Object>> configInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("activeProfiles", Arrays.asList(environment.getActiveProfiles()));
        info.put("port", environment.getProperty("local.server.port"));
        info.put("datasourceUrl", environment.getProperty("spring.datasource.url"));
        info.put("message", message);
        return ResponseEntity.ok(info);
    }

}
