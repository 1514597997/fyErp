package fy.erp.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@Slf4j
@SpringBootApplication
@EnableDiscoveryClient
public class Application {

    static void main(String[] args) {
        SpringApplication.run(Application.class,args);
        log.info("***************************************");
        log.info("***************************************");
        log.info("***************************************");
        log.info("【fy-ERP】Gateway started");
        log.info("***************************************");
        log.info("***************************************");
        log.info("***************************************");
    }

}
