package org.example.pharmacyservice.configs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BranchInfoPrinter implements ApplicationRunner {

    @Value("${app.branch-name}")
    private String branchName;

    @Value("${app.hotline}")
    private String hotline;

    @Override
    public void run(ApplicationArguments args) {
        log.info("==============================================");
        log.info(">>> Chi nhánh: {}", branchName);
        log.info(">>> Hotline: {}", hotline);
        log.info("==============================================");
    }
}
