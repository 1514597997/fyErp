package fy.erp.masterdata;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;


@SpringBootApplication(scanBasePackages = "fy.erp")
@EnableDiscoveryClient
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        log.info("***************************************");
        log.info("***************************************");
        log.info("***************************************");
        log.info("【fy-ERP】MasterData started");
        log.info("***************************************");
        log.info("***************************************");
        log.info("***************************************");
    }



}
